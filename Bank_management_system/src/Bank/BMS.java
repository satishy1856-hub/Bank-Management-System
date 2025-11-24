package Bank;

import java.sql.*;
import java.util.Scanner;

public class BMS {
	static final String URL = "jdbc:mysql://localhost:3306/bank_db";
	static final String USER = "root";
	static final String PASS = "@My9326188406";

	public static Connection connect() throws SQLException {
		return DriverManager.getConnection(URL, USER, PASS);
	}

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Scanner sc = new Scanner(System.in);
		int choice;
		try (Connection conn = connect()) {
			do {
				System.out.println("\n===== BANK MENU =====");
				System.out.println("1. Create Account");
				System.out.println("2. View Accounts");
				System.out.println("3. Deposit");
				System.out.println("4. Withdraw");
				System.out.println("5. Delete Account");
				System.out.println("0. Exit");
				System.out.print("Choose: ");
				choice = sc.nextInt();
				sc.nextLine();

				switch (choice) {
				case 1: {
					System.out.print("Name: ");
					String name = sc.nextLine();
					System.out.print("Email: ");
					String email = sc.nextLine();
					System.out.print("Initial Balance: ");
					double bal = sc.nextDouble();
					try (PreparedStatement ps = conn
							.prepareStatement("INSERT INTO accounts(name, email, balance) VALUES (?, ?, ?)")) {
						ps.setString(1, name);
						ps.setString(2, email);
						ps.setDouble(3, bal);
						ps.executeUpdate();
						System.out.println(" Account Created!");
					}
				}
				case 2: {
					try (Statement st = conn.createStatement();
							ResultSet rs = st.executeQuery("SELECT * FROM accounts")) {
						System.out.println("\n-- Account List --");
						while (rs.next()) {
							System.out.printf("ID: %d | Name: %s | Email: %s | Balance: %.2f%n", rs.getInt(1),
									rs.getString(2), rs.getString(3), rs.getDouble(4));
						}
					}
				}
				case 3: {
					System.out.print("Account ID: ");
					int id = sc.nextInt();
					System.out.print("Deposit Amount: ");
					double amt = sc.nextDouble();
					try (PreparedStatement ps = conn
							.prepareStatement("UPDATE accounts SET balance = balance + ? WHERE account_id = ?")) {
						ps.setDouble(1, amt);
						ps.setInt(2, id);
						int rows = ps.executeUpdate();
						System.out.println(rows > 0 ? " Deposited!" : " Account not found.");
					}
				}
				case 4: {
					System.out.print("Account ID: ");
					int id = sc.nextInt();
					System.out.print("Withdraw Amount: ");
					double amt = sc.nextDouble();
					try (PreparedStatement ps = conn
							.prepareStatement("SELECT balance FROM accounts WHERE account_id = ?")) {
						ps.setInt(1, id);
						ResultSet rs = ps.executeQuery();
						if (rs.next() && rs.getDouble(1) >= amt) {
							try (PreparedStatement upd = conn.prepareStatement(
									"UPDATE accounts SET balance = balance - ? WHERE account_id = ?")) {
								upd.setDouble(1, amt);
								upd.setInt(2, id);
								upd.executeUpdate();
								System.out.println("Withdrawn!");
							}
						} else
							System.out.println("Insufficient funds or account not found.");
					}
				}
				case 5: {
					System.out.print("Account ID to delete: ");
					int id = sc.nextInt();
					try (PreparedStatement ps = conn.prepareStatement("DELETE FROM accounts WHERE account_id = ?")) {
						ps.setInt(1, id);
						int rows = ps.executeUpdate();
						System.out.println(rows > 0 ? " Account Deleted!" : " Account not found.");
					}
				}
				case 0:
					System.out.println(" Goodbye!");
				default:
					System.out.println(" Invalid choice.");
				}
			} while (choice != 0);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		sc.close();

	}

}
