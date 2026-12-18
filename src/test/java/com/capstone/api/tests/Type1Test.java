package com.capstone.api.tests;

import com.capstone.api.data.PlaceDataProvider;
import com.capstone.api.pojo.PlacePayload;
import com.capstone.utils.JsonUtil;
import com.capstone.utils.ResponseValidator;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Type1:
 *  i.   Create the JSON request body using a Java Map
 *  ii.  Create a JSON object with Jackson (ObjectMapper)
 *  iii. Use it as the payload for the API request
 *  iv.  Make the POST request and verify the response
 *  v.   De-serialize the response into a JSONObject and read status and id
 */
public class Type1Test extends BaseApiTest {

    @Test(dataProvider = "placeData", dataProviderClass = PlaceDataProvider.class,
            description = "Type1 - Java Map payload, Jackson JSON object, JSONObject response")
    public void addPlaceUsingMapPayload(PlacePayload data) {
        // i. Java Map body (nested map for "location")
        Map<String, Object> location = new LinkedHashMap<>();
        location.put("lat", data.getLocation().getLat());
        location.put("lng", data.getLocation().getLng());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("location", location);
        body.put("accuracy", data.getAccuracy());
        body.put("name", data.getName());
        body.put("phone_number", data.getPhoneNumber());
        body.put("address", data.getAddress());
        body.put("types", data.getTypes());
        body.put("website", data.getWebsite());
        body.put("language", data.getLanguage());

        // ii. JSON object created with Jackson's ObjectMapper
        ObjectNode jsonPayload = JsonUtil.MAPPER.valueToTree(body);
        Assert.assertEquals(jsonPayload.get("name").asText(), data.getName(), "Payload name mismatch");

        // iii + iv. Send the payload and validate the response
        Response response = placeApi.addPlace(jsonPayload.toString());
        ResponseValidator.validateSuccess(response);

        // v. De-serialize with the JSONObject class and read status + id
        JSONObject json = new JSONObject(response.asString());
        String status = json.getString("status");
        String placeId = json.getString("place_id");
        String id = json.getString("id");

        Assert.assertEquals(status, "OK", "Add Place status should be OK");
        Assert.assertFalse(placeId.isEmpty(), "place_id should not be empty");
        Assert.assertFalse(id.isEmpty(), "id should not be empty");

        deleteAndVerify(placeId);
    }
}
