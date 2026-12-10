package com.iykyk.jeevansignal;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.UUID;

final class EmergencyReport {
    final String id;
    final long createdAt;
    final String language;
    final String emergencyType;
    final String description;
    final int people;
    final String injuries;
    final String location;

    EmergencyReport(String language, String emergencyType, String description,
                    int people, String injuries, String location) {
        this(UUID.randomUUID().toString(), System.currentTimeMillis(), language,
                emergencyType, description, people, injuries, location);
    }

    private EmergencyReport(String id, long createdAt, String language, String emergencyType,
                            String description, int people, String injuries, String location) {
        this.id = id;
        this.createdAt = createdAt;
        this.language = language;
        this.emergencyType = emergencyType;
        this.description = description;
        this.people = people;
        this.injuries = injuries;
        this.location = location;
    }

    String shortId() {
        return "JS-" + id.substring(0, 8).toUpperCase(java.util.Locale.ROOT);
    }

    JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("language", language)
                .put("emergencyType", emergencyType)
                .put("description", description)
                .put("people", people)
                .put("injuries", injuries)
                .put("location", location);
    }

    static EmergencyReport fromJson(String id, long createdAt, JSONObject json) throws JSONException {
        return new EmergencyReport(
                id,
                createdAt,
                json.getString("language"),
                json.getString("emergencyType"),
                json.getString("description"),
                json.getInt("people"),
                json.optString("injuries", ""),
                json.optString("location", "")
        );
    }
}
