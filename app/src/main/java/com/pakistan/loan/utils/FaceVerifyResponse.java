package com.pakistan.loan.utils;

import com.google.gson.annotations.SerializedName;

public class FaceVerifyResponse {
    private String request_id;
    private String status;
    private String reason;
    private boolean identical;
    private float score;

    @SerializedName("image_id_1")
    private String imageId1;

    @SerializedName("image_id_2")
    private String imageId2;

    // Getters
    public String getRequestId() { return request_id; }
    public String getStatus() { return status; }
    public String getReason() { return reason; }
    public boolean isIdentical() { return identical; }
    public float getScore() { return score; }
    public String getImageId1() { return imageId1; }
    public String getImageId2() { return imageId2; }

    public boolean isSuccess() {
        return "OK".equals(status);
    }
}