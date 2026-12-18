package com.capstone.web.model;

import java.util.ArrayList;
import java.util.List;

/** One entry of the From / To city suggestion list. */
public class CityInfo {

    private final String city;
    private final String code;
    private final String airport;

    public CityInfo(String city, String code, String airport) {
        this.city = city;
        this.code = code;
        this.airport = airport;
    }

    public String getCity() { return city; }
    public String getCode() { return code; }
    public String getAirport() { return airport; }

    /** Mapping text used in the Excel sheet, e.g. HYD - Hyderabad - Rajiv Gandhi International Airport */
    public String getMapping() {
        return code + " \u2014 " + city + " \u2014 " + airport;
    }

    /**
     * Builds a CityInfo from the visible text of one suggestion row. The row holds the city name,
     * the airport name and a 3 letter airport code on separate lines; the code is recognised by its
     * shape, so the order of the lines does not matter.
     */
    public static CityInfo fromSuggestionText(String text) {
        List<String> others = new ArrayList<>();
        String code = "";
        for (String line : text.split("\\R")) {
            String value = line.trim();
            if (value.isEmpty()) {
                continue;
            }
            if (value.matches("[A-Z]{3}")) {
                code = value;
            } else {
                others.add(value);
            }
        }
        if (others.isEmpty()) {
            return null;
        }
        String airport = others.size() > 1 ? others.get(1) : "";
        return new CityInfo(others.get(0), code, airport);
    }
}
