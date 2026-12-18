package com.capstone.mobile.driver;

import com.capstone.utils.ConfigReader;
import com.capstone.web.driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Starts a Chrome browser session on a real Android phone through the Appium server.
 * Everything device specific comes from config.properties (or -D on the command line).
 */
public final class MobileDriverFactory {

    private MobileDriverFactory() { }

    public static AndroidDriver create() {
        UiAutomator2Options options = new UiAutomator2Options();       // platform Android, automation UiAutomator2
        options.setCapability("browserName", "Chrome");
        options.setCapability("appium:deviceName", ConfigReader.get("mobile.device.name"));
        options.setCapability("appium:newCommandTimeout", 300);

        String udid = ConfigReader.get("mobile.device.udid");
        if (!udid.isEmpty()) {
            options.setCapability("appium:udid", udid);
        }
        String version = ConfigReader.get("mobile.platform.version");
        if (!version.isEmpty()) {
            options.setCapability("appium:platformVersion", version);
        }
        if (Boolean.parseBoolean(ConfigReader.get("mobile.chromedriver.autodownload"))) {
            options.setCapability("appium:chromedriverAutodownload", true);
        }
        String chromeDriverPath = ConfigReader.get("mobile.chromedriver.path");
        if (!chromeDriverPath.isEmpty()) {
            options.setCapability("appium:chromedriverExecutable", chromeDriverPath);
        }

        Map<String, Object> chromeOptions = new HashMap<>();
        chromeOptions.put("args", Arrays.asList("--disable-notifications", "--no-first-run"));
        options.setCapability("goog:chromeOptions", chromeOptions);

        AndroidDriver driver;
        try {
            driver = new AndroidDriver(new URL(ConfigReader.get("mobile.appium.url")), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid mobile.appium.url: " + ConfigReader.get("mobile.appium.url"), e);
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getInt("implicit.wait.seconds")));
        DriverManager.register(driver);
        return driver;
    }
}
