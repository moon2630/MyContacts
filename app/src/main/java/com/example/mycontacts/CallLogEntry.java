package com.example.mycontacts;

import java.util.Date;

public class CallLogEntry {
    private String number;
    private Date date;
    private String name;
    private String imagePath;
    private int callType;
    private int count;

    public CallLogEntry(String number, Date date, String name, String imagePath, int callType, int count) {
        this.number = number;
        this.date = date;
        this.name = name;
        this.imagePath = imagePath;
        this.callType = callType;
        this.count = count;
    }


    public String getNumber() {
        return number;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public String getImagePath() {
        return imagePath;
    }

    public int getCallType() {
        return callType;
    }

    public int getCount() {
        return count;
    }

    public void incrementCount() {
        this.count++;
    }
}
