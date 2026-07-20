# Library Management System — Interview Notes

## What it does
A console app to manage a library: add/list books and members, borrow a book
(if a copy is available), return a book, and view who currently has what borrowed.

## How to run it (optional — do this only if you have time/MySQL installed)
1. Install MySQL if you don't have it. Run `schema.sql` in MySQL Workbench or
   the `mysql` CLI to create the database and tables.
2. Update the password in `src/DBConnection.java`.
3. Download the MySQL Connector/J jar, add it to your classpath.
4. Compile: `javac -cp .:mysql-connector-j-8.x.x.jar src/*.java -d out`
5. Run: `java -cp out:mysql-connector-j-8.x.x.jar Main`

**If you don't have time to actually run it tonight, that's okay.** Read the code,
understand the flow below, and be ready to explain it verbally + on a whiteboard.
Interviewers care far more about whether you *understand* your own design than
whether you demo it live.

---

## The HLD (High-Level Design) — draw this if asked

```
[Console UI]  --calls-->  [LibraryService]  --calls-->  [DAO layer]  --queries-->  [MySQL DB]
   (Main.java)             (business rules)          (BookDAO, MemberDAO,          (books, members,
                                                        LoanDAO — raw SQL)           loans tables)
```

**Say it like this:** "It's a simple 3-layer architecture. The console is the
presentation layer — it just takes input and prints output. The service layer
holds the business rules, like 'you can't borrow a book if there are zero
copies left.' The DAO layer is the only place that talks to the database —
it takes SQL in, gives Java objects back out. This separation means if I
swapped the console for a REST API tomorrow, I'd only touch the top layer."

## The tables (draw this as 3 boxes with lines between them)
- **books**: id, title, author, isbn, total_copies, available_copies
- **members**: id, name, email, phone
- **loans**: id, book_id (FK → books), member_id (FK → members), borrow_date, return_date, status

`loans` is the join table connecting books and members — a many-to-many
relationship (one book can be borrowed many times over its life, one member
can borrow many books).

## The join query worth memorizing (in LoanDAO.java)
```sql
SELECT l.id, b.title, m.name, l.borrow_date
FROM loans l
JOIN books b ON l.book_id = b.id
JOIN members m ON l.member_id = m.id
WHERE l.status = 'BORROWED';
```
**Say it like this:** "This answers 'which books are currently checked out,
and by whom?' I'm joining loans to books to get the title, and to members to
get the borrower's name — loans alone only has IDs, not human-readable info."

## A "challenge I faced" story (use this if asked)
"The trickiest part was making sure two people can't borrow the last copy of
a book at the same time — I had to check `available_copies > 0` *before*
creating the loan record, and decrement it right after, inside the service
layer. If I extended this, I'd wrap that check-and-update in a database
transaction so it's atomic instead of two separate steps."

## "What would you improve?" (always have an answer ready)
"I'd add proper transaction handling (COMMIT/ROLLBACK) around the borrow
flow, add a due-date and late-fee feature, and eventually move this from a
console app to a REST API with Spring Boot so it could have a real frontend."

## OOP concepts you used (be ready to point at them)
- **Encapsulation**: private fields in `Book`, `Member`, `Loan` with getters/setters
- **Abstraction**: the service layer doesn't know *how* the DAO talks to MySQL, just that it can
- **Separation of concerns**: DAO / Service / UI layers each have one job

## If they push: "This seems simple — how would you scale it / make it production-ready?"
This is the question that actually separates candidates on a simple project —
not the project itself. Have these ready, said plainly, no need to implement them:

**"Right now it's a console app talking directly to one MySQL instance. To
productionize it, I'd:"**
- Wrap the borrow/return flow in a real DB **transaction**
  (`setAutoCommit(false)`, commit on success, rollback on failure) instead of
  two separate steps — right now there's a small window where a crash between
  the loan-insert and the copy-count-update could leave data inconsistent.
- Add **indexes** on `books.isbn` and `loans.status` since those are the
  columns I'd filter/search on most.
- Move it to a **REST API** (Spring Boot) so a real frontend or mobile app
  could call it, instead of a console UI.
- Add **connection pooling** (HikariCP) instead of opening a new connection
  per query, which doesn't scale past a handful of concurrent users.
- Add **input validation and auth** — right now anyone can call any operation
  on any member's account.
- For high read traffic, I'd **cache** the "list all books" query since book
  inventory changes far less often than it's read.

You don't need to have built any of this. Saying it clearly shows you
understand *why* the simple version is simple — that's the actual signal
they're testing for, not whether the app is impressive.
