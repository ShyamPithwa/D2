import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.List;

public class AccountDAO {
    private final TransactionDAO txnDAO = new TransactionDAO();

    // 1. Create New Account
    public void createAccount(Account acc) throws SQLException {
        String sql = "INSERT INTO accounts (account_holder, email, balance, account_type, created_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, acc.getAccountHolder());
            pstmt.setString(2, acc.getEmail());
            pstmt.setBigDecimal(3, acc.getBalance());
            pstmt.setString(4, acc.getAccountType());
            pstmt.setDate(5, acc.getCreatedDate());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        int newId = keys.getInt(1);
                        System.out.println("Account created successfully! Account ID: " + newId);
                        if (acc.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                            txnDAO.logTransaction(conn, newId, "CREDIT", acc.getBalance(), "Initial Deposit");
                        }
                    }
                }
            }
        }
    }

    // 2. Deposit Money (with Transaction)
    public void deposit(int accountId, BigDecimal amount) throws Exception {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }

        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setBigDecimal(1, amount);
                pstmt.setInt(2, accountId);

                int rows = pstmt.executeUpdate();
                if (rows == 0) {
                    throw new Exception("Account ID " + accountId + " not found.");
                }

                txnDAO.logTransaction(conn, accountId, "CREDIT", amount, "Cash Deposit");
                conn.commit();
                System.out.println("Deposited " + amount + " into Account ID " + accountId);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // 3. Withdraw Money (with Balance Check & Transaction)
    public void withdraw(int accountId, BigDecimal amount) throws Exception {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal currentBalance = getBalanceInternal(conn, accountId);
                if (currentBalance.compareTo(amount) < 0) {
                    throw new Exception("Insufficient balance! Available: " + currentBalance);
                }

                String sql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setBigDecimal(1, amount);
                    pstmt.setInt(2, accountId);
                    pstmt.executeUpdate();
                }

                txnDAO.logTransaction(conn, accountId, "DEBIT", amount, "Cash Withdrawal");
                conn.commit();
                System.out.println("Withdrew " + amount + " from Account ID " + accountId);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // 4. Fund Transfer (Atomic Transaction + Savepoint)
    public void transferFunds(int fromId, int toId, BigDecimal amount) throws Exception {
        if (fromId == toId) {
            throw new IllegalArgumentException("Source and destination accounts cannot be the same.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            Savepoint afterDebit = null;
            try {
                // Verify sender balance
                BigDecimal senderBalance = getBalanceInternal(conn, fromId);
                if (senderBalance.compareTo(amount) < 0) {
                    throw new Exception("Insufficient balance in Account " + fromId + ". Available: " + senderBalance);
                }

                // Debit sender
                try (PreparedStatement debitStmt = conn.prepareStatement(
                        "UPDATE accounts SET balance = balance - ? WHERE account_id = ?")) {
                    debitStmt.setBigDecimal(1, amount);
                    debitStmt.setInt(2, fromId);
                    debitStmt.executeUpdate();
                }
                txnDAO.logTransaction(conn, fromId, "DEBIT", amount, "Transfer to Account " + toId);

                afterDebit = conn.setSavepoint("AfterDebit");

                // Credit receiver
                try (PreparedStatement creditStmt = conn.prepareStatement(
                        "UPDATE accounts SET balance = balance + ? WHERE account_id = ?")) {
                    creditStmt.setBigDecimal(1, amount);
                    creditStmt.setInt(2, toId);
                    int rows = creditStmt.executeUpdate();
                    if (rows == 0) {
                        throw new Exception("Destination Account ID " + toId + " does not exist.");
                    }
                }
                txnDAO.logTransaction(conn, toId, "CREDIT", amount, "Transfer from Account " + fromId);

                conn.commit();
                System.out.println("Successfully transferred " + amount + " from Account " + fromId + " to Account " + toId);
            } catch (Exception e) {
                if (afterDebit != null) {
                    conn.rollback(afterDebit);
                }
                conn.rollback();
                System.out.println("Transfer failed. Transaction rolled back completely.");
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // 5. View Single Account Details
    public void viewAccountDetails(int accountId) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("\n--- Account Details ---");
                    System.out.println("Account ID   : " + rs.getInt("account_id"));
                    System.out.println("Holder Name  : " + rs.getString("account_holder"));
                    System.out.println("Email        : " + rs.getString("email"));
                    System.out.println("Balance      : " + rs.getBigDecimal("balance"));
                    System.out.println("Account Type : " + rs.getString("account_type"));
                    System.out.println("Created Date : " + rs.getDate("created_date"));
                } else {
                    System.out.println("No account found with ID: " + accountId);
                }
            }
        }
    }

    // 6. View All Accounts using ResultSetMetaData
    public void viewAllAccounts() throws SQLException {
        String sql = "SELECT * FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            System.out.println("\n--- All Bank Accounts ---");
            for (int i = 1; i <= colCount; i++) {
                System.out.printf("%-18s", meta.getColumnName(i).toUpperCase());
            }
            System.out.println("\n------------------------------------------------------------------------------------------------------------");

            while (rs.next()) {
                for (int i = 1; i <= colCount; i++) {
                    System.out.printf("%-18s", rs.getString(i));
                }
                System.out.println();
            }
        }
    }

    // 8. Batch Account Creation
    public void batchCreateAccounts(List<Account> accounts) throws SQLException {
        String sql = "INSERT INTO accounts (account_holder, email, balance, account_type, created_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            try {
                for (Account acc : accounts) {
                    pstmt.setString(1, acc.getAccountHolder());
                    pstmt.setString(2, acc.getEmail());
                    pstmt.setBigDecimal(3, acc.getBalance());
                    pstmt.setString(4, acc.getAccountType());
                    pstmt.setDate(5, acc.getCreatedDate());
                    pstmt.addBatch();
                }
                int[] results = pstmt.executeBatch();
                conn.commit();
                System.out.println("Batch completed! Created " + results.length + " accounts.");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Bonus: Update Balance via Updatable ResultSet
    public void updateBalanceViaResultSet(int accountId, BigDecimal newBalance) throws Exception {
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }
        String sql = "SELECT account_id, balance FROM accounts WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                rs.updateBigDecimal("balance", newBalance);
                rs.updateRow();
                System.out.println("Balance updated via Updatable ResultSet for Account ID " + accountId);
            } else {
                System.out.println("Account ID " + accountId + " not found.");
            }
        }
    }

    private BigDecimal getBalanceInternal(Connection conn, int accountId) throws Exception {
        String sql = "SELECT balance FROM accounts WHERE account_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                } else {
                    throw new Exception("Account ID " + accountId + " not found.");
                }
            }
        }
    }
}