package com.ktiservice.notification_login.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationRequest {

    @JsonProperty("eventId")
    private String eventId;

    @JsonProperty("sourceType")
    private String sourceType;

    @JsonProperty("sourceId")
    private String sourceId;

    @JsonProperty("recipient")
    private Recipient recipient;

    @JsonProperty("channels")
    private List<String> channels;

    @JsonProperty("templateType")
    private String templateType;

    @JsonProperty("priority")
    private String priority;

    @JsonProperty("scheduledAt")
    private String scheduledAt;

    @JsonProperty("expiresAt")
    private String expiresAt;

    @JsonProperty("sourceData")
    private Map<String, Object> sourceData;

    @JsonProperty("customData")
    private Map<String, Object> customData;
}

