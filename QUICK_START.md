# Quick Start Guide

## ✅ Current Status
Both applications are running successfully!

## What Was Fixed

**Problem:** Backend was crashing with SQLite JDBC error
**Solution:** Changed entity ID generation from `IDENTITY` to `AUTO`
**Result:** ✅ Backend and Frontend both running

## Running Applications

### Backend (Already Running)
- **Port:** 8080
- **URL:** http://localhost:8080
- **Status:** ✅ Running
- **Process:** Terminal ID 3

### Frontend (Already Running)
- **Type:** Java Swing GUI
- **Status:** ✅ Running (GUI window should be visible)
- **Process:** Terminal ID 4

## Login Credentials

```
Username: admin
Password: admin
```

## Stopping the Applications

To stop the applications, close the terminal windows or press `Ctrl+C` in each terminal.

## Restarting

If you need to restart:

```bash
# Stop current processes first, then:
cd blood-bank

# Start backend
.\start-backend.bat

# Start frontend (in a new terminal)
.\start-frontend.bat
```

## Features Available

1. **Dashboard** - View statistics and overview
2. **Donor Management** - Add, edit, view donors
3. **Donation Recording** - Record blood donations
4. **Inventory Management** - Track blood stock
5. **Blood Requests** - Manage blood requests
6. **Reports** - Generate reports

## API Endpoints

Base URL: `http://localhost:8080/api`

- `POST /auth/login` - Login
- `GET /donors` - List donors
- `POST /donors` - Add donor
- `GET /donations` - List donations
- `POST /donations` - Record donation
- `GET /inventory` - View inventory
- `GET /requests` - List requests
- `POST /requests` - Create request
- `GET /dashboard/stats` - Dashboard statistics

## Troubleshooting

### Backend Issues
- Check if port 8080 is free
- Verify Java 17+ is installed
- Check terminal output for errors

### Frontend Issues
- Ensure backend is running first
- Check if GUI window opened
- Verify no firewall blocking localhost:8080

### Database Issues
- Database file: `backend/bloodbank.db`
- Auto-created on first run
- Delete and restart if corrupted

## Files Modified

The following files were fixed:
- ✅ User.java
- ✅ Donor.java
- ✅ Donation.java
- ✅ BloodInventory.java
- ✅ BloodRequest.java

## Next Steps

1. Login to the application
2. Add some donors
3. Record donations
4. Check inventory
5. Create blood requests
6. View dashboard

Enjoy using the Blood Bank Management System!
