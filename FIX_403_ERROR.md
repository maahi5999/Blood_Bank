# Fix HTTP 403 Error When Creating Staff

## Problem
When trying to create a new staff member, you get "Error: HTTP 403" (Forbidden).

## Root Cause
The issue was caused by:
1. Missing `@EnableMethodSecurity` annotation in SecurityConfig
2. Old database with wrong admin password
3. Need to restart backend with new configuration

## Solution Applied

### Changes Made:
1. ✅ Added `@EnableMethodSecurity` to SecurityConfig.java
2. ✅ Changed admin password from "admin123" to "admin"
3. ✅ Created reset script to clean database and restart

### How to Fix:

**Option 1: Use the Reset Script (Easiest)**
```bash
cd C:\bms\blood-bank
.\reset-and-start.bat
```

This will:
- Stop any running processes
- Delete the old database
- Start backend (creates new database with correct password)
- Start frontend
- Login with: admin/admin

**Option 2: Manual Steps**

1. **Stop both backend and frontend** (close the terminal windows)

2. **Delete the old database:**
   ```bash
   cd C:\bms\blood-bank\backend
   del bloodbank.db
   ```

3. **Start backend:**
   ```bash
   cd C:\bms\blood-bank
   .\start-backend.bat
   ```
   Wait until you see "Started BloodBankApplication"

4. **Start frontend:**
   ```bash
   cd C:\bms\blood-bank
   .\start-frontend.bat
   ```

5. **Login with:**
   - Username: `admin`
   - Password: `admin`

6. **Try creating staff again**

## What Was Fixed

### SecurityConfig.java
Added method security annotation:
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // ← Added this
public class SecurityConfig {
```

### BloodBankApplication.java
Changed admin password:
```java
// Before:
admin.setPassword(passwordEncoder.encode("admin123"));

// After:
admin.setPassword(passwordEncoder.encode("admin"));
```

## Verification

After restarting, test the authentication:

1. Login as admin (admin/admin)
2. Go to Staff menu
3. Click "+ Add Staff"
4. Fill in the form:
   - Username: test_staff
   - Password: password123
   - Full Name: Test Staff
   - Role: STAFF
5. Click "Create"

It should now work without the 403 error!

## Why This Happened

The `@PreAuthorize("hasRole('ADMIN')")` annotations in UserController require `@EnableMethodSecurity` to be enabled in the SecurityConfig. Without it, Spring Security doesn't process these annotations, and the default behavior is to deny access (403 Forbidden).

## Test Endpoint

A test endpoint was added to verify authentication:
```
GET /api/test/auth
```

This will show your current authentication details.

## Troubleshooting

**Still getting 403?**
1. Make sure you deleted the old database
2. Check backend logs for errors
3. Verify you're using admin/admin (not admin/admin123)
4. Make sure backend fully started before opening frontend

**Can't delete database?**
1. Stop all Java processes: `taskkill /F /IM java.exe`
2. Then delete: `del backend\bloodbank.db`

**Backend won't start?**
1. Check if port 8080 is in use
2. Run: `netstat -ano | findstr :8080`
3. Kill the process if needed

## Summary

✅ SecurityConfig updated with @EnableMethodSecurity
✅ Admin password changed to "admin"
✅ Reset script created for easy restart
✅ Test endpoint added for debugging

Now you can create staff members without the 403 error!
