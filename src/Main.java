import gui.LoginGui;
import gui.DashboardGui;
import gui.BooksGui;
import gui.BorrowGui;

public class Main {

    public static void main(String[] args) {

        // 1. Login Page (The Start)
          new LoginGui().setVisible(true);

        // 2. Dashboard Page - for design purposes
        // new DashboardGui("Designer").setVisible(true);

        // 3. Books Page - for design purposes
        // new BooksGui("Designer").setVisible(true);

        // 4. Borrow Page - for design purposes
        // new BorrowGui("Designer").setVisible(true);
    }
}
