package com.BankingApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class FeedBack {

    void lowbal() {
        Scanner sc = new Scanner(System.in);
        Connection con = DbConnection.connect();
        PreparedStatement ps = null;

        System.out.println("Search Employee by:");
        System.out.println("1. Name");
        System.out.println("2. Age");
        System.out.println("3. Account Number");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();

        try {
            if (choice < 0) {
                System.err.println("Please Enter choice in Positive Format!!!");
                return;
            } else {
                System.out.println("Valid Choice!!!");
            }

            switch (choice) {
                case 1:
                    System.out.println("Enter Employee Name (or part of it): ");
                    sc.nextLine(); // Consume leftover newline
                    String name = sc.nextLine();
                    ps = con.prepareStatement("SELECT * FROM employees WHERE Emp_name LIKE ?");
                    ps.setString(1, "%" + name + "%");
                    break;

                case 2:
                    System.out.println("Enter Employee Age: ");
                    int age = sc.nextInt();
                    ps = con.prepareStatement("SELECT * FROM employees WHERE Age = ?");
                    ps.setInt(1, age);
                    break;

                case 3:
                    System.out.println("Enter Employee Account Number: ");
                    int accountNumber = sc.nextInt();
                    ps = con.prepareStatement("SELECT * FROM employees WHERE Account_Number = ?");
                    ps.setInt(1, accountNumber);
                    break;

                default:
                    System.out.println("Invalid choice!");
                    return;
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                System.out.println();
                System.out.println("Employee Details:");
                System.out.println("Employee ID: " + rs.getInt("Emp_id"));
                System.out.println("Employee Account Number: " + rs.getInt("Account_Number"));
                System.out.println("Employee Name: " + rs.getString("Emp_name"));
                System.out.println("Employee Salary: " + rs.getInt("Salary"));
                System.out.println("Employee Age: " + rs.getInt("Age"));
                int balance = rs.getInt("Balance");
                System.out.println("Employee Current Balance: " + balance);

                if (balance < 50000000) {
                    System.err.println("** Notification: Low Balance! Please notify the employee to maintain the minimum balance. **");
                }

                System.out.println();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
