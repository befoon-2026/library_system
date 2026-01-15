# LIBRARY MANAGEMENT SYSTEM
## PROJECT REPORT

**Project Title:** Library Management System  
**Course Code:** Advanced Application Development

**Group Members:**
1. Beram P Foon - Mat Number: 21836011
2. Abdoulie Jallow - Mat Number: 222211050

---

## 1. INTRODUCTION

The Library Management System is a comprehensive web-based application designed to streamline library operations including book management, member registration, and borrowing/returning processes. The system is built using Spring Boot framework with PostgreSQL database, implementing RESTful API architecture and JWT-based authentication for secure access control.

The primary objectives of this system are:
- To provide an efficient platform for managing library resources
- To automate book borrowing and returning processes
- To maintain accurate records of library members and librarians
- To implement role-based access control for different user types
- To ensure data integrity and security through proper authentication mechanisms

---

## 2. SYSTEM FEATURES & REQUIREMENTS

### 2.1 Functional Requirements

**User Authentication & Authorization**
- JWT-based authentication system
- Role-based access control (Admin, Librarian, Member)
- Secure password encryption using BCrypt

**Book Management**
- Create, Read, Update, Delete (CRUD) operations for books
- Search functionality by title and author
- ISBN uniqueness validation
- Quantity tracking for book availability

**Member Management (Admin Only)**
- CRUD operations for student members
- Auto-generation of student IDs (format: stu101, stu102, etc.)
- Unique username and email validation

**Librarian Management (Admin Only)**
- CRUD operations for librarian accounts
- Full name and contact information management

**Borrowing & Returning**
- Book borrowing with automatic quantity deduction
- Book returning with quantity restoration
- Due date tracking (default 14 days)
- Prevention of duplicate borrowings
- Status tracking (BORROWED, RETURNED, OVERDUE)

### 2.2 Non-Functional Requirements

- **Security:** JWT token-based authentication with role-based authorization
- **Data Validation:** Input validation using Jakarta Bean Validation
- **Error Handling:** Custom exceptions with global exception handler
- **Database:** PostgreSQL with JPA/Hibernate ORM
- **API Design:** RESTful architecture with consistent response formats

---

## 3. ERD / DATABASE SCHEMA

The database consists of five main entities:

### 3.1 Admin Entity
- id (Primary Key)
- username (Unique)
- email (Unique)
- password (Encrypted)
- createdAt, updatedAt (Timestamps)

### 3.2 Librarian Entity
- id (Primary Key)
- username (Unique)
- email (Unique)
- password (Encrypted)
- fullName
- phone
- createdAt, updatedAt (Timestamps)

### 3.3 Member Entity
- id (Primary Key)
- username (Unique)
- email (Unique)
- password (Encrypted)
- fullName
- studentId (Unique, Auto-generated)
- phone
- address
- createdAt, updatedAt (Timestamps)

### 3.4 Book Entity
- id (Primary Key)
- title
- author
- isbn (Unique)
- publicationDate
- genre
- description
- quantity
- createdAt, updatedAt (Timestamps)

### 3.5 Borrowing Entity
- id (Primary Key)
- book_id (Foreign Key → Book)
- member_id (Foreign Key → Member)
- borrowDate
- dueDate
- returnDate
- status (Enum: BORROWED, RETURNED, OVERDUE)
- createdAt, updatedAt (Timestamps)

**Relationships:**
- Borrowing has Many-to-One relationship with Book
- Borrowing has Many-to-One relationship with Member
- One Book can have multiple Borrowing records
- One Member can have multiple Borrowing records

---

## 4. API ENDPOINTS TABLE

### 4.1 Authentication Endpoints

| Method | URL                    | Description                          | Access      |
|--------|------------------------|--------------------------------------|-------------|
| POST   | /api/auth/login       | User login and JWT token generation  | Public      |

### 4.2 Book Management Endpoints

| Method | URL                | Description                          | Access      |
|--------|--------------------|--------------------------------------|-------------|
| POST   | /api/books         | Create a new book                    | Authenticated|
| GET    | /api/books         | Get all books (with optional search) | Authenticated|
| GET    | /api/books/{id}    | Get book by ID                       | Authenticated|
| PUT    | /api/books/{id}    | Update book information              | Authenticated|
| DELETE | /api/books/{id}    | Delete a book                        | Authenticated|

### 4.3 Member Management Endpoints (Admin Only)

| Method | URL                 | Description                          | Access      |
|--------|---------------------|--------------------------------------|-------------|
| POST   | /api/members        | Create a new member                  | Admin       |
| GET    | /api/members        | Get all members                      | Admin       |
| GET    | /api/members/{id}   | Get member by ID                     | Admin       |
| PUT    | /api/members/{id}   | Update member information            | Admin       |
| DELETE | /api/members/{id}   | Delete a member                      | Admin       |

### 4.4 Librarian Management Endpoints (Admin Only)

