# Blood Bank Application - Fixes Applied

## Issue Found and Fixed

### Problem: Backend Startup Failure

**Error:** `java.sql.SQLFeatureNotSupportedException: not implemented by SQLite JDBC driver`

**Root Cause:** 
- SQLite JDBC driver doesn't support `getGeneratedKeys()` method properly
- Hibernate 6.x with `GenerationType.IDENTITY` tries to use this unsupported feature
- This caused the backend to crash during entity persistence

### Solution Applied

Changed ID generation strategy in all entity classes from `IDENTITY` to `AUTO`:

**Files Modified:**
1. `backend/src/main/java/com/bloodbank/entity/User.java`
2. `backend/src/main/java/com/bloodbank/entity/Donor.java`
3. `backend/src/main/java/com/bloodbank/entity/Donation.java`
4. `backend/src/main/java/com/bloodbank/entity/BloodInventory.java`
5. `backend/src/main/java/com/bloodbank/entity/BloodRequest.java`

**Change Made:**
```java
// BEFORE (causing error)
@GeneratedValue(strategy = GenerationType.IDENTITY)

// AFTER (fixed)
@GeneratedValue(strategy = GenerationType.AUTO)
```

### Why This Works

- `GenerationType.AUTO` lets Hibernate choose the best strategy for the database
- For SQLite, it uses a sequence table approach that doesn't require `getGeneratedKeys()`
- This is compatible with SQLite JDBC driver limitations

## Current Status

### ✅ Backend
- **Status:** Running successfully
- **Port:** 8080
- **Database:** SQLite (bloodbank.db)
- **Endpoints:** All REST APIs available at http://localhost:8080/api

### ✅ Frontend
- **Status:** Running successfully
- **Type:** Java Swing GUI with FlatLaf theme
- **Connection:** Connects to backend at http://localhost:8080/api

## IDE Errors (Not Real Errors)

The IDE still shows errors in:
- `ApiClient.java` - Missing classpath entries (OkHttp, Gson)
- `AuthService.java` - Cannot find getter methods

**These are false positives** caused by IDE indexing issues. The code compiles and runs correctly.

### To Fix IDE Errors:
1. Restart your IDE
2. Or run: `mvn clean install` in both backend and frontend directories
3. Wait for IDE to re-index the project

## How to Run

### Start Backend:
```bash
cd blood-bank
.\start-backend.bat
```

### Start Frontend:
```bash
cd blood-bank
.\start-frontend.bat
```

Or use the combined check script:
```bash
cd blood-bank
.\check-and-fix.bat
```

## Default Login Credentials

- **Username:** admin
- **Password:** admin

## Testing the Application

1. Backend should be running on http://localhost:8080
2. Frontend GUI window should appear
3. Login with admin/admin
4. You can now:
   - Manage donors
   - Record donations
   - Track blood inventory
   - Handle blood requests
   - View dashboard statistics

## Technical Details

### Backend Stack:
- Spring Boot 3.2.0
- Spring Security with JWT
- Spring Data JPA
- Hibernate 6.3.1
- SQLite database
- Java 17+

### Frontend Stack:
- Java Swing
- FlatLaf UI theme
- OkHttp for HTTP client
- Gson for JSON parsing
- Java 17+

## Notes

- The database file `bloodbank.db` will be created automatically in the backend directory
- All tables are created automatically via Hibernate DDL
- JWT tokens expire after 24 hours (configurable in application.properties)
- The application uses in-memory session management

## Troubleshooting

If you encounter issues:

1. **Backend won't start:**
   - Check if port 8080 is already in use
   - Verify Java 17+ is installed
   - Delete `bloodbank.db` and restart

2. **Frontend won't connect:**
   - Ensure backend is running first
   - Check firewall settings
   - Verify backend URL in ApiClient.java

3. **IDE shows errors:**
   - These are indexing issues, not real errors
   - Run `mvn clean compile` in both projects
   - Restart IDE

## Success Confirmation

Both applications are now running successfully:
- ✅ Backend compiled and started without errors
- ✅ Frontend compiled and GUI launched
- ✅ Database connection established
- ✅ All entities properly configured
- ✅ REST APIs accessible
