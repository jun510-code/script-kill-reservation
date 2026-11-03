package com.example.model;

import java.sql.Timestamp;

public class Review {
    private int id;
    private int userId;
    private String username;
    private int scriptId;
    private String scriptName;
    private int score;
    private String content;
    private Timestamp createTime;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getScriptId() { return scriptId; }
    public void setScriptId(int scriptId) { this.scriptId = scriptId; }
    public String getScriptName() { return scriptName; }
    public void setScriptName(String scriptName) { this.scriptName = scriptName; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
}
