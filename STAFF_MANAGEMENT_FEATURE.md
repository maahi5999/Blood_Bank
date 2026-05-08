# Staff Management Feature

## Overview
Added a complete Staff Management feature that allows administrators to view, create, and delete staff members.

## Features Added

### 1. Backend APIs

**New Controller:** `UserController.java`
- `GET /api/users` - Get all users (Admin only)
- `GET /api/users/staff` - Get all staff members (Admin only)
- `POST /api/users` - Create new user/staff (Admin only)
- `DELETE /api/users/{id}` - Delete user (Admin only)
- `GET /api/users/count` - Get user statistics (Admin only)

**New Service:** `UserService.java`
- User creation with password encryption
- Username uniqueness validation
- Role-based user management
- Protection against deleting admin users
- User count statistics

**Updated Files:**
- `UserRepository.java` - Added `findByRole()` method
- `SecurityConfig.java` - Added `/api/users/**` endpoint protection

### 2. Frontend UI

**New Panel:** `StaffPanel.java`
- View all users in a table
- Display statistics (Total Staff, Total Users)
- Add new staff with dialog form
- Delete staff with confirmation
- Role selection (STAFF/ADMIN)
- Real-time data refresh

**New Model:** `User.java`
- Frontend model for user data

**Updated:** `MainFrame.java`
- Added "Staff" menu item (visible only to admins)
- Conditional menu rendering based on user role
- Navigation to Staff panel

### 3. Security Features

- Only ADMIN role can access staff management
- Cannot delete admin users (protected)
- Username uniqueness validation
- Password encryption using BCrypt
- JWT token-based authentication

## How to Use

### For Administrators:

1. **Login as Admin**
   - Username: `admin`
   - Password: `admin`

2. **Access Staff Management**
   - Click on "👨‍💼 Staff" in the sidebar menu
   - This menu is only visible to admin users

3. **View Staff**
   - See all users in the system
   - View statistics: Total Staff and Total Users
   - Table shows: ID, Username, Full Name, Role

4. **Add New Staff**
   - Click "+ Add Staff" button
   - Fill in the form:
     - Username (required, must be unique)
     - Password (required)
     - Full Name (optional)
     - Role (STAFF or ADMIN)
   - Click "Create"

5. **Delete Staff**
   - Click "Delete" button in the Actions column
   - Confirm deletion
   - Note: Cannot delete admin users

### For Staff Users:

- Staff users do NOT see the "Staff" menu
- They have access to all other features
- They cannot manage other users

## API Examples

### Create Staff
```bash
POST /api/users
Authorization: Bearer {admin-token}
Content-Type: application/json

{
  "username": "john_staff",
  "password": "password123",
  "fullName": "John Doe",
  "role": "STAFF"
}
```

### Get All Staff
```bash
GET /api/users/staff
Authorization: Bearer {admin-token}
```

### Delete User
```bash
DELETE /api/users/5
Authorization: Bearer {admin-token}
```

### Get User Counts
```bash
GET /api/users/count
Authorization: Bearer {admin-token}
```

## Files Created

### Backend:
- `backend/src/main/java/com/bloodbank/controller/UserController.java`
- `backend/src/main/java/com/bloodbank/service/UserService.java`

### Frontend:
- `frontend/src/main/java/com/bloodbank/ui/screens/StaffPanel.java`
- `frontend/src/main/java/com/bloodbank/ui/model/User.java`

### Modified:
- `backend/src/main/java/com/bloodbank/repository/UserRepository.java`
- `backend/src/main/java/com/bloodbank/security/SecurityConfig.java`
- `frontend/src/main/java/com/bloodbank/ui/screens/MainFrame.java`

## Testing

1. **Restart Backend:**
   ```bash
   cd blood-bank
   .\start-backend.bat
   ```

2. **Restart Frontend:**
   ```bash
   cd blood-bank
   .\start-frontend.bat
   ```

3. **Login as Admin:**
   - Username: `admin`
   - Password: `admin`

4. **Test Features:**
   - Navigate to Staff menu
   - View existing users
   - Create a new staff member
   - Try to delete a staff member
   - Verify admin users cannot be deleted

## Security Notes

- All staff management endpoints require ADMIN role
- Passwords are encrypted using BCrypt
- JWT tokens are validated for all requests
- Admin users are protected from deletion
- Username uniqueness is enforced

## Future Enhancements

Possible improvements:
- Edit user details
- Change password functionality
- User activity logs
- Role permissions customization
- Bulk user operations
- User status (active/inactive)
- Password strength requirements
- Email notifications

## Troubleshooting

**Issue:** Staff menu not visible
- **Solution:** Make sure you're logged in as admin

**Issue:** Cannot create user
- **Solution:** Check if username already exists

**Issue:** Cannot delete user
- **Solution:** Cannot delete admin users (by design)

**Issue:** 403 Forbidden error
- **Solution:** Only admins can access staff management

Enjoy the new Staff Management feature!
