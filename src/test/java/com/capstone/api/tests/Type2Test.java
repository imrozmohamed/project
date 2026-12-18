package com.capstone.api.tests;

import com.capstone.api.data.PlaceDataProvider;
import com.capstone.api.pojo.PlacePayload;
import com.capstone.api.pojo.PlaceResponse;
import com.capstone.utils.JsonUtil;
import com.capstone.utils.ResponseValidator;
import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Type2 (Jackson + nested POJO classes):
 *  - Serialization (POJO -> JSON) and de-serialization (JSON -> POJO) with Jackson
 *  - Post request, response verification, status + id from the response POJO
 *  - Reading values with JsonNode get() and path()
 *  - @JsonInclude ignores default values in the payload
 *  - Unknown properties are ignored during de-serialization
 */
public class Type2Test extends BaseApiTest {

    @Test(dataProvider = "placeData", dataProviderClass = PlaceDataProvider.class,
            description = "Type2 - POJO payload with Jackson, POJO response, JsonNode get()/path()")
    public void addPlaceUsingPojo(PlacePayload data) throws Exception {
        // Serialization: Java object -> JSON string
        String body = JsonUtil.MAPPER.writeValueAsString(data);

        // @JsonInclude(NON_DEFAULT): optional attributes that were never set must not be sent
        Assert.assertFalse(body.contains("alt_name"), "alt_name has default value and must be ignored");
        Assert.assertFalse(body.contains("rating"), "rating has default value and must be ignored");

        Response response = placeApi.addPlace(body);
        ResponseValidator.validateSuccess(response);

        // De-serialization: JSON string -> POJO ("scope" and "reference" are unknown and ignored)
        PlaceResponse placeResponse = JsonUtil.MAPPER.readValue(response.asString(), PlaceResponse.class);
        Assert.assertEquals(placeResponse.getStatus(), "OK", "Add Place status should be OK");
        Assert.assertNotNull(placeResponse.getPlaceId(), "place_id should be present");
        Assert.assertNotNull(placeResponse.getId(), "id should be present");

        // Reading values with JsonNode: get() returns null for a missing field, path() never does
        JsonNode root = JsonUtil.MAPPER.readTree(response.asString());
        Assert.assertEquals(root.get("status").asText(), "OK");
        Assert.assertEquals(root.path("place_id").asText(), placeResponse.getPlaceId());
        Assert.assertNull(root.get("does_not_exist"), "get() returns null for a missing field");
        Assert.assertTrue(root.path("does_not_exist").isMissingNode(), "path() returns a MissingNode");

        deleteAndVerify(placeResponse.getPlaceId());
    }

    @Test(description = "Type2 - unknown JSON properties are ignored while de-serializing (offline check)")
    public void ignoreUnknownProperties() throws Exception {
        String json = "{\"status\":\"OK\",\"place_id\":\"abc123\",\"id\":\"xyz\",\"surprise\":\"unknown\"}";
        PlaceResponse parsed = JsonUtil.MAPPER.readValue(json, PlaceResponse.class);
        Assert.assertEquals(parsed.getStatus(), "OK");
        Assert.assertEquals(parsed.getPlaceId(), "abc123");
    }
}
