import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LibraryService service = new LibraryService();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Library Management System ---");
            System.out.println("1. List Books");
            System.out.println("2. List Members");
            System.out.println("3. Borrow Book");
            System.out.println("4. Return Book");
            System.out.println("5. View Active Loans");
            System.out.println("6. Exit");
            System.out.print("Choose: ");
            int choice = sc.nextInt();

            try {
                switch (choice) {
                    case 1:
                        List<Book> books = service.listBooks();
                        books.forEach(System.out::println);
                        break;
                    case 2:
                        List<Member> members = service.listMembers();
                        members.forEach(System.out::println);
                        break;
                    case 3:
                        System.out.print("Book ID: ");
                        int bId = sc.nextInt();
                        System.out.print("Member ID: ");
                        int mId = sc.nextInt();
                        System.out.println(service.borrowBook(bId, mId));
                        break;
                    case 4:
                        System.out.print("Loan ID: ");
                        int lId = sc.nextInt();
                        System.out.print("Book ID: ");
                        int bookIdForReturn = sc.nextInt();
                        System.out.println(service.returnBook(lId, bookIdForReturn));
                        break;
                    case 5:
                        List<String> loans = service.listActiveLoans();
                        loans.forEach(System.out::println);
                        break;
                    case 6:
                        System.out.println("Goodbye!");
                        sc.close();
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
