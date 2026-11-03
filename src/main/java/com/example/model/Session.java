package com.example.model;

import java.sql.Timestamp;

public class Session {
    private int id;
    private int scriptId;
    private String scriptName;
    private Timestamp sessionTime;
    private int maxPlayers;
    private int bookedCount;
    private int status;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getScriptId() { return scriptId; }
    public void setScriptId(int scriptId) { this.scriptId = scriptId; }
    public String getScriptName() { return scriptName; }
    public void setScriptName(String scriptName) { this.scriptName = scriptName; }
    public Timestamp getSessionTime() { return sessionTime; }
    public void setSessionTime(Timestamp sessionTime) { this.sessionTime = sessionTime; }
    public int getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }
    public int getBookedCount() { return bookedCount; }
    public void setBookedCount(int bookedCount) { this.bookedCount = bookedCount; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
}
