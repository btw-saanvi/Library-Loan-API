Build a Spring Boot library management system with a FIFO waitlist, dynamic daily fines, and borrower limits. The system must handle reservations, notify users when a book becomes available, and lock the book for the notified user.

Task Introduction
Small libraries struggle with fair book distribution when popular titles are always checked out. Borrowers have no way to reserve books, and overdue fines are fixed regardless of the book's value. Your task is to build a backend that automates reservations, maintains a first-in-first-out waitlist, and supports per-book fine rates.

You will implement a Spring Boot REST API with entities for books, loans, and reservations. The system must enforce: maximum 3 active loans per borrower, maximum 3 active reservations, FIFO waitlist order, and automatic notification (logging) when a reserved book becomes available. The book must remain locked for the notified borrower until they borrow it. Dynamic fines (per-book daily rate) are calculated on return.

All detailed requirements, constraints, and technical specifications are described in the attached task document:

Task Document - Library Loan API

PR Requirements
Your repository must be public on GitHub before submission
Open a Pull Request from a feature branch (e.g. feat/library-enhanced) into main
The PR description must include: what you built, which endpoints are working, and any known limitations
All files must be present: Book.java, Loan.java, Reservation.java, repositories, services, controllers, application.properties, README.md, Postman collection
Unit tests must be included (80% or higher coverage on service layer)
README.md must include setup steps (using Maven or IntelliJ), API documentation, and example curl commands
Do not commit any IDE-specific files – ensure .gitignore excludes *.iml, .idea/, target/, etc.