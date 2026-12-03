package com.BankingApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class UpdateEmployee {
	Scanner sc = new Scanner(System.in);
	void updateEmployee(){
		Connection con = DbConnection.connect();
		System.out.println("Enter Employee Id: ");
		int empid = sc.nextInt();
		
		try {
			System.out.println("Enter Updated Employee name: ");
			String empnname = sc.next();
			
			System.out.println("Enter Updated age: ");
			int age = sc.nextInt();
			int sal;
			while(true){
				System.out.println("Enter Updated Salary: ");
				 sal = sc.nextInt();
				if(sal<0){
					System.err.println("You Cant Enter Negative Salary!!!");
					
				}else{
					break;
				}
			}
			PreparedStatement ps8 = con.prepareStatement("update employees set Emp_name=?,Salary=? ,Age=? where Emp_id=?");
			ps8.setString(1, empnname);
			ps8.setInt(2, sal);
			ps8.setInt(3, age);
			ps8.setInt(4, empid);
			int a = ps8.executeUpdate();
			if(a>0){
				System.out.println("Record Updated Successfully !!!");
				System.out.println();
			}else{
				System.out.println("Failed to update !!!");
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
