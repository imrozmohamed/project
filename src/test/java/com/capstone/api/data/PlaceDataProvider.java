package com.capstone.api.data;

import com.capstone.api.pojo.PlacePayload;
import com.capstone.utils.ConfigReader;
import com.capstone.utils.TestDataReader;
import org.testng.annotations.DataProvider;

import java.util.List;

/** Feeds every API test with the places defined in the JSON data file. */
public class PlaceDataProvider {

    @DataProvider(name = "placeData")
    public Object[][] placeData() {
        List<PlacePayload> places = TestDataReader.readPlaces(ConfigReader.get("places.data.file"));
        Object[][] data = new Object[places.size()][1];
        for (int i = 0; i < places.size(); i++) {
            data[i][0] = places.get(i);
        }
        return data;
    }
}
