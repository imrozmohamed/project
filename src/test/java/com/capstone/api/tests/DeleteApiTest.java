package com.capstone.api.tests;

import com.capstone.api.data.PlaceDataProvider;
import com.capstone.api.pojo.PlacePayload;
import com.capstone.api.pojo.PlaceResponse;
import com.capstone.utils.JsonUtil;
import com.capstone.utils.ResponseValidator;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Google Maps Delete API: add a place first, then delete it using the returned place_id. */
public class DeleteApiTest extends BaseApiTest {

    @Test(dataProvider = "placeData", dataProviderClass = PlaceDataProvider.class,
            description = "Delete an existing place using its place_id")
    public void deleteExistingPlace(PlacePayload data) throws Exception {
        // Arrange: create a place
        Response addResponse = placeApi.addPlace(JsonUtil.MAPPER.writeValueAsString(data));
        ResponseValidator.validateSuccess(addResponse);
        PlaceResponse created = JsonUtil.MAPPER.readValue(addResponse.asString(), PlaceResponse.class);
        Assert.assertEquals(created.getStatus(), "OK", "Place must be created before it can be deleted");

        // Act + Assert: delete it and validate code, headers and body
        deleteAndVerify(created.getPlaceId());
    }
}
