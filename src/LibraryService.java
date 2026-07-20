import java.sql.SQLException;
import java.util.List;

// Service layer = business rules live here. DAOs don't know about business rules,
// they just do raw CRUD. This separation is exactly what "layered architecture" means.
public class LibraryService {
    private BookDAO bookDAO = new BookDAO();
    private MemberDAO memberDAO = new MemberDAO();
    private LoanDAO loanDAO = new LoanDAO();

    // Core business rule: you can only borrow a book if a copy is actually available.
    public String borrowBook(int bookId, int memberId) throws SQLException {
        Book book = bookDAO.getBookById(bookId);
        if (book == null) return "Book not found.";
        if (book.getAvailableCopies() <= 0) return "No copies available right now.";

        loanDAO.createLoan(bookId, memberId);
        bookDAO.updateAvailableCopies(bookId, -1);
        return "Book borrowed successfully.";
    }

    public String returnBook(int loanId, int bookId) throws SQLException {
        loanDAO.returnLoan(loanId);
        bookDAO.updateAvailableCopies(bookId, 1);
        return "Book returned successfully.";
    }

    public List<Book> listBooks() throws SQLException {
        return bookDAO.getAllBooks();
    }

    public List<Member> listMembers() throws SQLException {
        return memberDAO.getAllMembers();
    }

    public List<String> listActiveLoans() throws SQLException {
        return loanDAO.getActiveLoansWithDetails();
    }
}
