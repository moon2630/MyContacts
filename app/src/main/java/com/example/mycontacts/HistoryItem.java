package com.example.mycontacts;

public class HistoryItem {
    private String header;
    private CallLogEntry callLogEntry;

    public HistoryItem(String header, CallLogEntry callLogEntry) {
        this.header = header;
        this.callLogEntry = callLogEntry;
    }

    public boolean isHeader() {
        return header != null;
    }

    public String getHeader() {
        return header;
    }

    public CallLogEntry getCallLogEntry() {
        return callLogEntry;
    }
}
