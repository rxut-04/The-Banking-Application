package com.BankingApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AmountTransfer {
	void amountTransfer(){
		Scanner sc = new Scanner(System.in);
		Connection con = DbConnection.connect();
		
		System.out.println("Enter your Id to Search Your info");
		int id3 = sc.nextInt();
		
		System.out.println("Enter Receivers Id to Get There Bank Details");
		int id4 = sc.nextInt();
		
		try {
			PreparedStatement ps4 = con.prepareStatement("select * from employees where Emp_id=?");
			ps4.setInt(1,id3);
			ResultSet rs4 = ps4.executeQuery();
			
			
			PreparedStatement ps5 = con.prepareStatement("select * from employees where Emp_id=?");
			ps5.setInt(1,id4);
			ResultSet rs5 = ps5.executeQuery();
				
			while(rs4.next() && rs5.next()){
				
				int currbal = rs4.getInt(6);
				System.out.println("Your Current Balance is: " + currbal); //20000000
		
				int currbal1 = rs5.getInt(6);
				System.out.println("Receiver's Current Balance is: " + currbal1); // 2300000
				
				int newbal1;
				while(true){
					System.out.println("Enter Senders New Amount to Transfer: ");
					newbal1 = sc.nextInt();
					if(newbal1 < 0){
						System.err.println("Amount Entered is in Negative Format !!!");
					}else{
						break;
					}
				}
				int newbal = currbal - newbal1;
				PreparedStatement ps6 = con.prepareStatement("update employees set Balance=? where Emp_id=?");
				ps6.setInt(1,newbal);
				ps6.setInt(2,id3);
				int row = ps6.executeUpdate();
				
				int newbal2 = currbal1 + newbal1;
				PreparedStatement ps7 = con.prepareStatement("update employees set Balance=? where Emp_id=?");
				ps7.setInt(1,newbal2);
				ps7.setInt(2,id4);
				int row1 = ps7.executeUpdate();
				
				if (row == 1 && row1 == 1){
					System.out.println("Transfer Successfull !!!");
					System.out.println();
				}else{
					System.out.println("Failed To transfer Money !!");
				}	
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
