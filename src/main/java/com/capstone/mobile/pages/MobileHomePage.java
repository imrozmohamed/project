package com.capstone.mobile.pages;

import com.capstone.utils.ConfigReader;
import com.capstone.utils.Log;
import com.capstone.web.model.CityInfo;
import com.capstone.web.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * MakeMyTrip mobile web (flights) in Chrome on Android.
 * Locators are text based wherever possible because the mobile layout has few stable ids.
 * The ones most likely to need tuning are at the top (and in config.properties).
 */
public class MobileHomePage extends BasePage {

    // text of a label, ignoring case:  text()[normalize-space(lowercase(.)) = 'from']
    private static By labelIs(String lowerCaseText) {
        return By.xpath("//*[text()[normalize-space(" + lower(".") + ")='" + lowerCaseText + "']]");
    }

    private static By labelContains(String lowerCaseText) {
        return By.xpath("//*[text()[contains(" + lower(".") + ",'" + lowerCaseText + "')]]");
    }

    private static final By[] POPUPS = {
            By.cssSelector("span.commonModal__close"),
            By.cssSelector("[data-cy='closeModal']"),
            By.xpath("//*[text()[normalize-space(" + lower(".") + ")='not now' or normalize-space(" + lower(".") + ")='skip'"
                    + " or normalize-space(" + lower(".") + ")='maybe later']]")
    };
    private static final By ROUND_TRIP = By.xpath("(//li[@data-cy='tab Round Trip'])[1]");
    private static final By FLIGHT = By.xpath("(//span[@id='menu_item_FLT'])[1]");
    private static final By FROM_TILE = By.xpath("(//span[normalize-space()='FROM'])[1]");
    private static final By TO_TILE = By.xpath("(//span[normalize-space()='TO'])[1]");
    private static final By CITY_INPUT = By.cssSelector("input[type='text'], input[type='search'], input:not([type])");
    private static final By DEPARTURE_TILE = By.xpath("(//span[normalize-space()='DEPARTURE DATE'])[1]");
    private static final By RETURN_TILE = By.xpath("(//span[normalize-space()='RETURN DATE'])[1]");
    private static final By NEXT_MONTH = By.cssSelector("span[aria-label='Next Month']");
    private static final By TRAVELLER_TILE = By.xpath("(//span[normalize-space()='TRAVELLERS'])[1]");
    private static final By APPLY = By.xpath("//*[self::button or self::a][contains(" + lower("normalize-space(.)") + ",'apply')]");
    private static final By DONE = By.xpath("//*[self::button or self::a][contains(" + lower("normalize-space(.)") + ",'done')]");
    private static final By SEARCH = By.xpath("(//button | //a)[contains(" + lower("normalize-space(.)") + ",'search')]");

    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    public MobileHomePage(WebDriver driver) {
        super(driver);
    }

    // ---- Step 1 ----
    public MobileHomePage open() {
        driver.get(ConfigReader.get("web.url"));
        return this;
    }

    // ---- Step 2 ----
    public void closePopupsIfPresent() {
        for (By popup : POPUPS) {
            if (clickIfPresent(popup, 4)) {
                Log.info("Popup closed");
            }
        }
    }

    // ---- Step 3 ----
    public void selectRoundTrip() {
        clickFlight();
        clickFirstDisplayed(ROUND_TRIP);
    }

    // ---- Steps 4 + 5: open the city picker, capture its list, then choose a city ----
    /** Opens the From / To city picker and returns the cities it lists (rows that show an airport code). */
    public List<CityInfo> openCityPickerAndCapture(boolean fromField) {
        clickFirstDisplayed(fromField ? FROM_TILE : TO_TILE);
        By rows = By.cssSelector(ConfigReader.get("mobile.city.row.css"));
//        wait.until(d -> d.findElements(rows).stream().anyMatch(WebElement::isDisplayed));
        wait.ignoring(org.openqa.selenium.StaleElementReferenceException.class).until(d->d.findElements(rows).stream().anyMatch(WebElement::isDisplayed ));
        List<CityInfo> cities = new ArrayList<>();
        int count =driver.findElements(rows).size();
        for (int i=0;i<count;i++) {
            try{
                WebElement row= driver.findElements(rows).get(i);
                if(!row.isDisplayed()){
                    continue;
                }
                CityInfo info=CityInfo.fromSuggestionText(row.getText());
                if(info != null && !info.getCode().isEmpty()){
                    cities.add(info);
                }
            } catch (org.openqa.selenium.StaleElementReferenceException ignored){
                //skip row if DOM refreshes
            }
        }
        return cities;
    }

    /** Types the city name into the open picker and taps the matching suggestion. */
    public void chooseCity(String cityName) {
        WebElement input = wait.until(d -> d.findElements(CITY_INPUT).stream()
                .filter(WebElement::isDisplayed).findFirst().orElse(null));
        input.sendKeys(cityName);
        clickFirstDisplayed(By.xpath("//*[text()[contains(normalize-space(.),'" + cityName + "')]]"));
    }

    /** True when the visible page text contains the given text. */
    public boolean pageShows(String text) {
        return driver.findElement(By.tagName("body")).getText().contains(text);
    }

    // ---- Step 6 ----
    public void selectDates(LocalDate departure, LocalDate returning) {
        clickFirstDisplayed(DEPARTURE_TILE);
        pickDay(departure);
        if (driver.findElements(dayLocator(returning)).isEmpty()) {
            clickFirstDisplayed(RETURN_TILE);
        }
        pickDay(returning);
        clickIfPresent(DONE, 2);
    }

    private void pickDay(LocalDate date) {
        By day = dayLocator(date);
        for (int i = 0; i < 12; i++) {
            List<WebElement> days = driver.findElements(day);
            if (!days.isEmpty()) {
                scrollIntoView(days.get(0));
                jsClick(days.get(0));
                return;
            }
            if (!clickIfPresent(NEXT_MONTH, 1)) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("window.scrollBy(0, 600);");
            }
        }
        throw new IllegalStateException("Date not found in the calendar: " + date);
    }

    private static By dayLocator(LocalDate date) {
        return By.xpath("//div[@aria-label='" + date.format(DAY_LABEL) + "']");
    }

    // ---- Step 7 ----
    public void selectPassengerType(String type) {
        By tile = By.xpath("(//*[normalize-space(text())='" + type + "'])[1]");
        if (!clickIfPresent(tile, 4)) {
            Log.warn("Passenger type '" + type + "' tile not found - assuming it is the default");
        }
    }

    // ---- Step 8 ----
    /** The site defaults to 1 adult / Economy, so a missing control is not a failure - the result is verified afterwards. */
    public void selectTravellersAndClass(int adults, String travelClass) {
        if (!clickIfPresent(TRAVELLER_TILE, 5)) {
            Log.warn("Traveller & class control not found - leaving the defaults");
            return;
        }
        if (!clickIfPresent(By.cssSelector("li[data-cy='adults-" + adults + "']"), 3)) {
            Log.warn("Adults selector not found - leaving the default");
        }
        if (!clickIfPresent(By.xpath("//li[normalize-space(.)='" + travelClass + "']"), 3)) {
            Log.warn("Travel class selector not found - leaving the default");
        }
//        clickIfPresent(APPLY, 3);
    }

    // ---- Step 9 ----
    public void clickSearch() {
        clickFirstDisplayed(SEARCH);
    }
    public void clickFlight(){
        click(FLIGHT);
    }
}
