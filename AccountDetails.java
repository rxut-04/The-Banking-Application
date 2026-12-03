package com.BankingApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.Random;

public class AccountDetails {
	Scanner sc = new Scanner(System.in);
	void addEmployees(){
			Random random = new Random();
			Connection con = DbConnection.connect();
			
			int acc = random.nextInt(1_000_000_000);
			
			System.out.println("Enter Employee name: ");
			String emp_name = sc.next();
			
			int sal;
			while(true){
				System.out.println("Enter Employee Salary: ");
				sal = sc.nextInt();
				if(sal < 0){
					System.err.println("You can't Enter Negative Salary !!!");
				}else{
					break;
				}
			}
			
			System.out.println("Enter Employee age: ");
			int age = sc.nextInt();
			
			System.out.println("Enter Balance: ");
			int bal = sc.nextInt();
			System.out.println("Please Remember Your Account Number :" + acc);
			
			System.out.println("");
			try {
		
				PreparedStatement ps = con.prepareStatement("insert into employees value(?,?,?,?,?,?)");
				
				ps.setInt(1,0);
				ps.setInt(2,acc);
				ps.setString(3,emp_name);
				ps.setInt(4,sal);
				ps.setInt(5,age);
				ps.setInt(6,bal);
				
				int i = ps.executeUpdate();
				if(i > 0){
					System.out.println(i + "Rows Affected!");
					
				}else{
					System.out.println("Failed to Insert data!");
				}			 
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}	
	}
	void displayEmployees(){
		Connection con = DbConnection.connect();
		System.out.println("Enter an Id for any Employee: ");
		int id2 = sc.nextInt();
		
		
		try {
			
			PreparedStatement ps1 = con.prepareStatement("select * from employees where Emp_id=?");
			ps1.setInt(1,id2);
			
			ResultSet rs = ps1.executeQuery();
			while(rs.next()){
				System.out.println();
				System.out.println("Employee Details are: ");
				System.out.println("Employee id is: " + rs.getInt(1));
				System.out.println("Employee Account Number is: " + rs.getInt(2));
				System.out.println("Employee Name: " + rs.getString(3));
				System.out.println("Employee Salary: " + rs.getInt(4));
				System.out.println("Employee Age: " + rs.getInt(5));
				System.out.println("Employee Current Balance: " + rs.getInt(6));
				System.out.println();
			}
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	} 
	void checkBalance(){
		Connection con = DbConnection.connect();
		try {
			PreparedStatement ps1 = con.prepareStatement("select * from employees");
			ResultSet rs1 = ps1.executeQuery();
			while(rs1.next()){
				int acc = rs1.getInt(2);
				int balance;
				while(true){
					System.out.println("Enter Employee Account Number to check Balance: ");
					balance = sc.nextInt();
					if(balance == acc){
						System.out.println("Entered Account Number Matched !!!");
					}else{
						System.err.println("Account Number Did not Match to Existing your Existing Account");
						break;
					}
					PreparedStatement ps2 = con.prepareStatement("select * from employees where Account_Number = ?");
					
					ps2.setInt(1,balance);
					ResultSet rs = ps2.executeQuery();
					while(rs.next()){
						System.out.println("Employee Current Balance is: " + rs.getInt(6));
						System.out.println();
					}
					break;
				}
				break;
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	void CheckUpdatedSalary(){
		Connection con = DbConnection.connect();
		System.out.println("Enter Employee ID to check Updated Salary: ");
		int salary = sc.nextInt();
		
		try {
			
			PreparedStatement ps2 = con.prepareStatement("select * from employees where Emp_id=?");
			ps2.setInt(1,salary);
			ResultSet rs = ps2.executeQuery();
			while(rs.next()){
				System.out.println("Employee Current Updated Salary is: " + rs.getInt(4));
				System.out.println();
			}		
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
