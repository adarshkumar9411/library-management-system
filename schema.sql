CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

CREATE TABLE books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(20),
    total_copies INT NOT NULL,
    available_copies INT NOT NULL
);

CREATE TABLE members (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20)
);

CREATE TABLE loans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    borrow_date DATE,
    return_date DATE,
    status VARCHAR(20),
    FOREIGN KEY (book_id) REFERENCES books(id),
    FOREIGN KEY (member_id) REFERENCES members(id)
);

-- Sample data so the app has something to show immediately
INSERT INTO books (title, author, isbn, total_copies, available_copies) VALUES
('Clean Code', 'Robert Martin', '9780132350884', 3, 3),
('Effective Java', 'Joshua Bloch', '9780134685991', 2, 2),
('Design Patterns', 'Gang of Four', '9780201633610', 1, 1);

INSERT INTO members (name, email, phone) VALUES
('Aarav Sharma', 'aarav@example.com', '9876543210'),
('Priya Singh', 'priya@example.com', '9123456780');
