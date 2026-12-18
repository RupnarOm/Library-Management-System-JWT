# 📚 Library Management System with JWT Authentication

A RESTful Library Management System developed using Spring Boot, Spring Security, JWT Authentication and MySQL.

The application allows administrators to manage books and members to borrow and return books using secure REST APIs.

## 🚀 Features

- User Registration and Login
- JWT Authentication
- Role-Based Authorization
- BCrypt Password Hashing
- Book CRUD Operations
- Book Borrowing and Returning
- Duplicate Email Prevention
- Duplicate Borrowing Prevention
- Automatic Available Copies Management
- Input Validation
- Global Exception Handling

## 🛠️ Technologies Used

| Technology | Purpose |
|------------|---------|
| Java | Programming Language |
| Spring Boot | Backend Framework |
| Spring Security | Authentication and Authorization |
| JWT | Token-Based Authentication |
| Spring Data JPA | Database Operations |
| Hibernate | Object Relational Mapping |
| MySQL | Database |
| Maven | Dependency Management |
| Lombok | Boilerplate Code Reduction |
| Postman | API Testing |

## 👥 User Roles

### ADMIN

- Add new books
- View all books
- Update book details
- Delete eligible books
- Return borrowed books on behalf of members

### MEMBER

- Register and Login
- View available books
- Borrow books
- Return own borrowed books

## 📂 Project Structure

```text
src/main/java/com/example/library
│
├── controller
│   ├── AuthController.java
│   ├── BookController.java
│   └── BorrowingController.java
│
├── dto
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   └── BookRequest.java
│
├── entity
│   ├── User.java
│   ├── Book.java
│   ├── Borrowing.java
│   └── Role.java
│
├── repository
│   ├── UserRepository.java
│   ├── BookRepository.java
│   └── BorrowingRepository.java
│
├── service
│   ├── AuthService.java
│   └── BorrowingService.java
│
├── security
│   ├── SecurityConfig.java
│   └── JwtService.java
│
├── exception
│   └── GlobalExceptionHandler.java
│
└── LibraryApplication.java
```

## 🗄️ Database Configuration

Create a database using MySQL Workbench.

```sql
CREATE DATABASE library_db;
USE library_db;
```

Configure application.properties.

```properties
spring.application.name=library

spring.datasource.url=jdbc:mysql://localhost:3306/library_db
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8080
```

### Database Tables

- users
- books
- borrowings

Hibernate automatically creates the required tables.

## 🔐 Authentication APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | /api/auth/register | Register User | Public |
| POST | /api/auth/login | Login User | Public |

## 📖 Book Management APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | /api/books | Add Book | ADMIN |
| GET | /api/books | Get All Books | Authenticated |
| GET | /api/books/{id} | Get Book By ID | Authenticated |
| PUT | /api/books/{id} | Update Book | ADMIN |
| DELETE | /api/books/{id} | Delete Book | ADMIN |

## 📚 Borrowing APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | /api/borrowings/{bookId} | Borrow Book | MEMBER |
| PATCH | /api/borrowings/{id}/return | Return Book | Owner / ADMIN |

## 📝 Sample API Requests

### 1. Register User

POST /api/auth/register

```json
{
    "fullName": "Omkar Mane",
    "email": "omkar@example.com",
    "password": "Example@123"
}
```

### 2. Login User

POST /api/auth/login

```json
{
    "email": "omkar@example.com",
    "password": "Example@123"
}
```

### Sample Login Response

```json
{
    "accessToken": "YOUR_JWT_TOKEN",
    "tokenType": "Bearer",
    "expiresIn": 3600
}
```

### 3. Add Book

POST /api/books

```json
{
    "title": "Java Programming",
    "author": "Herbert Schildt",
    "totalCopies": 10
}
```

### Sample Response

```json
{
    "id": 1,
    "title": "Java Programming",
    "author": "Herbert Schildt",
    "totalCopies": 10,
    "availableCopies": 10
}
```

### 4. Borrow Book

POST /api/borrowings/1

```json
{
    "message": "Book borrowed successfully",
    "borrowingId": 1,
    "bookId": 1
}
```

### 5. Return Book

PATCH /api/borrowings/1/return

Use the borrowing ID received while borrowing the book.

## 🛡️ Security Features

- JWT-based authentication
- BCrypt password hashing
- Stateless session management
- Role-based API access
- Token expiration of 1 hour
- Password hash excluded from API responses
- Unauthorized access prevention

The current development configuration generates a new JWT
signing key whenever the application restarts. Users must
log in again after a restart.

## ✅ Validation Rules

- Full name is mandatory.
- Email must be valid and unique.
- Password must contain at least 8 characters.
- Password must contain an uppercase letter.
- Password must contain a lowercase letter.
- Password must contain a digit and a special character.
- Book title and author are mandatory.
- Total copies must be greater than zero.
- Members cannot borrow unavailable books.
- Duplicate active borrowing is restricted.
- Returned books cannot be returned again.

## 📊 HTTP Status Codes

| Status Code | Description |
|-------------|-------------|
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 500 | Internal Server Error |

## ⚙️ How to Run the Project

1. Clone or download the repository.
2. Open the project in VS Code or IntelliJ IDEA.
3. Install the JDK version specified in pom.xml.
4. Create the MySQL database.
5. Configure database credentials.
6. Set the DB_PASSWORD environment variable.
7. Run the Spring Boot application.

```bash
mvn spring-boot:run
```

### Base URL

```text
http://localhost:8080
```

## 👤 Creating an Admin Account

New users are registered with the MEMBER role by default.

For local testing, register an account and execute the
following query in MySQL Workbench.

```sql
UPDATE users
SET role = 'ADMIN'
WHERE email = 'omkar@example.com';
```

Login again to generate a new ADMIN token.

## 🧪 API Testing

Use Postman to test the REST APIs.

1. Register a user.
2. Login with valid credentials.
3. Copy the generated access token.
4. Open the Authorization tab.
5. Select Bearer Token.
6. Paste the access token.
7. Send requests according to the assigned role.

## 🔮 Future Enhancements

- Book Search and Filtering
- Fine Calculation System
- Book Return Due Dates
- Email Notifications
- Admin Dashboard
- Refresh Token Support
- Frontend Integration
- Swagger API Documentation

## 👨‍💻 Author

**Omkar Mane**

GitHub: [RupnarOm](https://github.com/RupnarOm)

---

Developed using Java, Spring Boot, Spring Security and MySQL.
