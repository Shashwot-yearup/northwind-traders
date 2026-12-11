package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.*;

public class NorthWindAPP {
    public static void main(String[] args) {

        //create the datasource
        BasicDataSource dataSource = new BasicDataSource();

        //set the url for the datasource to connect to
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");

        //Create a database username and password and Never put your original username and password
        dataSource.setUsername(System.getenv("USER"));
        dataSource.setPassword(System.getenv("PASSWORD"));

        //Make the query
        String sql = """
                    SELECT 
                        productName                    
                        FROM 
                      Products
                """;

        try (
                Connection connection = dataSource.getConnection(); //Connection to the database

                //Prepared the statement safely to the database
                PreparedStatement stmt = connection.prepareStatement(sql); //Always use a preparedStatement because it is a safer option.

                ResultSet resultSet = stmt.executeQuery(); //execute the query
        ) {

            //print results
            printResults(resultSet);

        } catch (SQLException e) {
            System.out.println("Can't get all the films: " + e.getMessage());
        }
    }

    //Method to printResults in a format
    public static void printResults(ResultSet results) throws SQLException {

        //get the meta data so we have access to the field names
        ResultSetMetaData metaData = results.getMetaData();
        //get the number of rows returned
        int columnCount = metaData.getColumnCount();

        //this is looping over all the results from the DB
        while (results.next()) {

            //loop over each column in the rown and display the data
            for (int i = 1; i <= columnCount; i++) {
                //gets the current colum name
                String columnName = metaData.getColumnName(i);
                //get the current column value
                String value = results.getString(i);
                //print out the column name and column value
                System.out.println(columnName + ": " + value + " ");
            }

            //print an empty line to make the results prettier
            System.out.println();
        }
    }
}