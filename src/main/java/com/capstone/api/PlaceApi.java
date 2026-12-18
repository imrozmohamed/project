package com.capstone.api;

import com.capstone.utils.ApiLogger;
import com.capstone.utils.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.json.JSONObject;

import static io.restassured.RestAssured.given;

/**
 * Wrapper around the Google Maps Place API (Add + Delete).
 * All URLs / keys come from config.properties - nothing is hardcoded here.
 * Every request and response is also written to target/api-logs/api-log.txt.
 */
public class PlaceApi {

    private final RequestSpecification spec;

    public PlaceApi() {
        this.spec = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("base.url"))
                .addQueryParam("key", ConfigReader.get("api.key"))
                .setContentType(ContentType.JSON)
                .addFilter(new RequestLoggingFilter(LogDetail.ALL, ApiLogger.stream()))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL, ApiLogger.stream()))
                .build();
    }

    /** POST /maps/api/place/add/json with the given JSON body. */
    public Response addPlace(String jsonBody) {
        return given().spec(spec)
                .body(jsonBody)
                .when().post(ConfigReader.get("add.resource"))
                .then().extract().response();
    }

    /** Deletes a place by id. The Delete API is exposed as a POST on the server. */
    public Response deletePlace(String placeId) {
        String body = new JSONObject().put("place_id", placeId).toString();
        return given().spec(spec)
                .body(body)
                .when().post(ConfigReader.get("delete.resource"))
                .then().extract().response();
    }
}
