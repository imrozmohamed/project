package com.capstone.web.pages;

import com.capstone.utils.ConfigReader;
import com.capstone.utils.Log;
import com.capstone.web.model.CityInfo;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;

/**
 * MakeMyTrip home page, flights tab.
 * All locators are kept at the top of the class so they are easy to adjust if the site changes.
 */
public class HomePage extends BasePage {

    // ---- locators ----
    private static final By POPUP_CLOSE = By.cssSelector("span.commonModal__close, [data-cy='closeModal']");
    private static final By ROUND_TRIP = By.cssSelector("li[data-cy='roundTrip']");
    private static final By FROM_FIELD = By.id("fromCity");
    private static final By TO_FIELD = By.id("toCity");
    private static final By FROM_INPUT = By.cssSelector("input[placeholder='From']");
    private static final By TO_INPUT = By.cssSelector("input[placeholder='To']");

    private static final By DEPARTURE_LABEL = By.cssSelector("label[for='departure']");
    private static final By RETURN_LABEL = By.cssSelector("label[for='return']");
    private static final By NEXT_MONTH = By.cssSelector("span[aria-label='Next Month']");
    private static final By TRAVELLERS_LABEL = By.cssSelector("label[for='travellers']");
    private static final By TRAVELLERS_APPLY = By.cssSelector("button[data-cy='travellerApplyBtn']");
    private static final By SEARCH_BUTTON = By.xpath("(//button[normalize-space()='Search'])[1]");
    private static final By SUGGESTIONS = By.cssSelector("[role='listbox'] [role='option'], [role='listbox'] li");
    private static final By PILLS = By.cssSelector("[role='listbox'] span[class*='PillText']");
    private static final By FROM_LABEL = By.cssSelector("label[for='fromCity']");
    private static final By TO_LABEL = By.cssSelector("label[for='toCity']");

    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    public HomePage(WebDriver driver) {
        super(driver);
    }

    // ---- Step 1 ----
    public HomePage open() {
        driver.get(ConfigReader.get("web.url"));
        return this;
    }

    // ---- Step 2 ----
    public void closeLoginPopupIfPresent() {
        if (isPresent(POPUP_CLOSE, 8)) {
            jsClick(driver.findElement(POPUP_CLOSE));
            Log.info("Sign up / sign in popup closed");
        } else {
            Log.info("No sign up / sign in popup was shown");
        }
    }

