package com.umpsa.hazemonitor;

public class HazeRecord {
    private String recordId;
    private String locationName;
    private String state;
    private int apiReading;
    private String hazeStatus;
    private String recommendation;
    private String date;
    private String time;
    private String recordedBy;

    // Empty constructor required for Firebase Realtime Database
    public HazeRecord() {
    }

    public HazeRecord(String recordId, String locationName, String state, int apiReading,
                      String hazeStatus, String recommendation, String date, String time, String recordedBy) {
        this.recordId = recordId;
        this.locationName = locationName;
        this.state = state;
        this.apiReading = apiReading;
        this.hazeStatus = hazeStatus;
        this.recommendation = recommendation;
        this.date = date;
        this.time = time;
        this.recordedBy = recordedBy;
    }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public int getApiReading() { return apiReading; }
    public void setApiReading(int apiReading) { this.apiReading = apiReading; }

    public String getHazeStatus() { return hazeStatus; }
    public void setHazeStatus(String hazeStatus) { this.hazeStatus = hazeStatus; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getRecordedBy() { return recordedBy; }
    public void setRecordedBy(String recordedBy) { this.recordedBy = recordedBy; }
}