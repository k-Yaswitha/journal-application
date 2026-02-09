package com.journal.model;

import java.io.Serializable;
import java.util.Date;

public class Entry implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private String title;
    private String content;
    private String mood;
    private Date date;
    
    public Entry() {
        this.date = new Date();
    }
    
    public Entry(int id, String title, String content, String mood, Date date) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.mood = mood;
        this.date = date;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getMood() {
        return mood;
    }
    
    public void setMood(String mood) {
        this.mood = mood;
    }
    
    public Date getDate() {
        return date;
    }
    
    public void setDate(Date date) {
        this.date = date;
    }
    
    @Override
    public String toString() {
        return "Entry [id=" + id + ", title=" + title + ", date=" + date + "]";
    }
}
