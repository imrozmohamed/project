package com.capstone.mobile.pages;

import com.capstone.utils.ConfigReader;
import com.capstone.web.model.FlightInfo;
import com.capstone.web.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Flight search results on the mobile site (a single list). */
public class MobileResultsPage extends BasePage {

    private final By card = By.cssSelector(ConfigReader.get("mobile.flight.card.css"));

    public MobileResultsPage(WebDriver driver) {
        super(driver);
    }

    public void waitForResults() {
        wait.until(d -> d.findElements(card).stream().anyMatch(WebElement::isDisplayed));
    }

    /** The first N flights shown (scrolls down when fewer are loaded). */
    public List<FlightInfo> topFlights(int count) {
        for (int round = 0; round < 6; round++) {
            List<WebElement> cards = displayedCards();
            if (cards.size() >= count) {
                break;
            }
            final int before = cards.size();
            scrollIntoView(cards.get(cards.size() - 1));
            try {
                new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> displayedCards().size() > before);
            } catch (TimeoutException noMoreCards) {
                break;
            }
        }
        List<FlightInfo> flights = new ArrayList<>();
        List<WebElement> cards = displayedCards();
        for (int i = 0; i < Math.min(count, cards.size()); i++) {
            flights.add(FlightInfo.parse(cards.get(i).getText(), 0, i));
        }
        return flights;
    }

    private List<WebElement> displayedCards() {
        List<WebElement> result = new ArrayList<>();
        for (WebElement element : driver.findElements(card)) {
            if (element.isDisplayed() && !element.getText().trim().isEmpty()) {
                result.add(element);
            }
        }
        return result;
    }
}
