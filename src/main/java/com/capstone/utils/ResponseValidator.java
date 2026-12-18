package com.capstone.utils;

import io.restassured.response.Response;
import org.testng.Assert;

/** Common validations applied to every API response (status code + headers). */
public final class ResponseValidator {

    private ResponseValidator() { }

    public static void validateSuccess(Response response) {
        // 1. Response code
        Assert.assertEquals(response.getStatusCode(), 200, "Unexpected HTTP status code");
        // 2. Response headers
        String contentType = response.getHeader("Content-Type");
        Assert.assertNotNull(contentType, "Content-Type header is missing");
        Assert.assertTrue(contentType.contains("application/json"),
                "Content-Type should be JSON but was: " + contentType);
        Assert.assertNotNull(response.getHeader("Date"), "Date header is missing");
    }
}
