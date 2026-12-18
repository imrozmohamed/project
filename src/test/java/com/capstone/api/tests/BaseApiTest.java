package com.capstone.api.tests;

import com.capstone.api.PlaceApi;
import com.capstone.utils.ResponseValidator;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;

/** Common set-up and clean-up shared by all API test classes. */
public abstract class BaseApiTest {

    protected PlaceApi placeApi;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        placeApi = new PlaceApi();
    }

    /** Deletes the created place so the server stays clean, and validates the delete response. */
    protected void deleteAndVerify(String placeId) {
        Response response = placeApi.deletePlace(placeId);
        ResponseValidator.validateSuccess(response);
        Assert.assertEquals(new JSONObject(response.asString()).getString("status"), "OK",
                "Delete API should return status OK");
    }
}
