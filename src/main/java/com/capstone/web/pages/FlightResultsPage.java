package com.capstone.web.pages;

import com.capstone.utils.ConfigReader;
import com.capstone.utils.Log;
import com.capstone.web.model.FlightInfo;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Flight search results. A round trip search shows two lists side by side: onward (left) and return (right).
 * The cards are split into lists by their horizontal position, so no site specific list locator is needed.
 */
public class FlightResultsPage extends BasePage {

    private static final By CARD = By.cssSelector("div.listingCard");
    private static final By CARD_RADIO = By.cssSelector("[class*='adioBtn'], [class*='radio'], input[type='radio']");
    private static final By GOT_IT = By.xpath("//*[contains(" + lower("normalize-space(.)") + ",'okay, got it')]");
    private static final By BOOK_NOW = By.xpath(
            "//button[contains(" + lower("normalize-space(.)") + ",'book now')]");

    public FlightResultsPage(WebDriver driver) {
        super(driver);
    }

    /** Waits until at least one flight card is visible. */
    public void waitForResults() {
        // the results may open in a new tab: follow the newest one
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
        }
        new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("results.wait.seconds")))
                .until(d -> d.findElements(CARD).stream().anyMatch(WebElement::isDisplayed));
        if (isPresent(GOT_IT, 3)) {
            jsClick(driver.findElement(GOT_IT));
        }
    }

    /** Scrolls every list to its end so lazily loaded flights are present, then parses all cards. */
    public List<List<FlightInfo>> collectFlights() {
        loadAllCards();
        List<List<FlightInfo>> result = new ArrayList<>();
        List<List<WebElement>> columns = groupCards();
        for (int c = 0; c < columns.size(); c++) {
            List<FlightInfo> flights = new ArrayList<>();
            List<WebElement> cards = columns.get(c);
            for (int i = 0; i < cards.size(); i++) {
                flights.add(FlightInfo.parse(cards.get(i).getText(), c, i));
            }
            result.add(flights);
        }
        return result;
    }

    /** The cheapest flight of the given airlines (price known), if any. */
    public static Optional<FlightInfo> cheapest(List<FlightInfo> flights, List<String> airlines) {
        return flights.stream()
                .filter(f -> f.getPrice() > 0 && f.isOperatedBy(airlines))
                .min(Comparator.comparingInt(FlightInfo::getPrice));
    }

    public void selectFlight(FlightInfo flight) {
        List<List<WebElement>> columns = groupCards();
        WebElement card = columns.get(flight.getColumn()).get(flight.getIndex());
        scrollIntoView(card);
        List<WebElement> radios = card.findElements(CARD_RADIO);
        if (radios.isEmpty()) {
            jsClick(card);
        } else {
            jsClick(radios.get(0));
        }
        Log.info("Selected " + flight.getAirline() + " " + flight.getFlightNumber() + " for INR " + flight.getPrice());
    }

    public boolean isBookNowVisible() {
        return isPresent(BOOK_NOW, 10);
    }

    /** Step 13: Book tickets. The review page may open in a new tab; the driver follows it. */
    public void clickBookNow() {
        clickAndSwitchIfNewWindow(BOOK_NOW);
    }

    // ---- internals ----

    private void loadAllCards() {
        int maxRounds = ConfigReader.getInt("results.scroll.max");
        for (int round = 0; round < maxRounds; round++) {
            final int before = driver.findElements(CARD).size();
            for (List<WebElement> column : groupCards()) {
                scrollIntoView(column.get(column.size() - 1));
            }
            try {
                new WebDriverWait(driver, Duration.ofSeconds(3))
                        .until(d -> d.findElements(CARD).size() > before);
            } catch (TimeoutException noMoreCards) {
                break;
            }
        }
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
    }

    /** Visible cards grouped by column (left to right). */
    private List<List<WebElement>> groupCards() {
        Map<Integer, List<WebElement>> buckets = new TreeMap<>();
        for (WebElement card : driver.findElements(CARD)) {
            if (card.getText().trim().isEmpty()) {
                continue;
            }
            int bucket = card.getLocation().getX() / 200;
            buckets.computeIfAbsent(bucket, k -> new ArrayList<>()).add(card);
        }
        return buckets.values().stream().collect(Collectors.toList());
    }
}
