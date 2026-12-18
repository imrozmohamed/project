QeT - ITA - Capstone Project - B2 S1
Java-Selenium-Rest Assured
=====================================================================
One Maven project, three parts:
  PART I   Web UI automation        (Selenium + TestNG + Maven, Page Object Model)   - package com.capstone.web
  PART II  Web UI in Mobile         (Appium, Chrome on Android)                       - package com.capstone.mobile
  PART III REST API automation      (Rest Assured)                                    - package com.capstone.api

1. PREREQUISITES
   - Java 11 or later (JAVA_HOME set), Maven 3.6+ (mvn on PATH)
   - Chrome and/or Firefox installed (Selenium Manager downloads the matching driver automatically)
   - Internet access (makemytrip.com, rahulshettyacademy.com, Maven Central)

2. HOW TO RUN
   mvn clean test                                          all suites (testng.xml)
   mvn clean test -DsuiteFile=testng-web.xml               web UI suite only
   mvn clean test -DsuiteFile=testng-web.xml -Dbrowser=firefox     browser passed from the command line
   mvn clean test -DsuiteFile=testng-api.xml               REST API suite only
   mvn clean test -DsuiteFile=testng-mobile.xml            mobile suite only (phone + Appium server needed)

3. PART I - WEB UI (MakeMyTrip round trip flight search and booking)
   Test:  src/test/java/com/capstone/web/tests/FlightBookingTest.java  (the 16 steps of the scenario)
   - Framework: Selenium + Java, TestNG runner, wrapped with Maven, Page Object Model, modularised
     (driver / pages / model / utils)
   - Data: URL, browser, waits in config.properties; search filters (cities, airlines, travellers,
     class, fare plan) in Excel: src/test/resources/testdata/flight-search.xlsx, read with an @DataProvider
   - Browser: Chrome or Firefox, chosen with -Dbrowser=chrome|firefox on the command line
   - Waits: event based (WebDriverWait / ExpectedConditions) plus a short implicit wait; no Thread.sleep
   - Exceptions: every failure prints the error log and the stack trace (TestListener)
   - Screenshots: captured automatically on failure -> target/screenshots
   - Excel outputs (target/output):
       cities.xlsx   tab "Source Cities" and tab "Destination Cities" (city, code, airport, mapping)
       flights.xlsx  table 1: flight number and price, table 2: departure, arrival and duration
   - Page load time: JavaScript Navigation Timing API (loadEventEnd - navigationStart), printed in the log

4. PART II - WEB UI IN MOBILE (Appium, MakeMyTrip in Chrome on a real Android phone)
   Test:  src/test/java/com/capstone/mobile/tests/MobileFlightSearchTest.java
   Steps: launch MakeMyTrip, close popup, round trip, From city + New Delhi (city lists captured while each
          picker is open), dates one month ahead, regular passenger, 1 traveller / Economy, search,
          print the top 5 flights.
   One-time setup (Windows):
     a) Install Node.js, then:  npm install -g appium   and   appium driver install uiautomator2
     b) Android platform-tools installed, ANDROID_HOME set, and platform-tools on PATH
     c) Phone: Developer options -> USB debugging ON, connect by USB, accept the prompt; check with:  adb devices
     d) ChromeDriver for the phone's Chrome version - choose ONE:
          - start Appium with:  appium --allow-insecure chromedriver_autodownload
            and set mobile.chromedriver.autodownload=true in config.properties, or
          - download the matching chromedriver.exe and set mobile.chromedriver.path
     e) In config.properties set mobile.device.name and mobile.device.udid (from adb devices)
   Run:   (Appium server running in another terminal)   mvn clean test -DsuiteFile=testng-mobile.xml
   Output (target/output): mobile-cities.xlsx, mobile-top-flights.xlsx

5. PART III - REST API (Google Maps Place API at https://rahulshettyacademy.com)
   Type1 - Java Map -> Jackson JSON object -> payload; response read with org.json JSONObject
   Type2 - Nested POJOs with Jackson; response POJO; JsonNode get()/path(); @JsonInclude ignores default
           values; unknown properties ignored on de-serialization
   Type3 - Serialization / de-serialization with Gson
   Delete - Add a place, then delete it with the returned place_id
   Every test validates response code (200), response headers (Content-Type, Date) and the body.

6. PROJECT STRUCTURE
   pom.xml, testng.xml, testng-web.xml, testng-api.xml
   src/main/resources/config.properties
   src/main/java/com/capstone/web/{driver,pages,model,utils}   Selenium framework
   src/main/java/com/capstone/mobile/{driver,pages}             Appium framework (Android Chrome session, mobile pages)
   src/main/java/com/capstone/api/                              Rest Assured framework (PlaceApi, pojo)
   src/main/java/com/capstone/listeners/TestListener.java       screenshot + error log on failure
   src/main/java/com/capstone/utils/                            ConfigReader, Log, JsonUtil, ...
   src/test/java/com/capstone/web/{tests,data}                  web tests + Excel data provider
   src/test/java/com/capstone/mobile/tests                      mobile test
   src/test/java/com/capstone/api/{tests,data}                  API tests + JSON data provider
   src/test/resources/testdata/                                 flight-search.xlsx, places.json

7. OUTPUT / EVIDENCE
   target/surefire-reports/index.html   TestNG HTML report
   target/api-logs/api-log.txt          request and response of every API call
   target/screenshots/                  failure screenshots
   target/output/*.xlsx                 city and flight tables

8. STANDARDS FOLLOWED
   - Validation (assertion) after every action
   - No hardcoded data in the scripts (config.properties, Excel, JSON)
   - Test data via TestNG @DataProvider from Excel and JSON files
   - Comments explain what each step does
   - OOP: page classes, model classes, base classes, reusable utilities
