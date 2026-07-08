# Library Loan API

A Spring Boot REST API for managing library books, loans, and reservations, featuring dynamic fines and a waitlist queue.

## Features
- Manage books (add, list, update fine rates)
- Borrow and return books with automated fine calculations based on the book's specific daily rate
- Waitlist system: Automatically convert reservations to active loans or add to a FIFO queue
- Borrower limits (max 3 loans, max 3 reservations)
- In-memory H2 Database for easy setup and testing

## Setup & Run

1. Clone the repository.
2. Ensure you have Java 17 and Maven installed.
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```
4. Access the API at `http://localhost:8080/api/`
5. Access the H2 console at `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:librarydb`
   - Username: `sa`
   - Password: `password`

## API Endpoints

### Books
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/books` | Add a new book. Request body: `{ "title": "...", "author": "...", "isbn": "...", "dailyFineRate": 10 }` |
| GET | `/api/books` | List all books. Use `?available=true` to filter. |
| PUT | `/api/books/{id}/fine` | Update daily fine rate. Request body: `{ "dailyFineRate": 15 }` |

### Loans
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/loans` | Borrow a book. Request body: `{ "bookId": 1, "borrowerName": "John" }` |
| PUT | `/api/loans/{id}/return` | Return a book and calculate the fine. |
| GET | `/api/loans?borrower={name}` | List all loans for a borrower. |
| GET | `/api/loans/overdue` | List all overdue loans. |

### Reservations
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/reservations` | Reserve a book. Request body: `{ "bookId": 1, "borrowerName": "Jane" }` |
| GET | `/api/books/{id}/reservations` | List reservations for a book. |
| DELETE | `/api/reservations/{id}` | Cancel a reservation. |
| POST | `/api/reservations/{id}/borrow` | Convert a NOTIFIED reservation into a loan. |

## Postman Collection
A Postman collection is included in the repository: `Library-Loan-API.postman_collection.json`. Import it into Postman to test all endpoints.