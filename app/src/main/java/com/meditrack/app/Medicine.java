package com.meditrack.app;

public class Medicine {
    private int id;
    private String name;
    private String dosage;
    private String instructions;
    private String time;
    private String startDate;
    private String endDate;
    private String status; // "Pending", "Taken", "Missed"

    public Medicine(int id, String name, String dosage, String instructions, String time, String startDate, String endDate, String status) {
        this.id = id;
        this.name = name;
        this.dosage = dosage;
        this.instructions = instructions;
        this.time = time;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDosage() { return dosage; }
    public String getInstructions() { return instructions; }
    public String getTime() { return time; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
