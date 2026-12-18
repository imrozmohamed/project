package com.capstone.mobile.tests;

import com.capstone.mobile.driver.MobileDriverFactory;
import com.capstone.web.driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Starts a Chrome session on the Android phone before each test and closes it afterwards. */
public abstract class BaseMobileTest {

    @BeforeMethod(alwaysRun = true)
    public void startSession() {
        MobileDriverFactory.create();
    }

    @AfterMethod(alwaysRun = true)
    public void endSession() {
        DriverManager.quit();
    }

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }
}
