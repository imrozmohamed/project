package com.capstone.mobile.tests;

import com.capstone.mobile.pages.MobileHomePage;
import com.capstone.mobile.pages.MobileResultsPage;
import com.capstone.utils.ConfigReader;
import com.capstone.utils.Log;
import com.capstone.web.data.WebDataProvider;
import com.capstone.web.model.CityInfo;
import com.capstone.web.model.FlightInfo;
import com.capstone.web.utils.FlightReport;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Framework spec II - Web UI in Mobile: the MakeMyTrip round trip scenario on Chrome for Android, driven by Appium.
 * The search filters come from the same Excel file as the web test.
 */
public class MobileFlightSearchTest extends BaseMobileTest {

    @Test(dataProvider = "flightSearchData", dataProviderClass = WebDataProvider.class,
            description = "Mobile: round trip search on MakeMyTrip and print the top 5 flights")
    public void searchRoundTripAndPrintTopFlights(Map<String, String> data) {
        String fromCity = data.get("FromCity");
        String toCity = data.get("ToCity");
        int travellers = Integer.parseInt(data.get("Travellers"));
        String travelClass = data.get("TravelClass");

        LocalDate departure = LocalDate.now().plusMonths(ConfigReader.getInt("departure.months.ahead"));
        LocalDate returning = departure.plusDays(Integer.parseInt(data.get("ReturnAfterDays")));

        // 1. Launch MakeMyTrip
        MobileHomePage home = new MobileHomePage(driver()).open();
        Assert.assertTrue(driver().getTitle().toLowerCase().contains("makemytrip"),
                "MakeMyTrip did not load on the phone. Title: " + driver().getTitle());

        // 2. Close sign up / sign in popup
        home.closePopupsIfPresent();

        // 3. Round trip
        home.selectRoundTrip();

        // 4 + 5. From city (hometown) and destination New Delhi; the city list of each field is captured
        //        while its picker is open
        List<CityInfo> sourceCities = home.openCityPickerAndCapture(true);
        Assert.assertFalse(sourceCities.isEmpty(), "No source cities were captured");
        home.chooseCity(fromCity);
        Assert.assertTrue(home.pageShows(fromCity), "From city '" + fromCity + "' is not shown after selecting it");

        List<CityInfo> destinationCities = home.openCityPickerAndCapture(false);
        Assert.assertFalse(destinationCities.isEmpty(), "No destination cities were captured");
        home.chooseCity(toCity);
        Assert.assertTrue(home.pageShows(toCity), "Destination city '" + toCity + "' is not shown after selecting it");
        FlightReport.saveCities("mobile-cities.xlsx", sourceCities, destinationCities);

        // 6. Departure and return dates, one month ahead
        home.selectDates(departure, returning);

        // 7. Passenger type regular
        home.selectPassengerType("Regular");

        // 8. Traveller and class (defaults are 1 adult / Economy, verified below)
        home.selectTravellersAndClass(travellers, travelClass);
        Assert.assertTrue(home.pageShows(travelClass), "Travel class '" + travelClass + "' is not shown on the page");

        // 9. Search for flights
        home.clickSearch();
        MobileResultsPage results = new MobileResultsPage(driver());
        results.waitForResults();
        Assert.assertTrue(driver().getCurrentUrl().contains("flight"),
                "Search results did not open. URL: " + driver().getCurrentUrl());
        Log.info("PAGE LOAD TIME (Navigation Timing API): " + results.getPageLoadTimeMs() + " ms");

        // 10. Print the top 5 flights
        List<FlightInfo> top = results.topFlights(ConfigReader.getInt("mobile.top.flights"));
        Assert.assertFalse(top.isEmpty(), "No flights were found on the results page");
        FlightReport.printAndSaveTopFlights("mobile-top-flights.xlsx", top);
        Assert.assertTrue(top.stream().anyMatch(f -> f.getPrice() > 0), "No flight price could be read");
    }
}
