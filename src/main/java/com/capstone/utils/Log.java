package com.capstone.utils;

import org.testng.Reporter;

/** Tiny logger: prints to the console and into the TestNG report. */
public final class Log {

    private Log() { }

    public static void info(String message)  { Reporter.log("[INFO]  " + message, true); }
    public static void warn(String message)  { Reporter.log("[WARN]  " + message, true); }
    public static void error(String message) { Reporter.log("[ERROR] " + message, true); }
}
