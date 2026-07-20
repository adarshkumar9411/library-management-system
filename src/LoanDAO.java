import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {

    public void createLoan(int bookId, int memberId) throws SQLException {
        String sql = "INSERT INTO loans (book_id, member_id, borrow_date, status) VALUES (?, ?, CURDATE(), 'BORROWED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.setInt(2, memberId);
            ps.executeUpdate();
        }
    }

    public void returnLoan(int loanId) throws SQLException {
        String sql = "UPDATE loans SET return_date = CURDATE(), status = 'RETURNED' WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            ps.executeUpdate();
        }
    }

    // THIS is the query to know cold before your interview -- it's a 3-table JOIN
    // that answers a real business question: "which books are currently out, and to whom?"
    public List<String> getActiveLoansWithDetails() throws SQLException {
        List<String> results = new ArrayList<>();
        String sql = "SELECT l.id, b.title, m.name, l.borrow_date " +
                     "FROM loans l " +
                     "JOIN books b ON l.book_id = b.id " +
                     "JOIN members m ON l.member_id = m.id " +
                     "WHERE l.status = 'BORROWED'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                results.add("Loan#" + rs.getInt("id") + " | Book: " + rs.getString("title") +
                        " | Borrower: " + rs.getString("name") + " | Since: " + rs.getDate("borrow_date"));
            }
        }
        return results;
    }
}
