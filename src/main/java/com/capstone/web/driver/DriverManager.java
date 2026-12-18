package com.capstone.web.driver;

import com.capstone.utils.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * Creates and holds the WebDriver. The browser comes from the "browser" setting, which can be
 * overridden on the command line:  mvn clean test -Dbrowser=firefox
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() { }

    public static WebDriver init(String browser) {
        WebDriver driver;
        switch (browser.trim().toLowerCase()) {
            case "chrome": {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--start-maximized", "--disable-notifications", "--disable-popup-blocking");
                driver = new ChromeDriver(options);
                break;
            }
            case "firefox": {
                FirefoxOptions options = new FirefoxOptions();
                options.addPreference("dom.webnotifications.enabled", false);
                options.addPreference("geo.enabled", false);
                driver = new FirefoxDriver(options);
                driver.manage().window().maximize();
                break;
            }
            default:
                throw new IllegalArgumentException("Unsupported browser '" + browser + "'. Use chrome or firefox.");
        }
        // Implicit wait (short) + explicit waits (WebDriverWait) in the page classes
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getInt("implicit.wait.seconds")));
        DRIVER.set(driver);
        return driver;
    }

    /** Lets another factory (the Appium one) hand over its driver so quit() and screenshots work the same way. */
    public static void register(WebDriver driver) {
        DRIVER.set(driver);
    }

    /** The driver of the current thread, or null when no browser is running. */
    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }
}
