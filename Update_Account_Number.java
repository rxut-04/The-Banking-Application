package com.BankingApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Random;
import java.util.Scanner;

public class Update_Account_Number {
	void update_account_number(){
		Connection con = DbConnection.connect();
		Scanner sc = new Scanner(System.in);
		int id; 
		while(true){
			System.out.println("Enter An Id of an Employee: ");
			id = sc.nextInt();
			if(id < 0){
				System.err.println("Can't Enter Id in Negative format");
			}else{
				break;
			}
		}
		
		try {
			Random random = new Random();
			int acc_no = random.nextInt(1_000_000_000);
			PreparedStatement ps = con.prepareStatement("update employees set Account_Number = ? where Emp_id = ?");
			ps.setInt(1, acc_no);
			ps.setInt(2, id);
			int result = ps.executeUpdate();
			System.out.println("Please Remember your new Acc Number: " + acc_no);
			if(result > 0){
				System.out.println("Updated Successfully!!!");
				System.out.println();
			}else{
				System.out.println("Failed to Update Account Number!!!");
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
