package com.journal.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.journal.model.Entry;

public class EntryDAO {
    
    private Connection connection;
    
    public EntryDAO(Connection connection) {
        this.connection = connection;
    }
    
    // Create entry
    public boolean createEntry(Entry entry) {
        String sql = "INSERT INTO entries (title, content, mood, date) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, entry.getTitle());
            stmt.setString(2, entry.getContent());
            stmt.setString(3, entry.getMood());
            stmt.setTimestamp(4, new Timestamp(entry.getDate().getTime()));
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get all entries
    public List<Entry> getAllEntries() {
        List<Entry> entries = new ArrayList<>();
        String sql = "SELECT * FROM entries ORDER BY date DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Entry entry = new Entry();
                entry.setId(rs.getInt("id"));
                entry.setTitle(rs.getString("title"));
                entry.setContent(rs.getString("content"));
                entry.setMood(rs.getString("mood"));
                entry.setDate(rs.getTimestamp("date"));
                entries.add(entry);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return entries;
    }
    
    // Get entry by ID
    public Entry getEntryById(int id) {
        String sql = "SELECT * FROM entries WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Entry entry = new Entry();
                entry.setId(rs.getInt("id"));
                entry.setTitle(rs.getString("title"));
                entry.setContent(rs.getString("content"));
                entry.setMood(rs.getString("mood"));
                entry.setDate(rs.getTimestamp("date"));
                return entry;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // Update entry
    public boolean updateEntry(Entry entry) {
        String sql = "UPDATE entries SET title = ?, content = ?, mood = ?, date = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, entry.getTitle());
            stmt.setString(2, entry.getContent());
            stmt.setString(3, entry.getMood());
            stmt.setTimestamp(4, new Timestamp(entry.getDate().getTime()));
            stmt.setInt(5, entry.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete entry
    public boolean deleteEntry(int id) {
        String sql = "DELETE FROM entries WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Search entries
    public List<Entry> searchEntries(String keyword) {
        List<Entry> entries = new ArrayList<>();
        String sql = "SELECT * FROM entries WHERE title LIKE ? OR content LIKE ? ORDER BY date DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Entry entry = new Entry();
                entry.setId(rs.getInt("id"));
                entry.setTitle(rs.getString("title"));
                entry.setContent(rs.getString("content"));
                entry.setMood(rs.getString("mood"));
                entry.setDate(rs.getTimestamp("date"));
                entries.add(entry);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return entries;
    }
}
