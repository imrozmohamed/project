package com.capstone.web.utils;

import com.capstone.utils.ConfigReader;
import com.capstone.utils.Log;
import com.capstone.web.model.CityInfo;
import com.capstone.web.model.FlightInfo;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Prints the result tables to the console and saves them to Excel under target/output. */
public final class FlightReport {

    private FlightReport() { }

    /** cities.xlsx: one tab with the source cities, one with the destination cities (code - city - airport). */
    public static Path saveCities(List<CityInfo> source, List<CityInfo> destination) {
        return saveCities("cities.xlsx", source, destination);
    }

    public static Path saveCities(String fileName, List<CityInfo> source, List<CityInfo> destination) {
        Map<String, List<String[]>> sheets = new LinkedHashMap<>();
        sheets.put("Source Cities", cityRows(source));
        sheets.put("Destination Cities", cityRows(destination));
        Path file = Paths.get(ConfigReader.get("output.dir"), fileName);
        ExcelUtil.write(file, sheets);
        Log.info("Cities saved to " + file.toAbsolutePath());
        return file;
    }

    private static List<String[]> cityRows(List<CityInfo> cities) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"City", "City Code", "Airport Name", "Mapping"});
        for (CityInfo c : cities) {
            rows.add(new String[]{c.getCity(), c.getCode(), c.getAirport(), c.getMapping()});
        }
        return rows;
    }

    /** Table 1: flight number and price. Table 2: departure, arrival and duration. */
    public static void printAndSave(List<FlightInfo> onward, List<FlightInfo> returning) {
        List<String[]> priceRows = new ArrayList<>();
        priceRows.add(new String[]{"Journey", "Airline", "Flight Number", "Price (INR)"});
        List<String[]> timingRows = new ArrayList<>();
        timingRows.add(new String[]{"Journey", "Flight Number", "Departure", "Arrival", "Duration"});
        add("Onward", onward, priceRows, timingRows);
        add("Return", returning, priceRows, timingRows);

        print("TABLE 1 - Flight number and price", priceRows);
        print("TABLE 2 - Departure, arrival and duration", timingRows);

        Map<String, List<String[]>> sheets = new LinkedHashMap<>();
        sheets.put("Flight Number & Price", priceRows);
        sheets.put("Timing & Duration", timingRows);
        Path file = Paths.get(ConfigReader.get("output.dir"), "flights.xlsx");
        ExcelUtil.write(file, sheets);
        Log.info("Flight tables saved to " + file.toAbsolutePath());
    }

    private static void add(String journey, List<FlightInfo> flights, List<String[]> priceRows, List<String[]> timingRows) {
        for (FlightInfo f : flights) {
            priceRows.add(new String[]{journey, f.getAirline(), f.getFlightNumber(), String.valueOf(f.getPrice())});
            timingRows.add(new String[]{journey, f.getFlightNumber(), f.getDepartureTime(), f.getArrivalTime(), f.getDuration()});
        }
    }

    private static void print(String title, List<String[]> rows) {
        StringBuilder sb = new StringBuilder("\n").append(title).append('\n');
        for (String[] row : rows) {
            sb.append(String.join(" | ", row)).append('\n');
        }
        Log.info(sb.toString());
    }

    /** Prints a "top flights" table (airline, number, times, duration, price) and saves it to Excel. */
    public static void printAndSaveTopFlights(String fileName, List<FlightInfo> flights) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"No.", "Airline", "Flight Number", "Departure", "Arrival", "Duration", "Price (INR)"});
        int no = 1;
        for (FlightInfo f : flights) {
            rows.add(new String[]{String.valueOf(no++), f.getAirline(), f.getFlightNumber(), f.getDepartureTime(),
                    f.getArrivalTime(), f.getDuration(), f.getPrice() > 0 ? String.valueOf(f.getPrice()) : "N/A"});
        }
        print("TOP " + flights.size() + " FLIGHTS", rows);
        Map<String, List<String[]>> sheets = new LinkedHashMap<>();
        sheets.put("Top Flights", rows);
        Path file = Paths.get(ConfigReader.get("output.dir"), fileName);
        ExcelUtil.write(file, sheets);
        Log.info("Top flights saved to " + file.toAbsolutePath());
    }
}
