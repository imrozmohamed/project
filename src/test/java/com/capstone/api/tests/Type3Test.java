package com.capstone.api.tests;

import com.capstone.api.data.PlaceDataProvider;
import com.capstone.api.pojo.PlacePayload;
import com.capstone.api.pojo.PlaceResponse;
import com.capstone.utils.JsonUtil;
import com.capstone.utils.ResponseValidator;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Type3 (Gson):
 *  - Serialization (Java object -> JSON) and de-serialization (JSON -> Java object) with Gson
 *  - Post request, response verification, status + id from the response class
 */
public class Type3Test extends BaseApiTest {

    @Test(dataProvider = "placeData", dataProviderClass = PlaceDataProvider.class,
            description = "Type3 - Gson serialization and de-serialization")
    public void addPlaceUsingGson(PlacePayload data) {
        // Serialization with Gson
        String body = JsonUtil.GSON.toJson(data);

        Response response = placeApi.addPlace(body);
        ResponseValidator.validateSuccess(response);

        // De-serialization with Gson
        PlaceResponse placeResponse = JsonUtil.GSON.fromJson(response.asString(), PlaceResponse.class);
        Assert.assertEquals(placeResponse.getStatus(), "OK", "Add Place status should be OK");
        Assert.assertNotNull(placeResponse.getPlaceId(), "place_id should be present");
        Assert.assertNotNull(placeResponse.getId(), "id should be present");

        deleteAndVerify(placeResponse.getPlaceId());
    }
}
