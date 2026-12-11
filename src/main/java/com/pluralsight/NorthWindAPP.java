package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class NorthWindAPP {
    public static void main(String[] args) {

        //create the datasource
        BasicDataSource dataSource = new BasicDataSource();

        //set the url for the datasource to connect to
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");

        //Create a database username and password and Never put your original username and password
        dataSource.setUsername(System.getenv("USER"));
        dataSource.setPassword(System.getenv("PASSWORD"));

        Scanner myScanner = new Scanner(System.in);

        try (
                Connection connection = dataSource.getConnection();
        ) {

            while (true) {

                System.out.println("""
                        
                        What do you want to do?
                            1)Display All product
                            2)Display All customer
                            3)Display a product by categoryid
                            0)Exit!
                        """);

                switch (myScanner.nextInt()) {
                    case 1 -> displayAllProducts(connection);
                    case 2 -> displayAllCustomer(connection);
                    case 3 -> displayAllCategories(connection, myScanner);
                    case 0 -> {
                        System.out.println("Bye bye!");
                        System.exit(0);
                    }
                }
            }
        } catch (Exception e) {

            System.out.println(e.getMessage());

        }
    }
    //method to display all films
    public static void displayAllCategories(Connection connection, Scanner myScanner){

        System.out.println("What Categories ID do you want to display?");

        int CategoriesID = myScanner.nextInt();

        String sql = """
             SELECT 
                productid
                ,productname
                ,unitprice
                ,unitsinstock
            FROM 
              Products
            WHERE
               categoryid = ?;
        """;

        try(
                PreparedStatement stmt = connection.prepareStatement(sql);

        ) {

            //replace the ? in a safe way to avoid sql injection attacks
            stmt.setInt(1, CategoriesID);

            try(
                    ResultSet resultSet = stmt.executeQuery();
            ){

                printResults(resultSet);

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

        } catch (SQLException e) {
            System.out.println("Can't get the cateory by id: " + e.getMessage() );
        }

    }

    //Method to display all the customers
    public static void displayAllCustomer(Connection connection) {
        //Make the query
        String sql = """
                    SELECT 
                        ContactName
                        ,CompanyName
                        ,city
                        ,Country
                        ,Phone
                        FROM 
                      customers
                    ORDER BY
                        Country
                """;

        try (
                //Prepared the statement safely to the database
                PreparedStatement stmt = connection.prepareStatement(sql); //Always use a preparedStatement because it is a safer option.

                ResultSet resultSet = stmt.executeQuery(); //execute the query
        ) {

            //print results
            printResults(resultSet);

        } catch (SQLException e) {
            System.out.println("Can't get all the customers: " + e.getMessage());
        }
    }

    //Method to display all the products
    public static void displayAllProducts(Connection connection) {
        //Make the query
        String sql = """
                    SELECT 
                        ProductID
                        ,ProductName
                        ,unitprice
                        ,Unitsinstock
                        FROM 
                      Products;
                """;

        try (
                //Prepared the statement safely to the database
                PreparedStatement stmt = connection.prepareStatement(sql); //Always use a preparedStatement because it is a safer option.

                ResultSet resultSet = stmt.executeQuery(); //execute the query
        ) {

            //print results
            printResults(resultSet);

        } catch (SQLException e) {
            System.out.println("Can't get all the products: " + e.getMessage());
        }
    }

    //Method to printResults in a format
    public static void printResults(ResultSet results) throws SQLException {

        //get the meta data so we have access to the field names
        ResultSetMetaData metaData = results.getMetaData();

        //get the number of columns returned
        int columnCount = metaData.getColumnCount();

        //store the column widths
        int[] columnWidths = new int[columnCount];

        //set the column widths based on the column names
        for (int i = 1; i <= columnCount; i++) {
            columnWidths[i - 1] = metaData.getColumnName(i).length() + 2;
        }

        //store all the results so we can calculate the column widths
        List<String[]> rows = new ArrayList<>();

        while (results.next()) {
            String[] row = new String[columnCount];

            for (int i = 1; i <= columnCount; i++) {
                String value = results.getString(i);
                row[i - 1] = value;

                if (value != null && value.length() + 2 > columnWidths[i - 1]) {
                    columnWidths[i - 1] = value.length() + 2;
                }
            }

            rows.add(row);
        }

        //print the column names
        for (int i = 1; i <= columnCount; i++) {
            System.out.printf("%-" + columnWidths[i - 1] + "s",
                    metaData.getColumnName(i));
        }
        System.out.println();

        //print a separator line
        for (int i = 1; i <= columnCount; i++) {
            int nameLength = metaData.getColumnName(i).length();

            System.out.print("_".repeat(nameLength));

            System.out.print(" ".repeat(columnWidths[i - 1] - nameLength));
        }
        System.out.println();

        //Forloop to loop over all the results from the DB
        for (String[] row : rows) {

            //loop over each column in the row and display the data
            for (int i = 1; i <= columnCount; i++) {
                String value = row[i - 1];

                //print the column value
                System.out.printf("%-" + columnWidths[i - 1] + "s",
                        value == null ? "NULL" : value);
            }

            //print an empty line to make the results prettier
            System.out.println();
        }
    }
}