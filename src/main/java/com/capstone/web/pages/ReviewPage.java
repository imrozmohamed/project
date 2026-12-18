package com.capstone.web.pages;

import com.capstone.utils.ConfigReader;
import com.capstone.utils.Log;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Fare selection / review page that opens after "Book Now". */
public class ReviewPage extends BasePage {

    private static final Pattern AMOUNT = Pattern.compile("\\u20B9\\s?([\\d,]+)");
    private static final String[] BOOK_BUTTON_TEXTS = {"book flight", "continue", "book now"};
    private static final String[] DISMISS_BUTTON_TEXTS = {"continue", "okay", "got it", "ok"};

    public ReviewPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Step 14: choose the given fare plan (for example "Xpress Flex") for the onward and the return journey.
     * Returns the number of journeys for which the plan was selected (0 when the airline has no such plan).
     */
    public int selectFarePlan(String plan) {
        By planLocator = By.xpath("//*[contains(normalize-space(text()),'" + plan + "')]");
        if (!isPresent(planLocator, ConfigReader.getInt("fare.wait.seconds"))) {
            Log.warn("Fare plan '" + plan + "' is not offered for the selected flights - continuing with the default fare");
            return 0;
        }
        List<WebElement> options = driver.findElements(planLocator).stream()
                .filter(WebElement::isDisplayed)
                .collect(Collectors.toList());
        int selected = Math.min(2, options.size());          // one fare list per journey
        for (int i = 0; i < selected; i++) {
            jsClick(options.get(i));
        }
        Log.info("Fare plan '" + plan + "' selected for " + selected + " journey(s)");
        return selected;
    }

    /** Step 15: click Book Flight. */
    public void clickBookFlight() {
        for (String text : BOOK_BUTTON_TEXTS) {
            By button = buttonWithText(text);
            if (isPresent(button, 5)) {
                click(button);
                Log.info("Clicked '" + text + "'");
                return;
            }
        }
        throw new IllegalStateException("Could not find the Book Flight button");
    }

    /**
     * Handles the "price increased" popup if one appears. Returns the increase amount (e.g. "250"),
     * or null when no popup was shown.
     */
    public String handlePriceIncrease() {
        By popupText = By.xpath("//*[text()[contains(" + lower(".") + ",'increase')]]");
        if (!isPresent(popupText, 8)) {
            Log.info("No price increase notification appeared");
            return null;
        }
        WebElement element = driver.findElement(popupText);
        String amount = null;
        WebElement current = element;
        for (int level = 0; level < 4 && amount == null; level++) {
            Matcher m = AMOUNT.matcher(current.getText());
            if (m.find()) {
                amount = m.group(1);
            } else {
                current = current.findElement(By.xpath(".."));
            }
        }
        Log.info("PRICE INCREASE notification: " + (amount == null ? "amount not shown" : "INR " + amount));
        for (String text : DISMISS_BUTTON_TEXTS) {
            By button = buttonWithText(text);
            if (isPresent(button, 2)) {
                click(button);
                break;
            }
        }
        return amount;
    }

    private static By buttonWithText(String lowerCaseText) {
        return By.xpath("//*[self::button or self::a][contains(" + lower("normalize-space(.)") + ",'" + lowerCaseText + "')]");
    }
}
