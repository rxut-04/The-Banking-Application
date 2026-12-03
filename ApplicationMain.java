package com.BankingApplication;

import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ApplicationMain {
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		while(true){
			Scanner sc1 = new Scanner(System.in);
			System.out.println();
			System.out.println("                                                    		Employees Operation");
	        System.out.println("    +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-    ");
	        System.out.println("    1 . Add Employees           2 . Display Employees           3 . Update Employees            4 . Delete Employee            13 .Search Employess");
	        System.out.println("    14 . Notification update");
	        System.out.println();
	        System.out.println("                                                     Money Operations");
	     
	        System.out.println("    +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+--+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-    ");
	        System.out.println("    5 . Check Balance           6 . Deposite Amount             7 . WithDraw Amount             8 . Transfer Amount");
	        System.out.println("");
	        System.out.println("                                                     Bonus Operations!");
	        System.out.println("    +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-    ");
	        System.out.println("		9 . Add Employee Bonus      				      10 . Check Updated Salary");			
	        System.out.println("");
	        System.out.println("                                                     Other Operation");
	        System.out.println("    +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-    ");
	        System.out.println("						11 . Update Account Number");
	        System.out.println();
	        
	        System.out.println("                                                     Exit Operation");
	        System.out.println("    +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-    ");
	        System.out.println("							12 . Exit !"); 
	        System.out.println();
	        System.out.print("Enter your choice: ");
			int choice1 = sc1.nextInt();
			
			switch(choice1){
			case 1:
				try{
					AccountDetails ad = new AccountDetails();
					ad.addEmployees();
				}catch(NoSuchElementException e){
					e.printStackTrace();
				}
				break;
			case 2:
				try{
					AccountDetails ax = new AccountDetails();
					ax.displayEmployees();
				}catch(NoSuchElementException d){
					d.printStackTrace();
				}
				break;
			case 3:
				try{
					UpdateEmployee up = new UpdateEmployee();
					up.updateEmployee();
				}catch(NoSuchElementException jj){
					jj.printStackTrace();
				}
				break;
			case 4:
				try{
					DeleteEmployee de = new DeleteEmployee();
					de.deleteEmployee();
				}catch(NoSuchElementException v){
					v.printStackTrace();
				}
				break;
			case 5:
				try{
					AccountDetails as = new AccountDetails();
					as.checkBalance();
				}catch(NoSuchElementException g){
					g.printStackTrace();
				}
				break;
				
			case 6:
				try{
					AmountDeposite add = new AmountDeposite();
					add.deposite();
				}catch(NoSuchElementException f){
					f.printStackTrace();
				}
				break;
				
			case 7:
				try{
					AmountWithdraw with = new AmountWithdraw();
					with.withDraw();
				}catch(NoSuchElementException f){
					f.printStackTrace();
				}	
				break;
			case 8:
				try{
					AmountTransfer at = new AmountTransfer();
					at.amountTransfer();
				}catch(NoSuchElementException fe){
					fe.printStackTrace();
				}
				break;
			case 9:
				try{
					EmployeeBonus eb = new EmployeeBonus();
					eb.employeeBonus();
				}catch(NoSuchElementException ff){
					ff.printStackTrace();
				}
				break;
			case 10:
				try{
					AccountDetails kk = new AccountDetails();
					kk.CheckUpdatedSalary();
				}catch(NoSuchElementException tt){
					tt.printStackTrace();
				}
			case 11:
				try{
					Update_Account_Number ac = new Update_Account_Number();
					ac.update_account_number();
				}
				catch(InputMismatchException rr){
					rr.printStackTrace();
				}
				break;
			case 12:     
                System.out.println("Exiting the application. Goodbye!");
                sc1.close();
                System.exit(0);
                break;
			case 13 :
				try{
					SearchEmployees adde = new SearchEmployees();
					adde.searchEmployees();
				}catch(NoSuchElementException tyu){
					tyu.printStackTrace();
				}
				break;
			case 14 :
				try{
					FeedBack fb = new FeedBack();
					fb.lowbal();
				}catch(NoSuchElementException t){
					t.printStackTrace();
				}
				break;
            default:
                System.out.println("Invalid choice. Please try again.");
                break;
		}
	}	
	}
}
