package com.capstone.web.tests;

import com.capstone.utils.ConfigReader;
import com.capstone.web.driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Opens the browser (chrome / firefox from config or -Dbrowser) before each test and closes it afterwards. */
public abstract class BaseWebTest {

    @BeforeMethod(alwaysRun = true)
    public void launchBrowser() {
        DriverManager.init(ConfigReader.get("browser"));
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        DriverManager.quit();
    }

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }
}
