package com.capstone.listeners;

import com.capstone.utils.ConfigReader;
import com.capstone.utils.Log;
import com.capstone.web.driver.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Logs every test and, when a UI test fails, prints the error log and saves a screenshot. */
public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        Log.info("START  " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        Log.info("PASSED " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String name = result.getMethod().getMethodName();

        // Corresponding error log
        StringWriter trace = new StringWriter();
        result.getThrowable().printStackTrace(new PrintWriter(trace));
        Log.error("FAILED " + name + " -> " + result.getThrowable().getMessage() + "\n" + trace);

        // Screenshot on failure (only when a browser is open, i.e. UI tests)
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            return;
        }
        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path target = Paths.get(ConfigReader.get("screenshot.dir"), name + "_" + stamp + ".png");
            Files.createDirectories(target.getParent());
            Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            Log.info("Screenshot saved: " + target.toAbsolutePath());
        } catch (Exception e) {
            Log.error("Could not take screenshot: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        Log.warn("SKIPPED " + result.getMethod().getMethodName());
    }
}
