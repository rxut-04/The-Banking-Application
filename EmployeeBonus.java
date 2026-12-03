package com.BankingApplication;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import java.sql.Connection;

public class EmployeeBonus {
	void employeeBonus(){
		Connection con = DbConnection.connect();
		Scanner sc = new Scanner(System.in);
		System.out.println("Enter Employee ID to know salary: ");
		int id = sc.nextInt();
		try {
			PreparedStatement p10 = con.prepareStatement("Select * from employees where Emp_id=?");
			p10.setInt(1, id);
			ResultSet rs = p10.executeQuery();
			while(rs.next()){
				int salary = rs.getInt(4);
				System.out.println("Employee Current Salary is: " + salary);
				System.out.println();
				
				int bonus;
				while(true){
					System.out.println("Enter Employee Bonus!!!: ");
					bonus = sc.nextInt();
					if(bonus<0){
						System.err.println("Entered Bonus is in Negative Format !!!");
					}else{
						break;
					}
				}
					
				int newSalary = salary + bonus;
				PreparedStatement p11 = con.prepareStatement("update employees set Salary=? where Emp_id=?");
				p11.setInt(1, newSalary);
				p11.setInt(2, id);
				int result = p11.executeUpdate();
				if(result>0){
					System.out.println("Bonus Added Successfully !!!");
					System.out.println();
				}else{
					System.out.println("Bonus Failed To Add !!!");
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
