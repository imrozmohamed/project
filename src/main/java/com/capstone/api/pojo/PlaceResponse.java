package com.capstone.api.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;

/**
 * Response of the Add Place API.
 * "scope" and "reference" are intentionally NOT modelled here, so the tests can
 * prove that unknown properties are ignored during de-serialization.
 */
public class PlaceResponse {
    private String status;

    @JsonProperty("place_id")
    @SerializedName("place_id")
    private String placeId;

    private String id;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}
