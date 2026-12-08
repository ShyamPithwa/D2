/*javac -cp ".;..\lib\*" *.java
java -cp ".;..\lib\*" BankApp */

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class BankApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AccountDAO accountDAO = new AccountDAO();
        TransactionDAO txnDAO = new TransactionDAO();

        while (true) {
            System.out.println("\n=========================================");
            System.out.println("     Bank Account Management System      ");
            System.out.println("=========================================");
            System.out.println("1. Create New Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Fund Transfer");
            System.out.println("5. View Account Details");
            System.out.println("6. View All Accounts");
            System.out.println("7. Mini Statement");
            System.out.println("8. Batch Create Accounts");
            System.out.println("9. Update Balance via ResultSet (Bonus)");
            System.out.println("10. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 1 and 10.");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        System.out.print("Account Holder Name: ");
                        String name = sc.nextLine().trim();
                        System.out.print("Email: ");
                        String email = sc.nextLine().trim();
                        System.out.print("Initial Deposit Amount: ");
                        BigDecimal initBalance = new BigDecimal(sc.nextLine().trim());
                        if (initBalance.compareTo(BigDecimal.ZERO) < 0) {
                            throw new IllegalArgumentException("Initial balance cannot be negative.");
                        }
                        System.out.print("Account Type (Savings/Current): ");
                        String type = sc.nextLine().trim();

                        Account newAcc = new Account(name, email, initBalance, type, Date.valueOf(LocalDate.now()));
                        accountDAO.createAccount(newAcc);
                        break;

                    case 2:
                        System.out.print("Enter Account ID: ");
                        int depId = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Enter Deposit Amount: ");
                        BigDecimal depAmt = new BigDecimal(sc.nextLine().trim());
                        accountDAO.deposit(depId, depAmt);
                        break;

                    case 3:
                        System.out.print("Enter Account ID: ");
                        int withId = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Enter Withdrawal Amount: ");
                        BigDecimal withAmt = new BigDecimal(sc.nextLine().trim());
                        accountDAO.withdraw(withId, withAmt);
                        break;

                    case 4:
                        System.out.print("Enter Sender Account ID: ");
                        int fromId = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Enter Receiver Account ID: ");
                        int toId = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Enter Transfer Amount: ");
                        BigDecimal transAmt = new BigDecimal(sc.nextLine().trim());
                        accountDAO.transferFunds(fromId, toId, transAmt);
                        break;

                    case 5:
                        System.out.print("Enter Account ID: ");
                        int viewId = Integer.parseInt(sc.nextLine().trim());
                        accountDAO.viewAccountDetails(viewId);
                        break;

                    case 6:
                        accountDAO.viewAllAccounts();
                        break;

                    case 7:
                        System.out.print("Enter Account ID: ");
                        int stmtId = Integer.parseInt(sc.nextLine().trim());
                        txnDAO.printMiniStatement(stmtId);
                        break;

                    case 8:
                        System.out.print("How many accounts do you want to create in batch? ");
                        int count = Integer.parseInt(sc.nextLine().trim());
                        List<Account> batchList = new ArrayList<>();
                        for (int i = 1; i <= count; i++) {
                            System.out.println("\n--- Account " + i + " ---");
                            System.out.print("Holder Name: ");
                            String bName = sc.nextLine().trim();
                            System.out.print("Email: ");
                            String bEmail = sc.nextLine().trim();
                            System.out.print("Initial Balance: ");
                            BigDecimal bBal = new BigDecimal(sc.nextLine().trim());
                            if (bBal.compareTo(BigDecimal.ZERO) < 0) {
                                throw new IllegalArgumentException("Initial balance cannot be negative.");
                            }
                            System.out.print("Account Type (Savings/Current): ");
                            String bType = sc.nextLine().trim();
                            batchList.add(new Account(bName, bEmail, bBal, bType, Date.valueOf(LocalDate.now())));
                        }
                        accountDAO.batchCreateAccounts(batchList);
                        break;

                    case 9:
                        System.out.print("Enter Account ID: ");
                        int updId = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Enter New Balance: ");
                        BigDecimal newBal = new BigDecimal(sc.nextLine().trim());
                        accountDAO.updateBalanceViaResultSet(updId, newBal);
                        break;

                    case 10:
                        System.out.println("Exiting Bank Account Management System. Goodbye!");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice. Please select 1-10.");
                }
            } catch (SQLException e) {
                System.out.println("\n[Database Error]");
                System.out.println("Error Code : " + e.getErrorCode());
                System.out.println("SQL State  : " + e.getSQLState());
                System.out.println("Message    : " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\n[Error] " + e.getMessage());
            }
        }
    }
}