package com.capstone.web.tests;

import com.capstone.utils.ConfigReader;
import com.capstone.utils.Log;
import com.capstone.web.model.CityInfo;
import com.capstone.web.model.FlightInfo;
import com.capstone.web.data.WebDataProvider;
import com.capstone.web.pages.FlightResultsPage;
import com.capstone.web.pages.HomePage;
import com.capstone.web.pages.ReviewPage;
import com.capstone.web.utils.FlightReport;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Scenario for WEB - MakeMyTrip round trip flight search and booking (the 16 steps of the assignment).
 * Search filters come from Excel, URLs from config.properties, and every action is followed by a validation.
 */
public class FlightBookingTest extends BaseWebTest {

    @Test(dataProvider = "flightSearchData", dataProviderClass = WebDataProvider.class,
            description = "Round trip: search, list Air India / IndiGo flights, pick the cheapest, book")
    public void bookCheapestRoundTripFlights(Map<String, String> data) {
        String fromCity = data.get("FromCity");
        String toCity = data.get("ToCity");
        List<String> airlines = Arrays.asList(data.get("Airlines").split("\\s*,\\s*"));
        int travellers = Integer.parseInt(data.get("Travellers"));
        String travelClass = data.get("TravelClass");
        String farePlan = data.get("FarePlan");

        LocalDate departure = LocalDate.now().plusMonths(ConfigReader.getInt("departure.months.ahead"));
        LocalDate returning = departure.plusDays(Integer.parseInt(data.get("ReturnAfterDays")));

        // 1. Launch MakeMyTrip
        HomePage home = new HomePage(driver()).open();
        Assert.assertTrue(driver().getTitle().toLowerCase().contains("makemytrip"),
                "MakeMyTrip home page did not load. Title: " + driver().getTitle());

        // 2. Close the sign up / sign in popup
        home.closeLoginPopupIfPresent();
        Assert.assertTrue(home.isLoginPopupClosed(), "Sign up / sign in popup is still open");

        // 3. Select Round trip
        home.selectRoundTrip();
        Assert.assertTrue(home.isRoundTripSelected(), "Round trip option is not selected");

        // 5. Capture the city lists. This is done before choosing the cities because the suggestion list
        //    with the airports only opens in its default (full) form while no city has been chosen yet.
        // 4 + 5. Pick the From city (hometown) and the Destination city; the city list shown by each
        //        field is captured while its dropdown is open
        List<CityInfo> sourceCities = home.pickCity(true, fromCity);
        Assert.assertFalse(sourceCities.isEmpty(), "No source cities were captured");
        Assert.assertTrue(home.getSelectedCity(true).contains(fromCity),
                "From city was not selected. Field shows: " + home.getSelectedCity(true));

        List<CityInfo> destinationCities = home.pickCity(false, toCity);
        Assert.assertFalse(destinationCities.isEmpty(), "No destination cities were captured");
        Assert.assertTrue(home.getSelectedCity(false).contains(toCity),
                "Destination city was not selected. Field shows: " + home.getSelectedCity(false));
        FlightReport.saveCities(sourceCities, destinationCities);
        // 6. Departure and return dates, one month ahead of today
        home.selectDates(departure, returning);
        String departureMonth = departure.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        Assert.assertTrue(home.getDepartureText().contains(departureMonth),
                "Departure date not applied. Field shows: " + home.getDepartureText());

        // 7. Passenger type: regular
        home.selectPassengerType("Regular");

        // 8. Traveller and class
        home.selectTravellersAndClass(travellers, travelClass);
        Assert.assertTrue(home.getTravellersText().contains(String.valueOf(travellers)),
                "Traveller count not applied. Field shows: " + home.getTravellersText());
        Assert.assertTrue(home.getTravellersText().contains(travelClass),
                "Travel class not applied. Field shows: " + home.getTravellersText());

        // 9. Search for flights (the wall clock timer starts at the click)
        long searchStart = System.nanoTime();
        home.clickSearch();
        FlightResultsPage results = new FlightResultsPage(driver());
        results.waitForResults();
        long searchToResultsMs = (System.nanoTime() - searchStart) / 1_000_000;
        Assert.assertTrue(driver().getCurrentUrl().contains("flight"),
                "Search results page did not open. URL: " + driver().getCurrentUrl());

        // 10. Page load time (Navigation Timing API) and the time the search took to show results
        Log.info("PAGE LOAD TIME (Navigation Timing API): " + results.getPageLoadTimeMs() + " ms");
        Log.info("SEARCH-TO-RESULTS TIME (click to first flight visible): " + searchToResultsMs + " ms");

        // 11. List the Air India / IndiGo flights and put them in two tables
        List<List<FlightInfo>> lists = results.collectFlights();
        Assert.assertTrue(lists.size() >= 2,
                "A round trip search must show an onward and a return list, found " + lists.size());
        List<FlightInfo> onwardFlights = lists.get(0).stream()
                .filter(f -> f.isOperatedBy(airlines)).collect(Collectors.toList());
        List<FlightInfo> returnFlights = lists.get(1).stream()
                .filter(f -> f.isOperatedBy(airlines)).collect(Collectors.toList());
        Assert.assertFalse(onwardFlights.isEmpty(), "No " + airlines + " flights found for the onward journey");
        Assert.assertFalse(returnFlights.isEmpty(), "No " + airlines + " flights found for the return journey");
        FlightReport.printAndSave(onwardFlights, returnFlights);

        // 12. Select the cheapest Air India / IndiGo flight for onward and return
        FlightInfo cheapestOnward = FlightResultsPage.cheapest(lists.get(0), airlines)
                .orElseThrow(() -> new AssertionError("No priced onward flight found"));
        FlightInfo cheapestReturn = FlightResultsPage.cheapest(lists.get(1), airlines)
                .orElseThrow(() -> new AssertionError("No priced return flight found"));
        Log.info("Cheapest onward: " + cheapestOnward.getFlightNumber() + " INR " + cheapestOnward.getPrice());
        Log.info("Cheapest return: " + cheapestReturn.getFlightNumber() + " INR " + cheapestReturn.getPrice());
        results.selectFlight(cheapestOnward);
        results.selectFlight(cheapestReturn);

        // 13. Book tickets
        Assert.assertTrue(results.isBookNowVisible(), "Book Now button did not appear after selecting the flights");
        results.clickBookNow();

        // 14. Fare plan (e.g. Xpress Flex) for onward and return
        ReviewPage review = new ReviewPage(driver());
        int plansSelected = review.selectFarePlan(farePlan);
        Log.info("Fare plan '" + farePlan + "' selected for " + plansSelected + " journey(s)");

        // 15. Book flight, handle the price increase popup and print the increase
        review.clickBookFlight();
        String increase = review.handlePriceIncrease();
        Log.info(increase == null ? "Price did not change" : "PRICE INCREASED BY INR " + increase);

        // 16. Page load time of the page we ended on
        long finalLoadMs = review.getPageLoadTimeMs();
        Log.info("PAGE LOAD TIME (Navigation Timing API, final page): " + finalLoadMs + " ms");
        Assert.assertTrue(finalLoadMs > 0, "Page load time could not be captured");
    }
}