    public boolean isLoginPopupClosed() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(POPUP_CLOSE));
    }

    // ---- Step 3 ----
    public void selectRoundTrip() {
        click(ROUND_TRIP);
    }

    public boolean isRoundTripSelected() {
        String cssClass = visible(ROUND_TRIP).getAttribute("class");
        return cssClass != null && cssClass.contains("selected");
    }

    // ---- Steps 4 + 5: open the city list, capture it, then pick the city ----
    public List<CityInfo> pickCity(boolean fromField, String cityName) {
        openCityList(fromField);
        List<CityInfo> cities = readCityList();

        By inputLocator = fromField ? FROM_INPUT : TO_INPUT;
        WebElement input = wait.until(d -> d.findElements(inputLocator).stream()
                .filter(WebElement::isDisplayed).findFirst().orElse(null));
        input.sendKeys(cityName);

        By anyText = By.xpath("//*[@role='listbox']//*[text()[contains(normalize-space(.),'" + cityName + "')]]");
        WebElement match = wait.until(d -> {
            for (WebElement row : d.findElements(SUGGESTIONS)) {
                if (row.isDisplayed() && row.getText().contains(cityName)) {
                    return row;
                }
            }
            return d.findElements(anyText).stream().filter(WebElement::isDisplayed).findFirst().orElse(null);
        });
        jsClick(match);
        return cities;
    }

    private void openCityList(boolean fromField) {
        click(fromField ? FROM_LABEL : TO_LABEL);
        if (!isListVisible()) {
            click(fromField ? FROM_FIELD : TO_FIELD);
        }
        wait.until(d -> isListVisible());
    }

    private boolean isListVisible() {
        return driver.findElements(SUGGESTIONS).stream().anyMatch(WebElement::isDisplayed)
                || driver.findElements(PILLS).stream().anyMatch(WebElement::isDisplayed);
    }

    private List<CityInfo> readCityList() {
        List<CityInfo> cities = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (WebElement row : driver.findElements(SUGGESTIONS)) {
            if (!row.isDisplayed()) {
                continue;
            }
            CityInfo info = CityInfo.fromSuggestionText(row.getText());
            if (info != null && seen.add(info.getCity())) {
                cities.add(info);
            }
        }
        for (WebElement pill : driver.findElements(PILLS)) {
            String name = pill.getAttribute("textContent");
            if (name != null && !name.trim().isEmpty() && seen.add(name.trim())) {
                cities.add(new CityInfo(name.trim(), "", ""));
            }
        }
        return cities;
    }

    public String getSelectedCity(boolean fromField) {
        WebElement field = visible(fromField ? FROM_FIELD : TO_FIELD);
        String value = field.getAttribute("value");
        return value == null ? "" : value;
    }

    // ---- Step 6 ----
    public void selectDates(LocalDate departure, LocalDate returning) {
        click(DEPARTURE_LABEL);
        pickDay(departure);
        // after the departure day the return calendar usually opens by itself; open it if it did not
        if (!isPresent(dayLocator(returning), 2)) {
            click(RETURN_LABEL);
        }
        pickDay(returning);
    }

    private void pickDay(LocalDate date) {
        By day = dayLocator(date);
        for (int i = 0; i < 12; i++) {
            if (isPresent(day, 1)) {
                click(day);
                return;
            }
            click(NEXT_MONTH);
        }
        throw new IllegalStateException("Date not found in the calendar: " + date);
    }

    private static By dayLocator(LocalDate date) {
        return By.xpath("//div[@aria-label='" + date.format(DAY_LABEL) + "']");
    }

    public String getDepartureText() {
        return visible(DEPARTURE_LABEL).getText();
    }

    public String getReturnText() {
        return visible(RETURN_LABEL).getText();
    }

    // ---- Step 7 ----
    public void selectPassengerType(String type) {
        By tile = By.xpath("(//*[normalize-space(text())='" + type + "'])[1]");
        if (isPresent(tile, 5)) {
            jsClick(driver.findElement(tile));
        } else {
            Log.warn("Passenger type '" + type + "' tile not found - assuming it is the default");
        }
    }

    // ---- Step 8 ----
    public void selectTravellersAndClass(int adults, String travelClass) {
        // The page already defaults to 1 adult and Economy. Only touch the controls when the defaults differ.
        if (adults == 1 && getTravellersText().contains(travelClass)) {
            Log.info("Defaults already match: " + adults + " traveller, " + travelClass);
            return;
        }
        if (clickIfPresent(TRAVELLERS_LABEL, 3)) {
            clickIfPresent(By.cssSelector("li[data-cy='adults-" + adults + "']"), 2);
            clickIfPresent(By.xpath("//li[normalize-space(.)='" + travelClass + "']"), 2);
            clickIfPresent(TRAVELLERS_APPLY, 2);
        } else {
            Log.warn("Travellers control not found - keeping the defaults");
        }
    }

    public String getTravellersText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    // ---- Step 9 ----
    // Several ways to find the Search button, tried in order
    private static final By[] SEARCH_BUTTONS = {
            By.cssSelector("button.widgetSearchBtn"),
            By.cssSelector("[data-cy='submit'] button"),
            By.xpath("//button[normalize-space(.)='Search']"),
            By.xpath("//*[self::a or self::button][contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'search')]")
    };

    // ---- Step 9 ----
    public void clickSearch() {
       click(SEARCH_BUTTON);
    }
}
