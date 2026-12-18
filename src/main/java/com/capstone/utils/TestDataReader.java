package com.capstone.utils;

import com.capstone.api.pojo.PlacePayload;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

/** Reads the JSON test data file and converts it to PlacePayload objects. */
public final class TestDataReader {

    private TestDataReader() { }

    public static List<PlacePayload> readPlaces(String classpathLocation) {
        try (InputStream in = TestDataReader.class.getClassLoader().getResourceAsStream(classpathLocation)) {
            if (in == null) {
                throw new IllegalStateException("Test data file not found on classpath: " + classpathLocation);
            }
            return JsonUtil.MAPPER.readValue(in, new TypeReference<List<PlacePayload>>() { });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
