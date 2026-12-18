package com.capstone.utils;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/** Shared Jackson and Gson instances. */
public final class JsonUtil {

    /** Jackson mapper - unknown JSON properties are ignored while de-serializing. */
    public static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /** Gson instance used for Type3. */
    public static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private JsonUtil() { }
}
