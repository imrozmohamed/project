package com.capstone.web.data;

import com.capstone.utils.ConfigReader;
import com.capstone.web.utils.ExcelUtil;
import org.testng.annotations.DataProvider;

import java.util.List;
import java.util.Map;

/** Feeds the web tests with the flight search filters stored in Excel (testdata/flight-search.xlsx). */
public class WebDataProvider {

    @DataProvider(name = "flightSearchData")
    public Object[][] flightSearchData() {
        List<Map<String, String>> rows = ExcelUtil.readSheet(ConfigReader.get("web.data.file"), "SearchData");
        Object[][] data = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            data[i][0] = rows.get(i);
        }
        return data;
    }
}
