package com.capstone.web.pages;

import com.capstone.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Set;

/** Common browser actions. Every wait is an explicit, event based wait (no Thread.sleep). */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Waits until the element is clickable and clicks it; falls back to a JavaScript click if something overlaps it. */
    protected void click(By locator) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            jsClick(driver.findElement(locator));
        }
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    /** Waits for the first displayed element matching the locator, scrolls to it and clicks it with JavaScript. */
    protected void clickFirstDisplayed(By locator) {
        WebElement element = wait.until(d -> d.findElements(locator).stream()
                .filter(WebElement::isDisplayed).findFirst().orElse(null));
        scrollIntoView(element);
        jsClick(element);
    }

    /** Clicks the element if it shows up within the given seconds; returns whether it did. */
    protected boolean clickIfPresent(By locator, int seconds) {
        if (isPresent(locator, seconds)) {
            jsClick(driver.findElement(locator));
            return true;
        }
        return false;
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    /** Waits up to the given seconds for the element; returns false instead of failing when it never shows up. */
    protected boolean isPresent(By locator, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }



    /** Clicks the element and, if the click opened a new tab/window, switches to it. */
    protected void clickAndSwitchIfNewWindow(By locator) {
        Set<String> before = driver.getWindowHandles();
        click(locator);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> d.getWindowHandles().size() > before.size());
            for (String handle : driver.getWindowHandles()) {
                if (!before.contains(handle)) {
                    driver.switchTo().window(handle);
                }
            }
        } catch (TimeoutException ignored) {
            // same tab - nothing to switch
        }
    }

    /**
     * Page load time in milliseconds from the Navigation Timing API
     * (loadEventEnd - navigation start) of the current document.
     */
    public long getPageLoadTimeMs() {
        final String script =
                "var n = performance.getEntriesByType('navigation')[0];"
                + "if (n && n.loadEventEnd > 0) { return Math.round(n.loadEventEnd - n.startTime); }"
                + "var t = performance.timing;"
                + "return t.loadEventEnd > 0 ? (t.loadEventEnd - t.navigationStart) : -1;";
        JavascriptExecutor js = (JavascriptExecutor) driver;
        wait.until(d -> "complete".equals(js.executeScript("return document.readyState")));
        wait.until(d -> ((Number) js.executeScript(script)).longValue() > 0);
        return ((Number) js.executeScript(script)).longValue();
    }

    /** Lower-case translate() expression used to build case-insensitive XPath text matches. */
    protected static String lower(String xpathValue) {
        return "translate(" + xpathValue + ",'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')";
    }
}
