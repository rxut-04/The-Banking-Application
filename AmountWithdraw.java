package com.BankingApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AmountWithdraw {
	void withDraw(){
		Scanner sc3 = new Scanner(System.in);
		Connection con = DbConnection.connect();
		System.out.println("Enter Id of any Employee to show Curent Balance: ");
		int id1 = sc3.nextInt();
		
		try {
			PreparedStatement ps2 = con.prepareStatement("select * from employees where Emp_id=?");
			ps2.setInt(1, id1);
			ResultSet rs = ps2.executeQuery();
			
			while(rs.next()){
				int currbal = rs.getInt(6);
				System.out.println("Your Current Balance is: " + currbal);
				if(currbal>50000){
					int withdraw;
					while(true){
						System.out.println("Enter your Amount to WithDraw: ");
						withdraw = sc3.nextInt();
						if(withdraw < 0){
							System.err.println("Entered Amount is in Negative format !!!");
						}else{
							break;
						}
						
						int newbal = 0;
						if(currbal < newbal){
							newbal = currbal - withdraw;
						}else{
							break;
						}
						if(currbal > newbal){
							newbal = currbal - withdraw;
						}else{
							break;
						}
						
						
						PreparedStatement ps3 = con.prepareStatement("update employees set Balance=? where Emp_id=?");
						ps3.setInt(1,newbal);
						ps3.setInt(2, id1);
						int rowsUpdated = ps3.executeUpdate();
						if (rowsUpdated > 0) {
							System.out.println("Amount with Draw Successfully!!!");
							System.out.println();
					    } else {
					        System.out.println("Failed to WithDraw!!.");
					    }
					}
					
				}
				System.out.println("Failed to WithDraw!!.");
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
