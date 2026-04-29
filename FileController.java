# ZeroVault

ZeroVault is a secure encrypted cloud storage and notes application built as a college-level Java PBL project. It focuses on user authentication, AES-GCM file encryption, protected keyword search, and a clean Spring Boot REST API.

## Features

- User registration and login
- BCrypt password hashing with automatic salting
- JWT-based authentication
- AES-GCM encrypted file upload and download
- PBKDF2-based file key derivation
- Random salt and IV for every uploaded file
- File delete functionality
- Encryption-safe keyword search
- Stop-word removal and basic search ranking
- MySQL database integration
- Lightweight HTML, CSS, and JavaScript dashboard

## Tech Stack

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- MySQL
- HTML, CSS, JavaScript
- BCrypt
- JWT using HMAC-SHA256
- AES-GCM
- PBKDF2WithHmacSHA256

## Architecture

ZeroVault uses a simple layered architecture.

```text
Controller layer  -> Handles REST API requests
Service layer     -> Contains business logic
Repository layer  -> Talks to MySQL using JPA
Security layer    -> Handles JWT authentication
Encryption layer  -> Handles AES-GCM encryption and decryption
Frontend          -> Simple dashboard using HTML/CSS/JS
```

## Project Structure

```text
src/main/java/com/zerovault
├── controller
├── dto
├── model
├── repository
├── security
└── service
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and receive JWT |
| POST | `/api/files/upload` | Upload and encrypt file |
| GET | `/api/files` | List uploaded files |
| GET | `/api/files/download/{fileId}` | Download and decrypt file |
| DELETE | `/api/files/{fileId}` | Delete file |
| GET | `/api/search?query=notes` | Search files |

## Database Tables

The SQL version is available in `database/schema.sql`. The application can also create the tables automatically because `spring.jpa.hibernate.ddl-auto=update` is enabled.

### users

Stores account information. Passwords are stored with BCrypt, not as plain text.

### files

Stores file metadata, salt, IV, and the encrypted file storage name.

### keyword_index

Stores protected keyword hashes for search. Plain keywords are not stored.

## Security Design

Passwords are protected using BCrypt. BCrypt automatically creates a salt for every password, so two users with the same password will still have different password hashes.

Files are encrypted using AES-GCM. Each file gets:

- One random salt
- One random IV
- One derived encryption key

The encryption key is derived using PBKDF2 from a server-side master secret and the user id. The actual encrypted file is stored on disk, while only metadata, salt, and IV are stored in MySQL.

Search is done by extracting keywords, removing common stop words, hashing the keywords with HMAC-SHA256, and storing only the protected hash.

## How to Run Quickly

This project runs without MySQL by default using an embedded H2 database.

```bash
mvn spring-boot:run
```

Open:

```text
http://localhost:8080
```

## How to Run With MySQL

1. Create a MySQL database:

```sql
CREATE DATABASE zerovault;
```

2. Update `src/main/resources/application-mysql.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
zerovault.jwt-secret=use-a-long-random-secret
zerovault.search-secret=use-a-different-random-secret
zerovault.encryption-master-secret=use-another-long-random-secret
```

3. Run the project with the MySQL profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

4. Open the app:

```text
http://localhost:8080
```

## Screenshots To Add

- Login page
- Register page
- Dashboard
- File upload success
- File list
- Search results
- MySQL tables
- Postman API testing

## Viva Explanation

ZeroVault is a privacy-focused storage application. The user logs in using BCrypt-secured credentials. When a file is uploaded, the backend encrypts it using AES-GCM before storing it. Every file gets a unique salt and IV. For search, the system does not store plain keywords. It stores protected keyword hashes and ranks search results using keyword frequency.

Important viva points:

- Passwords are never stored directly.
- BCrypt is better than SHA-256 for passwords because it is salted and intentionally slow.
- AES-GCM provides both encryption and integrity checking.
- PBKDF2 is used to derive strong encryption keys.
- JWT allows stateless authentication for REST APIs.
- Search is privacy-friendly because keywords are hashed before storage.

## Future Scope

- Folder support
- Notes editor with encryption
- File sharing between users
- Password reset using email
- Two-factor authentication
- Audit logs
- Cloud storage integration
- Stronger zero-knowledge mode where keys are derived only from the user's password
