package com.moviestore.model;

public class Format {
    private String formatId;
    private String formatType;
    private boolean availabilityStatus;
    private String title;

    public Format(String formatId, String formatType, boolean availabilityStatus, String title) {
        this.formatId = formatId;
        this.formatType = formatType;
        this.availabilityStatus = availabilityStatus;
        this.title = title;
    }

    public String getFormatId() { return formatId; }
    public void setFormatId(String formatId) { this.formatId = formatId; }

    public String getFormatType() { return formatType; }
    public void setFormatType(String formatType) { this.formatType = formatType; }

    public boolean isAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(boolean availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
}
