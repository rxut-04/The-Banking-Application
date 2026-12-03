package com.BankingApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import com.BankingApplication.DbConnection;

public class AmountDeposite {
	void deposite(){
		Scanner sc2 = new Scanner(System.in);
		Connection con = DbConnection.connect();
		System.out.println("Enter Id of curent Balance: ");
		int balance = sc2.nextInt();
		
		try {
			PreparedStatement psmt1 = con.prepareStatement("select * from employees where Emp_id=?");
			psmt1.setInt(1,balance);
			ResultSet rs1 =psmt1.executeQuery();
			
			int bal1 = 0;
			while(rs1.next()){
				 bal1 = rs1.getInt(6);
				System.out.println("Balance for ID : " + balance + " is: "  + bal1);
			}
			
			
			int updatebalance;
			while(true){
				System.out.println("Enter updated balance: ");
				updatebalance = sc2.nextInt();
				if(updatebalance < 0){
					System.err.println("You Can't Enter Negative Amount to Deposite !!!");
				}else{
					break;
				}
			}
			
			int updatedbalance = bal1 + updatebalance;
			
			PreparedStatement psmt2 = con.prepareStatement("UPDATE employees SET Balance = ? WHERE Emp_id = ?");
		    psmt2.setInt(1, updatedbalance); // Set updated balance
		    psmt2.setInt(2, balance); // Set user ID
		    int rowsUpdated = psmt2.executeUpdate();

		    if (rowsUpdated > 0) {
		        System.out.println("Balance updated successfully!");
		        System.out.println();
		    } else {
		        System.out.println("Failed to update balance. User ID may not exist.");
		    }
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	}

