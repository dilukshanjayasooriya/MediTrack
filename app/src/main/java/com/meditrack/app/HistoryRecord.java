package com.meditrack.app;

public class HistoryRecord {
    private int id;
    private String medicineName;
    private String status; // "Taken" or "Missed"
    private String timestamp;

    public HistoryRecord(int id, String medicineName, String status, String timestamp) {
        this.id = id;
        this.medicineName = medicineName;
        this.status = status;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public String getMedicineName() { return medicineName; }
    public String getStatus() { return status; }
    public String getTimestamp() { return timestamp; }
}
