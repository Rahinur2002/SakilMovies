package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Application needs two arguments to run: " +
                    "java com.pluralsight.Main <username> <password>");
            System.exit(1);
        }

        String username = args[0];
        String password = args[1];

        BasicDataSource dataSource = new BasicDataSource();

        dataSource.setUrl("jdbc:mysql://localhost:3306/sakila");
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter the last name of the actor: ");
        String lastName = scanner.nextLine();
        actorLastName(dataSource, lastName);

        System.out.println("Enter the first name of the actor: ");
        String firstName = scanner.nextLine();
        System.out.println("Enter last Name: ");
        String lastName2 = scanner.nextLine();

        actorMovies(dataSource,firstName,lastName2);

    }

    public static void actorLastName(BasicDataSource dataSource, String lastName) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement("""
                     SELECT last_name, first_name
                     FROM actor
                     Where last_name = ?;
                     """)) {
            preparedStatement.setString(1, lastName);
            try (ResultSet result = preparedStatement.executeQuery()) {
                System.out.println("Actors with that last name:");

                while (result.next()) {
                    String actorLastNme = result.getString("last_name");
                    String actorFirstName = result.getString("first_name");
                    System.out.println("First Name: " + actorFirstName);
                    System.out.println("Last Name :" + actorLastNme);
                }

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public static void actorMovies(BasicDataSource dataSource, String firstName, String lastName) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement("""
                     SELECT title
                     FROM actor a
                     inner join film_actor fa on a.actor_id = fa.actor_id
                     inner join film f on f.film_id = fa.film_id
                     Where first_name = ? AND
                     last_name = ?;
                     """)) {
            preparedStatement.setString(1, firstName);
            preparedStatement.setString(2, lastName);
            try (ResultSet result = preparedStatement.executeQuery()) {
                System.out.println("Movies with that actor:");

                while (result.next()) {
                    String title = result.getString("title");
                    System.out.println("Title: " + title);

                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }
}
