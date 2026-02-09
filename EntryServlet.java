package com.journal.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.journal.dao.EntryDAO;
import com.journal.model.Entry;
import com.journal.util.DatabaseConnection;

@WebServlet("/api/entries/*")
public class EntryServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private EntryDAO entryDAO;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        super.init();
        DatabaseConnection.initializeDatabase();
        Connection connection = DatabaseConnection.getConnection();
        entryDAO = new EntryDAO(connection);
        gson = new Gson();
    }
    
    // Enable CORS
    private void enableCORS(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }
    
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        enableCORS(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }
    
    // GET - Retrieve all entries or single entry by ID
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        enableCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // Get all entries
                List<Entry> entries = entryDAO.getAllEntries();
                String json = gson.toJson(entries);
                out.print(json);
            } else {
                // Get entry by ID
                int id = Integer.parseInt(pathInfo.substring(1));
                Entry entry = entryDAO.getEntryById(id);
                
                if (entry != null) {
                    String json = gson.toJson(entry);
                    out.print(json);
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\":\"Entry not found\"}");
                }
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid entry ID\"}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Server error\"}");
            e.printStackTrace();
        }
        
        out.flush();
    }
    
    // POST - Create new entry
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        enableCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        
        try {
            // Read request body
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            
            // Parse JSON
            JsonObject jsonObject = JsonParser.parseString(sb.toString()).getAsJsonObject();
            
            Entry entry = new Entry();
            entry.setTitle(jsonObject.get("title").getAsString());
            entry.setContent(jsonObject.get("content").getAsString());
            
            if (jsonObject.has("mood") && !jsonObject.get("mood").isJsonNull()) {
                entry.setMood(jsonObject.get("mood").getAsString());
            }
            
            if (jsonObject.has("date") && !jsonObject.get("date").isJsonNull()) {
                String dateStr = jsonObject.get("date").getAsString();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
                Date date = sdf.parse(dateStr);
                entry.setDate(date);
            } else {
                entry.setDate(new Date());
            }
            
            boolean success = entryDAO.createEntry(entry);
            
            if (success) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.print("{\"success\":true,\"message\":\"Entry created successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print("{\"success\":false,\"message\":\"Failed to create entry\"}");
            }
            
        } catch (ParseException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid date format\"}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid request data\"}");
            e.printStackTrace();
        }
        
        out.flush();
    }
    
    // PUT - Update entry
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        enableCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\":\"Entry ID is required\"}");
                return;
            }
            
            int id = Integer.parseInt(pathInfo.substring(1));
            
            // Read request body
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            
            // Parse JSON
            JsonObject jsonObject = JsonParser.parseString(sb.toString()).getAsJsonObject();
            
            Entry entry = new Entry();
            entry.setId(id);
            entry.setTitle(jsonObject.get("title").getAsString());
            entry.setContent(jsonObject.get("content").getAsString());
            
            if (jsonObject.has("mood") && !jsonObject.get("mood").isJsonNull()) {
                entry.setMood(jsonObject.get("mood").getAsString());
            }
            
            if (jsonObject.has("date") && !jsonObject.get("date").isJsonNull()) {
                String dateStr = jsonObject.get("date").getAsString();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
                Date date = sdf.parse(dateStr);
                entry.setDate(date);
            } else {
                entry.setDate(new Date());
            }
            
            boolean success = entryDAO.updateEntry(entry);
            
            if (success) {
                out.print("{\"success\":true,\"message\":\"Entry updated successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"success\":false,\"message\":\"Entry not found\"}");
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid entry ID\"}");
        } catch (ParseException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid date format\"}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid request data\"}");
            e.printStackTrace();
        }
        
        out.flush();
    }
    
    // DELETE - Delete entry
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        enableCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\":\"Entry ID is required\"}");
                return;
            }
            
            int id = Integer.parseInt(pathInfo.substring(1));
            boolean success = entryDAO.deleteEntry(id);
            
            if (success) {
                out.print("{\"success\":true,\"message\":\"Entry deleted successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"success\":false,\"message\":\"Entry not found\"}");
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid entry ID\"}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Server error\"}");
            e.printStackTrace();
        }
        
        out.flush();
    }
}
