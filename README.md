# Journal Website - Setup Instructions

This is a complete journal web application with HTML/CSS/JavaScript frontend and Java Servlet backend.

## Prerequisites

1. **Java Development Kit (JDK)** - Version 8 or higher
2. **Eclipse IDE for Enterprise Java and Web Developers**
3. **Apache Tomcat** - Version 9.0 or higher
4. **MySQL Database** - Version 5.7 or higher
5. **MySQL Connector/J** - JDBC driver for MySQL

## Project Structure

```
JournalApp/
├── src/
│   └── com/
│       └── journal/
│           ├── model/
│           │   └── Entry.java
│           ├── dao/
│           │   └── EntryDAO.java
│           ├── servlet/
│           │   └── EntryServlet.java
│           ├── filter/
│           │   └── CorsFilter.java
│           └── util/
│               └── DatabaseConnection.java
├── WebContent/
│   ├── WEB-INF/
│   │   ├── web.xml
│   │   └── lib/
│   │       ├── mysql-connector-java-8.0.xx.jar
│   │       └── gson-2.8.9.jar
│   ├── index.html
│   ├── styles.css
│   └── app.js
```

## Setup Steps

### 1. Database Setup

Open MySQL and run the following commands:

```sql
-- Create database
CREATE DATABASE journal_db;

-- Use the database
USE journal_db;

-- Create entries table
CREATE TABLE entries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    mood VARCHAR(50),
    date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 2. Eclipse Project Setup

#### Step 1: Create Dynamic Web Project
1. Open Eclipse
2. Go to **File → New → Dynamic Web Project**
3. Project name: `JournalApp`
4. Target runtime: Select your Apache Tomcat server (or create new runtime)
5. Dynamic web module version: 4.0
6. Click **Finish**

#### Step 2: Configure Project Structure
1. Create the following package structure in `src` folder:
   - `com.journal.model`
   - `com.journal.dao`
   - `com.journal.servlet`
   - `com.journal.filter`
   - `com.journal.util`

2. Copy the Java files to their respective packages:
   - `Entry.java` → `com.journal.model`
   - `EntryDAO.java` → `com.journal.dao`
   - `EntryServlet.java` → `com.journal.servlet`
   - `CorsFilter.java` → `com.journal.filter`
   - `DatabaseConnection.java` → `com.journal.util`

#### Step 3: Add Required Libraries
1. Download the following JAR files:
   - **MySQL Connector/J**: https://dev.mysql.com/downloads/connector/j/
   - **Gson**: https://repo1.maven.org/maven2/com/google/code/gson/gson/2.8.9/gson-2.8.9.jar

2. Add them to your project:
   - Right-click on project → **Properties**
   - Select **Java Build Path**
   - Go to **Libraries** tab
   - Click **Add External JARs**
   - Select the downloaded JAR files
   - Click **Apply and Close**

3. Copy JAR files to `WebContent/WEB-INF/lib/` folder

#### Step 4: Configure web.xml
1. If `web.xml` doesn't exist, create it:
   - Right-click `WebContent/WEB-INF`
   - **New → File**
   - Name: `web.xml`
   - Copy the content from `web.xml` file provided

#### Step 5: Add Frontend Files
1. Copy to `WebContent` folder:
   - `index.html`
   - `styles.css`
   - `app.js`

### 3. Configure Database Connection

Edit `DatabaseConnection.java`:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/journal_db";
private static final String DB_USER = "root";  // Your MySQL username
private static final String DB_PASSWORD = "";  // Your MySQL password
```

### 4. Configure Tomcat Server in Eclipse

1. Open **Servers** view (Window → Show View → Servers)
2. Right-click → **New → Server**
3. Select **Apache → Tomcat v9.0 Server**
4. Browse to your Tomcat installation directory
5. Click **Finish**

### 5. Deploy and Run

#### Method 1: Run from Eclipse
1. Right-click on project → **Run As → Run on Server**
2. Select your Tomcat server
3. Click **Finish**

#### Method 2: Export as WAR
1. Right-click on project → **Export → WAR file**
2. Choose destination
3. Deploy the WAR file to Tomcat's `webapps` folder
4. Start Tomcat

### 6. Access the Application

Open your browser and navigate to:
```
http://localhost:8080/JournalApp
```

## API Endpoints

The backend provides the following REST API endpoints:

- **GET** `/api/entries` - Get all journal entries
- **GET** `/api/entries/{id}` - Get specific entry by ID
- **POST** `/api/entries` - Create new entry
- **PUT** `/api/entries/{id}` - Update entry
- **DELETE** `/api/entries/{id}` - Delete entry

## Features

### Frontend
- Create, read, update, and delete journal entries
- Search functionality
- Calendar view showing entries by date
- Mood tracking with emojis
- Responsive design
- Beautiful, warm editorial aesthetic

### Backend
- RESTful API architecture
- MySQL database integration
- CORS enabled for cross-origin requests
- JSON data format
- Servlet-based architecture

## Troubleshooting

### Issue: 404 Error
- Check if Tomcat is running
- Verify the context path is correct
- Ensure all servlets are properly mapped in web.xml

### Issue: Database Connection Failed
- Verify MySQL is running
- Check database credentials in `DatabaseConnection.java`
- Ensure MySQL Connector JAR is in `WEB-INF/lib`

### Issue: CORS Error
- Verify `CorsFilter.java` is properly configured
- Check filter mapping in `web.xml`

### Issue: ClassNotFoundException for JDBC Driver
- Ensure mysql-connector-java JAR is in `WEB-INF/lib`
- Clean and rebuild the project

## Development Tips

1. **Enable Hot Deployment**: In Tomcat server configuration, enable "Serve modules without publishing"
2. **Logging**: Check Eclipse Console and Tomcat logs for debugging
3. **Database**: Use MySQL Workbench for easier database management
4. **Testing**: Use Postman or browser dev tools to test API endpoints

## Future Enhancements

- User authentication and authorization
- Image attachments for entries
- Export entries as PDF
- Tags and categories
- Advanced search filters
- Dark mode toggle
- Rich text editor
- Entry templates

## License

This project is open source and available for educational purposes.
