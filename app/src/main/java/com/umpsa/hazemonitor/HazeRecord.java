package com.umpsa.hazemonitor;

public class HazeRecord {
    public String recordId;
    public String locationName;
    public String state;
    public String date;
    public String time;
    public int apiReading;
    public double pm25;
    public double pm10;
    public double temperature;
    public double humidity;
    public String hazeStatus;
    public String recommendation;

    // Empty constructor required for Firebase
    public HazeRecord() {
    }

    public HazeRecord(String recordId, String locationName, String state, String date, String time,
                      int apiReading, double pm25, double pm10, double temperature, double humidity,
                      String hazeStatus, String recommendation) {
        this.recordId = recordId;
        this.locationName = locationName;
        this.state = state;
        this.date = date;
        this.time = time;
        this.apiReading = apiReading;
        this.pm25 = pm25;
        this.pm10 = pm10;
        this.temperature = temperature;
        this.humidity = humidity;
        this.hazeStatus = hazeStatus;
        this.recommendation = recommendation;
    }
}