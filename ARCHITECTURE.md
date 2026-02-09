# Journal Application Architecture

## System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                             │
│  ┌────────────┐  ┌────────────┐  ┌────────────┐                │
│  │  HTML      │  │    CSS     │  │ JavaScript │                │
│  │ index.html │  │ styles.css │  │   app.js   │                │
│  └────────────┘  └────────────┘  └────────────┘                │
│       │                │                │                        │
│       └────────────────┴────────────────┘                        │
│                        │                                         │
│                   HTTP Requests                                  │
│                   (GET, POST, PUT, DELETE)                       │
└───────────────────────│──────────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────────┐
│                    WEB SERVER LAYER                              │
│                   (Apache Tomcat 9.0)                            │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                  Servlet Container                        │   │
│  │  ┌────────────┐         ┌────────────┐                  │   │
│  │  │ CorsFilter │────────▶│  Entry     │                  │   │
│  │  │            │         │  Servlet   │                  │   │
│  │  └────────────┘         └────────────┘                  │   │
│  │                              │                            │   │
│  │                              │ Uses                       │   │
│  │                              ▼                            │   │
│  │                    ┌───────────────┐                     │   │
│  │                    │   EntryDAO    │                     │   │
│  │                    └───────────────┘                     │   │
│  └────────────────────────│──────────────────────────────────┘   │
└───────────────────────────│──────────────────────────────────────┘
                            │ JDBC
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                      DATABASE LAYER                              │
│                     MySQL Database                               │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                    journal_db                             │   │
│  │  ┌──────────────────────────────────────────┐            │   │
│  │  │          entries table                    │            │   │
│  │  │  - id (PK)                                │            │   │
│  │  │  - title                                  │            │   │
│  │  │  - content                                │            │   │
│  │  │  - mood                                   │            │   │
│  │  │  - date                                   │            │   │
│  │  └──────────────────────────────────────────┘            │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

## Request Flow

### Creating a New Entry

```
User clicks "Save Entry"
        │
        ▼
JavaScript (app.js) validates form
        │
        ▼
POST /api/entries with JSON body
        │
        ▼
CorsFilter adds CORS headers
        │
        ▼
EntryServlet.doPost() receives request
        │
        ▼
Parse JSON → Create Entry object
        │
        ▼
EntryDAO.createEntry(entry)
        │
        ▼
Execute SQL INSERT statement
        │
        ▼
Return success/failure
        │
        ▼
Send JSON response to client
        │
        ▼
JavaScript updates UI
```

## Component Breakdown

### Frontend Components

**index.html**
- Structure of the application
- Three main views: Entries, New Entry, Calendar
- Modal for viewing entry details

**styles.css**
- Warm, editorial aesthetic design
- Responsive layout
- Animations and transitions
- Custom color palette

**app.js**
- State management
- API communication
- View switching
- Search functionality
- Calendar rendering
- Modal handling

### Backend Components

**Entry.java** (Model)
- Represents a journal entry
- Properties: id, title, content, mood, date

**EntryDAO.java** (Data Access Object)
- CRUD operations for entries
- SQL query execution
- Database interaction

**EntryServlet.java** (Controller)
- HTTP request handling
- URL routing
- JSON processing
- Response generation

**CorsFilter.java** (Filter)
- Cross-Origin Resource Sharing
- Adds CORS headers to responses
- Handles preflight requests

**DatabaseConnection.java** (Utility)
- Database connection management
- Connection pooling
- Table initialization

### Configuration Files

**web.xml**
- Servlet mappings
- Filter configuration
- Welcome files

**schema.sql**
- Database structure
- Table definitions
- Sample data

## API Endpoints

| Method | Endpoint              | Description           |
|--------|-----------------------|-----------------------|
| GET    | /api/entries          | Get all entries       |
| GET    | /api/entries/{id}     | Get single entry      |
| POST   | /api/entries          | Create new entry      |
| PUT    | /api/entries/{id}     | Update entry          |
| DELETE | /api/entries/{id}     | Delete entry          |

## Data Flow

### Reading Entries
```
Browser → GET /api/entries → EntryServlet → EntryDAO → MySQL
MySQL → ResultSet → Entry objects → JSON → Response → Browser
```

### Creating Entry
```
Browser → POST /api/entries + JSON → EntryServlet
→ Parse JSON → Entry object → EntryDAO → INSERT SQL → MySQL
MySQL → Success → JSON response → Browser → Update UI
```

## Technology Stack

| Layer              | Technology           |
|--------------------|----------------------|
| Frontend           | HTML5, CSS3, ES6 JS  |
| Server             | Apache Tomcat 9      |
| Backend Language   | Java 8+              |
| Framework          | Java Servlets        |
| Database           | MySQL 5.7+           |
| Data Format        | JSON                 |
| JDBC Driver        | MySQL Connector/J    |
| JSON Library       | Google Gson          |

## Security Features

- CORS enabled for cross-origin requests
- SQL injection prevention via PreparedStatements
- Input validation on both frontend and backend
- XSS prevention through proper escaping

## Design Patterns Used

1. **MVC (Model-View-Controller)**
   - Model: Entry.java
   - View: HTML/CSS/JS frontend
   - Controller: EntryServlet.java

2. **DAO (Data Access Object)**
   - EntryDAO.java abstracts database operations

3. **Filter Pattern**
   - CorsFilter.java for cross-cutting concerns

4. **Singleton Pattern**
   - DatabaseConnection maintains single connection

## Development Workflow

1. User interacts with HTML interface
2. JavaScript handles UI events
3. JavaScript makes HTTP requests to backend
4. Servlet processes request
5. DAO performs database operations
6. Results returned as JSON
7. JavaScript updates UI dynamically
