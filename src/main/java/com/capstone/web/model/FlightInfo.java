package com.capstone.web.model;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** One flight card of the search results, parsed from the card's visible text. */
public class FlightInfo {

    private static final Pattern TIME = Pattern.compile("\\b(\\d{1,2}:\\d{2})\\b");
    private static final Pattern PRICE = Pattern.compile("\\u20B9\\s?([\\d,]+)");
    private static final Pattern DURATION = Pattern.compile("(\\d+\\s*h(?:\\s*\\d+\\s*m)?)");
    private static final Pattern FLIGHT_NO = Pattern.compile("\\b((?:[A-Z][A-Z0-9]|[0-9][A-Z]))[ -]?(\\d{3,4})\\b");

    private final String airline;
    private final String flightNumber;
    private final String departureTime;
    private final String arrivalTime;
    private final String duration;
    private final int price;
    private final int column;
    private final int index;
    private final String headText;

    private FlightInfo(String airline, String flightNumber, String departureTime, String arrivalTime,
                       String duration, int price, int column, int index, String headText) {
        this.airline = airline;
        this.flightNumber = flightNumber;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.duration = duration;
        this.price = price;
        this.column = column;
        this.index = index;
        this.headText = headText;
    }

    public String getAirline() { return airline; }
    public String getFlightNumber() { return flightNumber; }
    public String getDepartureTime() { return departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public String getDuration() { return duration; }
    public int getPrice() { return price; }
    /** 0 = onward list, 1 = return list. */
    public int getColumn() { return column; }
    /** Position of the card inside its list. */
    public int getIndex() { return index; }

    /** True when the airline name (first lines of the card) contains any of the given names. */
    public boolean isOperatedBy(List<String> airlineNames) {
        String head = headText.toLowerCase(Locale.ENGLISH);
        return airlineNames.stream().anyMatch(name -> head.contains(name.toLowerCase(Locale.ENGLISH)));
    }

    public static FlightInfo parse(String cardText, int column, int index) {
        String[] lines = cardText.split("\\R");
        String airline = lines.length > 0 ? lines[0].trim() : "";
        String head = String.join(" ", Arrays.copyOfRange(lines, 0, Math.min(3, lines.length)));

        Matcher flightNo = FLIGHT_NO.matcher(cardText);
        String flightNumber = flightNo.find() ? flightNo.group(1) + " " + flightNo.group(2) : "N/A";

        Matcher time = TIME.matcher(cardText);
        String departure = time.find() ? time.group(1) : "N/A";
        String arrival = time.find() ? time.group(1) : "N/A";

        Matcher duration = DURATION.matcher(cardText);
        String durationText = duration.find() ? duration.group(1).trim() : "N/A";

        Matcher priceMatcher = PRICE.matcher(cardText);
        int price = priceMatcher.find() ? Integer.parseInt(priceMatcher.group(1).replace(",", "")) : -1;

        return new FlightInfo(airline, flightNumber, departure, arrival, durationText, price, column, index, head);
    }
}
