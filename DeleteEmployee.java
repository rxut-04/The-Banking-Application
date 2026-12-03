package com.BankingApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class DeleteEmployee {
	void deleteEmployee(){
		Connection con = DbConnection.connect();
		Scanner sc = new Scanner(System.in);
		
		System.out.println("Enter Employee Id to delete record: ");
		int id = sc.nextInt();
		
		try {
			PreparedStatement p9 = con.prepareStatement("delete from employees where Emp_id=?");
			p9.setInt(1,id);
			int a = p9.executeUpdate();
			if(a>0){
				System.out.println("Record Deleted Successfully !!!");
				System.out.println();
			}else{
				System.out.println("Failed to delete record !!!");
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}	
}
