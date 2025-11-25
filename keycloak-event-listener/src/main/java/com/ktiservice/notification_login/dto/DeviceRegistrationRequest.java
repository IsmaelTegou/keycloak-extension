package com.ktiservice.notification_login.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DeviceRegistrationRequest {

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("token")
    private String token;

    @JsonProperty("platform")
    private String platform;

    @JsonProperty("deviceModel")
    private String deviceModel;

    @JsonProperty("osVersion")
    private String osVersion;

    @JsonProperty("appVersion")
    private String appVersion;

    public DeviceRegistrationRequest() {
    }

    // Getters and Setters

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }
}