# Journal Website - Quick Start Guide

## 🚀 Getting Started in 5 Minutes

### Step 1: Install Prerequisites (5-10 minutes)
1. **Java JDK 8+**: Download from https://www.oracle.com/java/technologies/downloads/
2. **Eclipse IDE**: Download "Eclipse IDE for Enterprise Java and Web Developers" from https://www.eclipse.org/downloads/
3. **MySQL**: Download from https://dev.mysql.com/downloads/mysql/
4. **Apache Tomcat 9**: Download from https://tomcat.apache.org/download-90.cgi

### Step 2: Setup Database (2 minutes)
```bash
# Open MySQL Command Line or MySQL Workbench
# Run the schema.sql file or execute these commands:

CREATE DATABASE journal_db;
USE journal_db;

CREATE TABLE entries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    mood VARCHAR(50),
    date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Step 3: Setup Eclipse Project (5 minutes)

1. **Create New Dynamic Web Project**
   - File → New → Dynamic Web Project
   - Name: `JournalApp`
   - Click Finish

2. **Create Package Structure in `src` folder:**
   ```
   src/
   └── com/journal/
       ├── model/
       ├── dao/
       ├── servlet/
       ├── filter/
       └── util/
   ```

3. **Copy Java Files to Packages:**
   - `Entry.java` → `src/com/journal/model/`
   - `EntryDAO.java` → `src/com/journal/dao/`
   - `EntryServlet.java` → `src/com/journal/servlet/`
   - `CorsFilter.java` → `src/com/journal/filter/`
   - `DatabaseConnection.java` → `src/com/journal/util/`

4. **Copy Frontend Files to `WebContent/`:**
   - `index.html`
   - `styles.css`
   - `app.js`

5. **Copy `web.xml` to `WebContent/WEB-INF/`**

### Step 4: Add Required Libraries (3 minutes)

1. Download these JAR files:
   - MySQL Connector: https://dev.mysql.com/downloads/connector/j/
   - Gson: https://repo1.maven.org/maven2/com/google/code/gson/gson/2.8.9/gson-2.8.9.jar

2. Add to project:
   - Create folder: `WebContent/WEB-INF/lib/`
   - Copy both JAR files into this folder
   - Right-click project → Build Path → Configure Build Path → Libraries → Add JARs
   - Select the JARs from `WEB-INF/lib/`

### Step 5: Configure Database (1 minute)

Edit `DatabaseConnection.java` with your MySQL credentials:
```java
private static final String DB_USER = "root";     // Your MySQL username
private static final String DB_PASSWORD = "your_password";  // Your MySQL password
```

### Step 6: Configure Tomcat in Eclipse (2 minutes)

1. Window → Preferences → Server → Runtime Environments
2. Add → Apache Tomcat v9.0
3. Browse to your Tomcat installation folder
4. Click Finish

### Step 7: Run the Application! (1 minute)

1. Right-click project → Run As → Run on Server
2. Select Tomcat v9.0
3. Click Finish
4. Browser will open automatically at: `http://localhost:8080/JournalApp`

## 🎨 What You'll See

Your journal application with:
- ✨ Beautiful warm, editorial design
- 📝 Create, edit, and delete journal entries
- 🔍 Search through your entries
- 📅 Calendar view of your entries
- 😊 Mood tracking with emojis
- 📱 Responsive design for all devices

## 📁 Project File Locations

### In Eclipse Project:
```
JournalApp/
├── src/
│   └── com/journal/
│       ├── model/Entry.java
│       ├── dao/EntryDAO.java
│       ├── servlet/EntryServlet.java
│       ├── filter/CorsFilter.java
│       └── util/DatabaseConnection.java
│
└── WebContent/
    ├── index.html
    ├── styles.css
    ├── app.js
    └── WEB-INF/
        ├── web.xml
        └── lib/
            ├── mysql-connector-java-8.0.xx.jar
            └── gson-2.8.9.jar
```

## 🔧 Common Issues & Solutions

### MySQL Connection Error
```
Problem: Can't connect to MySQL
Solution: 
- Check MySQL is running
- Verify username/password in DatabaseConnection.java
- Ensure MySQL Connector JAR is in WEB-INF/lib
```

### 404 Error
```
Problem: Page not found
Solution:
- Check URL: http://localhost:8080/JournalApp
- Verify Tomcat is running
- Check project name matches URL
```

### CORS Error in Browser Console
```
Problem: Cross-Origin Request Blocked
Solution:
- Verify CorsFilter.java is in correct package
- Check web.xml has filter mapping
- Rebuild project (Project → Clean)
```

## 📚 API Endpoints for Testing

Test with Postman or browser:

```
GET    http://localhost:8080/JournalApp/api/entries
POST   http://localhost:8080/JournalApp/api/entries
PUT    http://localhost:8080/JournalApp/api/entries/1
DELETE http://localhost:8080/JournalApp/api/entries/1
```

Example POST body:
```json
{
  "title": "Test Entry",
  "content": "This is a test entry created via API",
  "mood": "happy",
  "date": "2026-02-09T10:00:00.000Z"
}
```

## 🎯 Next Steps

After getting it running:
1. Create your first journal entry
2. Try the search feature
3. Explore the calendar view
4. Customize the design to your liking
5. Add more features!

## 💡 Tips

- Use Eclipse's auto-import (Ctrl+Shift+O) to fix import statements
- Check Eclipse Console for server logs
- Press F5 in browser to refresh after changes
- Use Chrome DevTools to debug JavaScript

## 🆘 Need Help?

Check the detailed README.md file for:
- Complete setup instructions
- Database schema details
- Architecture explanation
- Troubleshooting guide
- Enhancement ideas

Happy Journaling! ✍️
