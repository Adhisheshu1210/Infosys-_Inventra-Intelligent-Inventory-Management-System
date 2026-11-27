# 🔐 Complete Authentication System Documentation
## From Login to End - All Details

---

## 📋 Table of Contents
1. [System Overview](#system-overview)
2. [User Entity & Database Schema](#user-entity--database-schema)
3. [Complete Authentication Flow](#complete-authentication-flow)
4. [All Endpoints Reference](#all-endpoints-reference)
5. [Security Configuration](#security-configuration)
6. [Email Service](#email-service)
7. [JWT Token Management](#jwt-token-management)
8. [Session Management](#session-management)
9. [Error Handling](#error-handling)
10. [Testing Guide](#testing-guide)

---

## 🎯 System Overview

### Technology Stack
- **Framework**: Spring Boot 3.x
- **Security**: Custom JWT + Session-based authentication
- **Database**: MySQL (inventra database)
- **Email**: Gmail SMTP
- **Password Encryption**: BCryptPasswordEncoder
- **Token**: JWT (JSON Web Token)

### Key Features
✅ User Registration with Email Verification (OTP)  
✅ Secure Login with JWT Token Generation  
✅ Session Management  
✅ Forgot Password with Reset Token  
✅ Password Reset via Email Link  
✅ User Roles (ADMIN, MANAGER, STAFF)  
✅ Logout Functionality  
✅ Duplicate Email Prevention  
✅ Unverified User Handling  

---

## 📊 User Entity & Database Schema

### User Table Structure
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) UNIQUE,
    email VARCHAR(255) UNIQUE,
    password VARCHAR(255),
    role VARCHAR(50),
    reset_token VARCHAR(255),
    otp VARCHAR(6),
    verified BOOLEAN DEFAULT FALSE
);
```

### User Entity (Java)
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;

    @Column(unique = true)
    private String email;

    private String password; // BCrypt encrypted

    private String role; // ADMIN / MANAGER / STAFF

    @Column(name = "reset_token")
    private String resetToken; // For password reset

    private String otp; // 6-digit OTP
    
    private boolean verified; // Email verification status
}
```

### User Roles
- **ADMIN**: Full system access
- **MANAGER**: Management level access
- **STAFF**: Standard user access

---

## 🔄 Complete Authentication Flow

### 1️⃣ SIGNUP FLOW (2-Step Verification)

#### Step 1: User Registration & OTP Generation
```
User visits: http://localhost:8080/signup
```

**Form Fields:**
- Username (required)
- Email (must end with @gmail.com)
- Password (minimum 8 characters)
- Confirm Password
- Role (ADMIN, MANAGER, STAFF)

**Backend Process:**
1. Validate email format (@gmail.com)
2. Validate password length (≥8 characters)
3. Check password match
4. Check for duplicate email:
   - If email exists & verified → Error: "Email already registered"
   - If email exists & NOT verified → Redirect to OTP verification
   - If email is new → Proceed
5. Delete any previous unverified account with same email
6. Encrypt password using BCrypt
7. Generate 6-digit OTP (100000-999999)
8. Save user as **UNVERIFIED** (temporary data)
9. Send OTP via email
10. Log OTP to console (for testing)
11. Redirect to OTP verification page

**Important:**
- User data is **TEMPORARY** until email is verified
- If OTP is wrong, the unverified account is **DELETED**

**Endpoint:**
```
POST /send-otp
Parameters:
  - username: String
  - email: String
  - password: String
  - confirmPassword: String
  - role: String
```

#### Step 2: Email Verification (OTP)
```
User redirected to: http://localhost:8080/verify-otp-page
```

**Process:**
1. User enters 6-digit OTP received via email
2. Backend validates OTP
3. Two scenarios:
   
   **✅ Correct OTP:**
   - Set `verified = true`
   - Clear OTP field
   - Save user permanently in database
   - Redirect to login page with success message
   
   **❌ Wrong OTP:**
   - Delete unverified user from database
   - User must register again
   - Redirect to signup page with error

**Endpoint:**
```
POST /verify-otp
Parameters:
  - email: String
  - otp: String (6 digits)
```

**Console Logs:**

*During Registration:*
```
================ OTP SENT - DATA NOT YET CONFIRMED ================
Username: john_doe
Email: john@gmail.com
Role: ADMIN
Verified: false
OTP: 123456 (generated)
Status: ⏳ TEMPORARY DATA - Waiting for OTP verification
⚠️  If OTP is not verified, this account will be deleted
====================================================================
```

*After Successful Verification:*
```
✅✅✅ EMAIL VERIFIED - DATA NOW STORED IN DATABASE ✅✅✅
Username: john_doe
Email: john@gmail.com
Role: ADMIN
Verified: true
OTP: CLEARED
Status: ✅ PERMANENTLY STORED - Account is now active!
==============================================================
```

---

### 2️⃣ LOGIN FLOW

```
User visits: http://localhost:8080/  (login page)
```

**Form Fields:**
- Email
- Password

**Backend Process:**
1. Find user by email
2. Check if user exists:
   - If not found → Error: "Email not registered"
3. Check if email is verified:
   - If `verified = false` → Generate new OTP → Send email → Redirect to OTP page
4. Validate password using BCrypt
5. If password matches:
   - Generate JWT token
   - Store user info in HTTP Session:
     - `username`
     - `userId`
     - `userEmail`
     - `userRole`
   - Redirect to `/dashboard`
6. If password wrong → Error: "Invalid password"

**Endpoint:**
```
POST /do-login
Parameters:
  - email: String
  - password: String
Response:
  - Success: JWT token + redirect to dashboard
  - Failure: Error message
```

**Session Data Stored:**
```java
session.setAttribute("username", user.getUsername());
session.setAttribute("userId", user.getId());
session.setAttribute("userEmail", user.getEmail());
session.setAttribute("userRole", user.getRole());
```

**Unverified User Handling:**
If user tries to login with unverified email:
1. Generate new OTP
2. Update OTP in database
3. Send email with new OTP
4. Redirect to `/verify-otp-page`
5. Show message: "Your account is pending email verification. A new OTP has been sent."

---

### 3️⃣ FORGOT PASSWORD FLOW

```
User visits: http://localhost:8080/forgot
```

**Form Fields:**
- Email

**Backend Process:**
1. Find user by email
2. If user not found → Error: "Email not found"
3. Generate UUID reset token (`UUID.randomUUID().toString()`)
4. Save reset token to user record
5. Send reset link via email: `http://localhost:8080/reset-password/{token}`
6. Show success message

**Endpoint:**
```
POST /forgot-password
Parameters:
  - email: String
```

**Email Content:**
```
Subject: Inventra - Reset Password

Hello,

Click the link below to reset your password:
http://localhost:8080/reset-password/{token}

This link will expire in 24 hours.

If you didn't request this, please ignore this email.

Regards,
Inventra Team
```

---

### 4️⃣ PASSWORD RESET FLOW

```
User clicks link from email: http://localhost:8080/reset-password/{token}
```

**Form Fields:**
- New Password
- Confirm Password

**Backend Process:**
1. Find user by reset token
2. If token invalid → Error: "Invalid or expired reset link"
3. Validate password match
4. If passwords don't match → Error: "Passwords do not match"
5. Encrypt new password with BCrypt
6. Update user password
7. Clear reset token (set to null)
8. Save user
9. Redirect to login with success message

**Endpoint:**
```
POST /reset-password
Parameters:
  - token: String
  - newPassword: String
  - confirmPassword: String
```

---

### 5️⃣ LOGOUT FLOW

```
User clicks logout: http://localhost:8080/logout
```

**Backend Process:**
1. Invalidate HTTP session (`session.invalidate()`)
2. Clear all session data
3. Redirect to login page
4. Show message: "You have been logged out successfully"

**Endpoint:**
```
GET /logout
```

---

## 🌐 All Endpoints Reference

### Authentication Endpoints

| Method | Endpoint | Description | Parameters | Response |
|--------|----------|-------------|------------|----------|
| `GET` | `/` | Login page | - | login.html |
| `POST` | `/do-login` | Authenticate user | email, password | JWT token + session |
| `GET` | `/signup` | Signup page | - | signup.html |
| `POST` | `/send-otp` | Register & send OTP | username, email, password, confirmPassword, role | Redirect to OTP page |
| `GET` | `/verify-otp-page` | OTP verification page | - | verify-otp.html |
| `POST` | `/verify-otp` | Verify OTP | email, otp | Success/Error |
| `GET` | `/forgot` | Forgot password page | - | forgot-password.html |
| `POST` | `/forgot-password` | Send reset link | email | Reset link email |
| `GET` | `/reset-password/{token}` | Reset password page | token | reset-password.html |
| `POST` | `/reset-password` | Reset password | token, newPassword, confirmPassword | Success/Error |
| `GET` | `/logout` | Logout user | - | Redirect to login |

### Protected Pages (Require Login)

| Method | Endpoint | Description | Session Required |
|--------|----------|-------------|------------------|
| `GET` | `/dashboard` | Dashboard page | ✅ |
| `GET` | `/products` | Products management | ✅ |
| `GET` | `/suppliers` | Suppliers management | ✅ |
| `GET` | `/transactions` | Transactions page | ✅ |
| `GET` | `/reports` | Reports page | ✅ |

### Session Check Logic
```java
String username = (String) session.getAttribute("username");
if (username == null) {
    return "redirect:/"; // Redirect to login
}
```

---

## 🔒 Security Configuration

### SecurityConfig.java
```java
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Strong password encryption
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable()) // Disabled for REST API
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll() // All requests allowed (custom session check)
            )
            .anonymous(anonymous -> anonymous.principal("anonymousUser"))
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable());

        return http.build();
    }
}
```

**Security Features:**
- ✅ BCrypt password hashing (one-way encryption)
- ✅ JWT token generation and validation
- ✅ Session-based access control
- ✅ CSRF protection (can be enabled)
- ✅ Email verification before account activation

---

## 📧 Email Service

### Configuration (application.properties)
```properties
# Gmail SMTP Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=angothuadhisheshu@gmail.com
spring.mail.password=kxwwbqhexpvvxqil
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

### Email Functions

#### 1. Send OTP Email
```java
public void sendOtp(String email, String otp) {
    SimpleMailMessage msg = new SimpleMailMessage();
    msg.setTo(email);
    msg.setSubject("Inventra - Email Verification OTP");
    msg.setText("Your OTP for email verification is: " + otp);
    mailSender.send(msg);
}
```

#### 2. Send Password Reset Link
```java
public void sendResetLink(String email, String token) {
    String link = "http://localhost:8080/reset-password/" + token;
    SimpleMailMessage msg = new SimpleMailMessage();
    msg.setTo(email);
    msg.setSubject("Inventra - Reset Password");
    msg.setText("Click the link to reset your password: " + link);
    mailSender.send(msg);
}
```

**Note:** Email failures are caught and logged but don't crash the application. OTP is always printed to console for testing.

---

## 🎫 JWT Token Management

### Configuration
```properties
jwt.secret=5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437
jwt.expiration=86400000  # 24 hours in milliseconds
```

### JWTUtility.java

#### Generate Token
```java
public String generateToken(String username) {
    Map<String, Object> claims = new HashMap<>();
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + expiration);

    return Jwts.builder()
        .claims(claims)
        .subject(username)
        .issuedAt(now)
        .expiration(expiryDate)
        .signWith(getSigningKey())
        .compact();
}
```

#### Validate Token
```java
public Boolean validateToken(String token) {
    try {
        Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token);
        return !isTokenExpired(token);
    } catch (Exception e) {
        return false;
    }
}
```

#### Extract Username from Token
```java
public String extractUsername(String token) {
    return extractClaim(token, Claims::getSubject);
}
```

**Token Structure:**
```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huQGdtYWlsLmNvbSIsImlhdCI6MTYxNjIzOTAyMiwiZXhwIjoxNjE2MzI1NDIyfQ.abc123def456
```

---

## 🗂️ Session Management

### Session Attributes
After successful login, the following data is stored in HTTP session:

| Attribute | Type | Description |
|-----------|------|-------------|
| `username` | String | User's username |
| `userId` | Long | User's unique ID |
| `userEmail` | String | User's email |
| `userRole` | String | User's role (ADMIN/MANAGER/STAFF) |

### Access Session Data
```java
// Store in session
session.setAttribute("username", user.getUsername());
session.setAttribute("userId", user.getId());
session.setAttribute("userEmail", user.getEmail());
session.setAttribute("userRole", user.getRole());

// Retrieve from session
String username = (String) session.getAttribute("username");
Long userId = (Long) session.getAttribute("userId");
String email = (String) session.getAttribute("userEmail");
String role = (String) session.getAttribute("userRole");

// Check if logged in
if (username == null) {
    return "redirect:/"; // Not logged in
}

// Logout
session.invalidate(); // Clears all session data
```

---

## ⚠️ Error Handling

### Validation Errors

#### Signup Validation
| Error | Condition | Message |
|-------|-----------|---------|
| Invalid email | Email doesn't end with @gmail.com | "Email must end with @gmail.com" |
| Short password | Password < 8 characters | "Password must be at least 8 characters long" |
| Password mismatch | password ≠ confirmPassword | "Passwords do not match!" |
| Duplicate email (verified) | Email exists & verified | "Email already registered! Please use a different email." |
| Duplicate email (unverified) | Email exists & not verified | "This email is pending verification. Please verify your email first." |

#### Login Validation
| Error | Condition | Message |
|-------|-----------|---------|
| User not found | Email not in database | "Email not registered" |
| Unverified account | verified = false | Redirect to OTP page with new OTP |
| Wrong password | Password doesn't match | "Invalid password" |

#### OTP Validation
| Error | Condition | Action |
|-------|-----------|--------|
| Wrong OTP | OTP doesn't match | Delete user → Redirect to signup |
| User not found | Email not found | "User not found. Please register again." |

#### Password Reset Validation
| Error | Condition | Message |
|-------|-----------|---------|
| Email not found | Email not in database | "Email not found" |
| Invalid token | Token doesn't exist | "Invalid or expired reset link" |
| Password mismatch | newPassword ≠ confirmPassword | "Passwords do not match!" |

---

## 🧪 Testing Guide

### 1. Test Signup Flow

**Step 1: Invalid Email**
```
URL: http://localhost:8080/signup
Data:
  username: testuser
  email: test@yahoo.com  ❌
  password: password123
  confirmPassword: password123
  role: ADMIN

Expected: Error - "Email must end with @gmail.com"
```

**Step 2: Short Password**
```
Data:
  username: testuser
  email: test@gmail.com
  password: 123  ❌
  confirmPassword: 123
  role: ADMIN

Expected: Error - "Password must be at least 8 characters long"
```

**Step 3: Password Mismatch**
```
Data:
  username: testuser
  email: test@gmail.com
  password: password123
  confirmPassword: different123  ❌
  role: ADMIN

Expected: Error - "Passwords do not match!"
```

**Step 4: Successful Registration**
```
Data:
  username: testuser
  email: test@gmail.com
  password: password123
  confirmPassword: password123
  role: ADMIN

Expected: 
  - OTP sent to email
  - OTP printed in console
  - Redirect to /verify-otp-page
```

**Step 5: Wrong OTP**
```
URL: http://localhost:8080/verify-otp-page
Data:
  email: test@gmail.com
  otp: 999999  ❌

Expected: 
  - User deleted from database
  - Error - "Wrong OTP! Please register again."
  - Redirect to /signup
```

**Step 6: Correct OTP**
```
Data:
  email: test@gmail.com
  otp: 123456  ✅ (from console)

Expected:
  - User verified
  - Redirect to login
  - Success - "Email verified successfully! Please login!"
```

### 2. Test Login Flow

**Test 1: Unregistered Email**
```
URL: http://localhost:8080/
Data:
  email: notexist@gmail.com  ❌
  password: password123

Expected: Error - "Email not registered"
```

**Test 2: Unverified Email**
```
Data:
  email: unverified@gmail.com  ⏳
  password: password123

Expected:
  - New OTP generated
  - Email sent
  - Redirect to /verify-otp-page
```

**Test 3: Wrong Password**
```
Data:
  email: test@gmail.com
  password: wrongpass  ❌

Expected: Error - "Invalid password"
```

**Test 4: Successful Login**
```
Data:
  email: test@gmail.com  ✅
  password: password123  ✅

Expected:
  - JWT token generated
  - Session created
  - Redirect to /dashboard
```

### 3. Test Forgot Password

**Test 1: Email Not Found**
```
URL: http://localhost:8080/forgot
Data:
  email: notexist@gmail.com  ❌

Expected: Error - "Email not registered!"
```

**Test 2: Successful Reset Link**
```
Data:
  email: test@gmail.com  ✅

Expected:
  - Reset token generated
  - Email sent with link
  - Success - "Password reset link sent to your email!"
```

### 4. Test Password Reset

**Test 1: Invalid Token**
```
URL: http://localhost:8080/reset-password/invalid-token  ❌

Expected: Error - "Invalid or expired reset link"
```

**Test 2: Password Mismatch**
```
URL: http://localhost:8080/reset-password/{valid-token}
Data:
  token: abc-123-def
  newPassword: newpass123
  confirmPassword: different  ❌

Expected: Error - "Passwords do not match!"
```

**Test 3: Successful Reset**
```
Data:
  token: abc-123-def
  newPassword: newpass123  ✅
  confirmPassword: newpass123  ✅

Expected:
  - Password updated
  - Token cleared
  - Redirect to login
  - Success - "Password reset successfully! Please login."
```

### 5. Test Session & Logout

**Test 1: Access Protected Page (Not Logged In)**
```
URL: http://localhost:8080/dashboard  ❌

Expected: Redirect to http://localhost:8080/ (login page)
```

**Test 2: Access Protected Page (Logged In)**
```
(After successful login)
URL: http://localhost:8080/dashboard  ✅

Expected: Dashboard page loads with user data
```

**Test 3: Logout**
```
URL: http://localhost:8080/logout

Expected:
  - Session invalidated
  - Redirect to login
  - Message - "You have been logged out successfully"
```

**Test 4: Access Protected Page After Logout**
```
URL: http://localhost:8080/dashboard  ❌

Expected: Redirect to login (session invalid)
```

---

## 🔍 Database Queries for Testing

### Check User Status
```sql
SELECT id, username, email, role, verified, otp, reset_token 
FROM users 
WHERE email = 'test@gmail.com';
```

### View All Users
```sql
SELECT id, username, email, role, verified 
FROM users 
ORDER BY id DESC;
```

### Find Unverified Users
```sql
SELECT * FROM users WHERE verified = false;
```

### Find Users with Reset Tokens
```sql
SELECT email, reset_token FROM users WHERE reset_token IS NOT NULL;
```

### Delete Unverified Users (Cleanup)
```sql
DELETE FROM users WHERE verified = false;
```

### Reset Specific User Password (Manual)
```sql
-- Generate BCrypt hash online and update
UPDATE users 
SET password = '$2a$10$...'  -- BCrypt hash
WHERE email = 'test@gmail.com';
```

---

## 📝 Important Notes

### Security Best Practices
1. ✅ Passwords are encrypted using BCrypt (never stored in plain text)
2. ✅ JWT tokens have expiration (24 hours)
3. ✅ Reset tokens are UUIDs (very hard to guess)
4. ✅ OTPs are 6-digit random numbers
5. ✅ Unverified users are deleted on wrong OTP
6. ✅ Email verification prevents fake accounts

### Development Notes
- OTP is printed to console for testing (remove in production)
- Email service failures don't crash the app
- Session timeout can be configured
- JWT secret should be changed in production
- Database password should be secured

### Production Considerations
1. 🔒 Change JWT secret key
2. 🔒 Use environment variables for sensitive data
3. 🔒 Enable CSRF protection
4. 🔒 Add rate limiting for OTP/login attempts
5. 🔒 Implement OTP expiration (currently no time limit)
6. 🔒 Add captcha for signup/login
7. 🔒 Use HTTPS
8. 🔒 Remove console OTP logging

---

## 🚀 Quick Start Commands

### Start Application
```bash
cd d:\inventra-auth\inventra-auth
mvn spring-boot:run
```

### Access Points
- **Application**: http://localhost:8080
- **Login Page**: http://localhost:8080/
- **Signup Page**: http://localhost:8080/signup
- **Dashboard**: http://localhost:8080/dashboard (requires login)

### Database Setup
```sql
CREATE DATABASE inventra;
USE inventra;

-- Tables created automatically by JPA (spring.jpa.hibernate.ddl-auto=update)
```

---

## 📞 Support

For issues or questions:
- Check console logs for detailed error messages
- Verify database connection
- Check email service configuration
- Review session status

---

**END OF DOCUMENTATION**

This comprehensive guide covers every aspect of the authentication system from login to logout, including all flows, validations, error handling, and testing procedures.
