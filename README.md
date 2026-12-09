# Monkey Journal 📝

A RESTful Journal Management Application built using **Java, Spring Boot, Spring Security, MongoDB, and JWT Authentication**.

Monkey Journal allows users to register, authenticate, and manage their personal journal entries through secure REST APIs.

## 🚀 Features

- **User Registration:** Register new users with username and password.
- **JWT Authentication:** Authenticate users and generate JWT tokens.
- **Password Encryption:** Secure password storage using BCrypt.
- **Journal Management:** Create, retrieve, update, and delete journal entries.
- **User Management:** Retrieve, update, and delete user accounts.
- **Role-Based Authorization:** Restrict administrative endpoints to users with the ADMIN role.
- **Stateless Security:** Secure API requests using Spring Security and JWT.
- **MongoDB Integration:** Store user information and journal entries in MongoDB.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming Language |
| Spring Boot 4.0.8 | Backend Framework |
| Spring Web MVC | REST API Development |
| Spring Security | Authentication and Authorization |
| JWT (JJWT 0.13.0) | Token-Based Authentication |
| MongoDB | NoSQL Database |
| Spring Data MongoDB | Database Integration |
| Maven | Dependency Management |
| Lombok | Boilerplate Code Reduction |

## 📂 Project Structure

```text
MonkeyJournal/
│
├── src/main/java/com/ApniCompany/MonkeyJournal/
│   │
│   ├── config/
│   │   ├── JwtFilter.java
│   │   └── SecurityConfig.java
│   │
│   ├── controllers/
│   │   ├── AdminController.java
│   │   ├── JournalController.java
│   │   ├── PublicController.java
│   │   └── UserController.java
│   │
│   ├── models/
│   │   ├── JournalEntry.java
│   │   └── User.java
│   │
│   ├── repositories/
│   │   ├── JournalRepository.java
│   │   └── UserRepository.java
│   │
│   ├── services/
│   │   ├── JournalService.java
│   │   ├── JwtService.java
│   │   ├── MyUserDetailsService.java
│   │   └── UserService.java
│   │
│   └── MonkeyJournalApplication.java
│
├── src/main/resources/
│   └── application.properties
│
├── src/test/
├── pom.xml
└── README.md
```

## ⚙️ Getting Started

### Prerequisites

Make sure you have installed:

- Java Development Kit (JDK) 21
- MongoDB or a MongoDB Atlas account
- IntelliJ IDEA (recommended)
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/abhishekrathour2024-cmyk/Monkey-Journal.git
```

### 2. Open the Project

Open the cloned project in IntelliJ IDEA and allow Maven to download the dependencies.

### 3. Configure MongoDB

Configure your MongoDB connection in `src/main/resources/application.properties`.

Example:

```properties
spring.data.mongodb.uri=${MONGODB_URI}
```

Set the `MONGODB_URI` environment variable to your MongoDB connection string.

**Important:** Never commit database credentials or secrets to GitHub.

### 4. Run the Application

Using Maven Wrapper:

**Windows:**
```bash
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

Alternatively, run `MonkeyJournalApplication.java` directly from IntelliJ IDEA.

## 🔐 API Endpoints

### Public Endpoints

These endpoints do not require authentication.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/public/signup` | Register a new user |
| POST | `/public/login` | Authenticate user and generate JWT |

### Journal Endpoints

These endpoints require authentication.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/journal` | Create a journal entry |
| GET | `/journal/id/{id}` | Retrieve a journal entry |
| PUT | `/journal/id/{id}` | Update a journal entry |
| DELETE | `/journal/id/{id}` | Delete a journal entry |

### User Endpoints

These endpoints require authentication.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/user` | Get authenticated user's details |
| GET | `/user/id/{id}` | Get user by ID (own account only) |
| PUT | `/user` | Update authenticated user's details |
| DELETE | `/user` | Delete authenticated user's account |

### Admin Endpoints

These endpoints require the ADMIN role.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/admin/{username}` | Retrieve journal entries through the admin endpoint |

## 🔑 Authentication Workflow

1. Register a new account using `/public/signup`.
2. Log in using `/public/login`.
3. Receive a JWT token after successful authentication.
4. Include the token in the Authorization header for protected requests.

Example:

```http
Authorization: Bearer <your-jwt-token>
```

Spring Security validates the token through a custom JWT filter before granting access to protected endpoints.

## 🛡️ Security Implementation

- BCrypt password hashing.
- JWT-based authentication.
- Custom JWT request filter.
- Spring Security filter chain configuration.
- Role-based authorization.
- Stateless session management.
- Protected user-specific journal operations.

## 📌 Future Improvements

- Add comprehensive unit and integration tests.
- Implement request validation and global exception handling.
- Externalize JWT signing keys and persist them securely across application restarts.
- Add pagination and sorting for journal entries.
- Add Docker support.
- Deploy the application to a cloud platform.

## 👨‍💻 Author

**Abhishek Rathour**

GitHub: [abhishekrathour2024-cmyk](https://github.com/abhishekrathour2024-cmyk)

---

⭐ If you find this project useful, consider giving it a star!
