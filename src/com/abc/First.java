package com.abc;

import java.sql.*;
import java.util.*;

class Employee {
    String name;
    int age;
    char designation;
    double salary;

    Employee(String name, int age, char designation, double salary) {
        this.name = name;
        this.age = age;
        this.designation = designation;
        this.salary = salary;
    }
}

public class First {

    static Scanner sc = new Scanner(System.in);

 
    static final String URL = "jdbc:mysql://localhost:3306/employee_db";
    static final String USER = "root";
    static final String PASS = "Root123$"; 

    public static void main(String[] args) {

        while (true) {
            System.out.println("\nPlease enter your choice:");
            System.out.println("1. Create  2. Display  3. Raise Salary  4. Exit");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    createEmployee();
                    break;

                case 2:
                    displayEmployees();
                    break;

                case 3:
                    raiseSalary();
                    break;

                case 4:
                    System.out.println("Exiting... Thank you!");
                    return;

                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    static void createEmployee() {
        while (true) {
            try {
                System.out.print("Enter your name: ");
                String name = sc.nextLine();

                System.out.print("Enter your age (20-60): ");
                int age = sc.nextInt();
                sc.nextLine();

                System.out.print("Enter your designation (P/M/T): ");
                char d = Character.toUpperCase(sc.next().charAt(0));
                sc.nextLine();

                double salary = 0;
                if (d == 'P') salary = 20000;
                else if (d == 'M') salary = 25000;
                else if (d == 'T') salary = 15000;
                else {
                    System.out.println("Invalid designation!");
                    continue;
                }

             
                Connection con = getConnection();
                String query = "INSERT INTO employees (name, age, designation, salary) VALUES (?, ?, ?, ?)";
                PreparedStatement pst = con.prepareStatement(query);

                pst.setString(1, name);
                pst.setInt(2, age);
                pst.setString(3, String.valueOf(d));
                pst.setDouble(4, salary);

                pst.executeUpdate();
                con.close();

                System.out.println("Employee added successfully!");

                System.out.print("Do you want to add another? (Y/N): ");
                char ch = Character.toUpperCase(sc.next().charAt(0));
                sc.nextLine();

                if (ch == 'N') break;

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    static void displayEmployees() {
        try {
            Connection con = getConnection();
            String query = "SELECT * FROM employees";
            PreparedStatement pst = con.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            System.out.println("\n--- Employee Details ---");
            while (rs.next()) {
                System.out.println("Name: " + rs.getString("name")
                        + ", Age: " + rs.getInt("age")
                        + ", Designation: " + rs.getString("designation")
                        + ", Salary: " + rs.getDouble("salary"));
            }

            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void raiseSalary() {
        try {
            System.out.print("Enter name of employee: ");
            String name = sc.nextLine();

            System.out.print("Enter raise percentage (1-10): ");
            int percent = sc.nextInt();
            sc.nextLine();

            Connection con = getConnection();

          
            String updateQuery = "UPDATE employees SET salary = salary + (salary * ? / 100) WHERE name = ?";
            PreparedStatement pst = con.prepareStatement(updateQuery);

            pst.setInt(1, percent);
            pst.setString(2, name);
            int rows = pst.executeUpdate();
            con.close();

            if (rows > 0)
                System.out.println("Salary updated successfully!");
            else
                System.out.println("Employee not found!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