| Method | URL                    | Description                          | Access      |
|--------|------------------------|--------------------------------------|-------------|
| POST   | /api/librarians       | Create a new librarian               | Admin       |
| GET    | /api/librarians       | Get all librarians                   | Admin       |
| GET    | /api/librarians/{id}  | Get librarian by ID                   | Admin       |
| PUT    | /api/librarians/{id}  | Update librarian information         | Admin       |
| DELETE | /api/librarians/{id}  | Delete a librarian                   | Admin       |

### 4.5 Borrowing Management Endpoints

| Method | URL                      | Description                          | Access      |
|--------|--------------------------|--------------------------------------|-------------|
| POST   | /api/borrowings/borrow   | Borrow a book                        | Authenticated|
| POST   | /api/borrowings/return   | Return a borrowed book               | Authenticated|
| GET    | /api/borrowings          | Get all borrowings (with filters)    | Authenticated|
| GET    | /api/borrowings/{id}     | Get borrowing by ID                  | Authenticated|

---

## 5. AUTHENTICATION EXPLANATION

The system implements JWT (JSON Web Token) based authentication for secure access control. The authentication process works as follows:

### 5.1 Login Process
1. User sends login request with username and password to /api/auth/login
2. AuthService validates credentials by checking Admin, Librarian, and Member repositories
3. Password is verified using BCrypt password encoder
4. Upon successful authentication, JwtTokenProvider generates a JWT token containing:
   - Username (subject)
   - User type (ADMIN, LIBRARIAN, or MEMBER)
   - User ID
   - Expiration time (configured in application.yaml)

### 5.2 Token Usage
1. Client receives JWT token in the response
2. For subsequent requests, client includes token in Authorization header:
   ```
   Authorization: Bearer <token>
   ```
3. JwtAuthenticationFilter intercepts each request:
   - Extracts token from Authorization header
   - Validates token signature and expiration
   - Extracts user information and sets authentication in SecurityContext

### 5.3 Authorization
- SecurityConfig defines role-based access control:
  * Public endpoints: /api/auth/**
  * Admin-only endpoints: /api/librarians/**, /api/members/**
  * Authenticated endpoints: All other API endpoints
- Spring Security checks user roles from JWT token claims
- Access is granted or denied based on role requirements

---

## 6. BUSINESS LOGIC IMPLEMENTATION

### 6.1 Book Management Logic
- **ISBN Uniqueness:** System validates that each book has a unique ISBN before creation or update
- **Quantity Management:** Book quantity is automatically updated when books are borrowed or returned
- **Search Functionality:** Supports searching by title and/or author with case-insensitive matching

### 6.2 Member Management Logic
- **Student ID Auto-generation:** When creating a member without providing student ID, system automatically generates next available ID (e.g., stu101, stu102, etc.)
- **Uniqueness Validation:** Ensures username, email, and student ID are unique
- **Password Encryption:** All passwords are encrypted using BCrypt before storage

### 6.3 Borrowing Logic
- **Availability Check:** Before borrowing, system verifies book quantity > 0
- **Duplicate Prevention:** Prevents member from borrowing same book if they already have an active (not returned) borrowing record
- **Quantity Update:** Automatically decreases book quantity by 1 when borrowed, increases by 1 when returned
- **Due Date Calculation:** Sets due date as borrow date + specified days (default 14)
- **Status Management:** Tracks borrowing status (BORROWED, RETURNED, OVERDUE)

### 6.4 Exception Handling
- **Custom Exceptions:** System uses specific exceptions for different error scenarios:
  * DuplicateResourceException (409): For duplicate resources
  * ResourceNotFoundException (404): For missing resources
  * BookNotAvailableException (400): When book is out of stock
  * BookAlreadyBorrowedException (400): For duplicate borrowing attempts
  * BookAlreadyReturnedException (400): When trying to return already returned book
  * InvalidCredentialsException (401): For authentication failures
- **Global Exception Handler:** Provides consistent error response format across all endpoints with appropriate HTTP status codes

---

## 7. SCREENSHOTS

### 7.1 API Testing Screenshots
- Login endpoint testing
- 
- Book CRUD operations
- Member management
- Borrowing/returning operations

### 7.2 Database Tables Screenshots
- Admin table
- Librarian table
- Member table
- Book table
- Borrowing table

---

## 8. TEAM ROLES & CONTRIBUTIONS

**Beram P Foon:**
- Designed and implemented the database schema and entity relationships
- Developed the Book management module (CRUD operations and search functionality)
- Implemented the borrowing and returning business logic
- Created API documentation and endpoint specifications
- Set up project structure and Spring Boot configuration
- Implemented repository layer and database connectivity
- Performed system testing and bug fixes

**Abdoulie Jallow:**
- Implemented JWT authentication and authorization system
- Developed security configuration and role-based access control
- Created Admin and Librarian management modules
- Implemented password encryption and security best practices
- Developed Member management module with auto-generated student IDs
- Implemented custom exception handling and global exception handler
- Created AdminSeeder for initial admin user setup

---

**END OF REPORT**
