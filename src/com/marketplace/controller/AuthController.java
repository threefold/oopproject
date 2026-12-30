package com.marketplace.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.marketplace.database.DatabaseConnection;
import com.marketplace.exception.InvalidInputException;
import com.marketplace.model.User;

// Controller: handles login and registration from LoginFrame.
// (The SQL for the users table lives here so it is easy to find.)
public class AuthController {

    public AuthController() {
    }

    // LOGIN: returns the User object when email + password are correct,
    // or throws InvalidInputException with a friendly message.
    public User login(String email, String password) throws InvalidInputException {

        // Validate: both fields must be filled
        if (email == null || email.trim().equals("")
                || password == null || password.trim().equals("")) {
            throw new InvalidInputException("Please fill in both email and password.");
        }

        User user = null;
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: soft-deleted users can never log in (is_deleted = 0)
            String sql = "SELECT * FROM users WHERE email = ? AND password = ? AND is_deleted = 0";
            statement = connection.prepareStatement(sql);
            statement.setString(1, email.trim());
            statement.setString(2, password);
            resultSet = statement.executeQuery();

            if (resultSet.next()) {
                user = readUser(resultSet);
            }
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, resultSet);
        }

        if (user == null) {
            throw new InvalidInputException("Wrong email or password. Please try again.");
        }
        return user;
    }

    // REGISTER: returns the new User after a successful registration.
    public User register(String name, String email, String password, String role)
            throws InvalidInputException {

        // Validate: all fields must be filled
        if (name == null || name.trim().equals("")) {
            throw new InvalidInputException("Please fill in your name.");
        }
        if (email == null || email.trim().equals("")) {
            throw new InvalidInputException("Please fill in your email.");
        }
        if (password == null || password.trim().equals("")) {
            throw new InvalidInputException("Please fill in your password.");
        }
        if (password.trim().length() < 4) {
            throw new InvalidInputException("Password must be at least 4 characters.");
        }

        // Validate: email must contain @ (simple Year-2 level check)
        if (!email.trim().contains("@")) {
            throw new InvalidInputException("Email must contain the @ symbol.");
        }

        // Check duplicate email before inserting
        if (emailExists(email.trim())) {
            throw new InvalidInputException("This email is already registered.");
        }

        // Create the User model and save it (role default is "buyer")
        String safeRole = role;
        if (safeRole == null || safeRole.trim().equals("")) {
            safeRole = "buyer";
        }
        User user = new User(0, name.trim(), email.trim(), password.trim(), safeRole, 0, 0);

        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: insert a new user with the default 0 points and RM0.00 balance
            String sql = "INSERT INTO users (name, email, password, role, points_balance, balance, is_deleted) "
                    + "VALUES (?, ?, ?, ?, 0, 0.00, 0)";
            statement = connection.prepareStatement(sql);
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getRole());
            statement.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }

        // Reload the user from the database to fill in the real user_id
        // (MySQL generates it with AUTO_INCREMENT).
        User savedUser = login(user.getEmail(), user.getPassword());
        if (savedUser != null) {
            return savedUser;
        }
        return user;
    }

    // Helper used by register to reject duplicate emails
    public boolean emailExists(String email) {        boolean exists = false;
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT user_id FROM users WHERE email = ?";
            statement = connection.prepareStatement(sql);
            statement.setString(1, email);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                exists = true;
            }
        } catch (Exception e) {
            System.out.println("AuthController.emailExists error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, resultSet);
        }
        return exists;
    }

    // ---------- shared helpers used by the other controllers too ----------

    // UPDATE PROFILE: validates and saves name / email / password.
    // Returns a FRESH User object read back from the database.
    public User updateProfile(User user, String name, String email, String password)
            throws InvalidInputException {

        // Validate: all fields must be filled
        if (name == null || name.trim().equals("")) {
            throw new InvalidInputException("Name cannot be empty.");
        }
        if (email == null || email.trim().equals("")) {
            throw new InvalidInputException("Email cannot be empty.");
        }
        if (password == null || password.trim().equals("")) {
            throw new InvalidInputException("Password cannot be empty.");
        }
        if (!email.trim().contains("@")) {
            throw new InvalidInputException("Email must contain the @ symbol.");
        }

        // Check that the new email is not used by ANOTHER user
        if (!email.trim().equals(user.getEmail()) && emailExists(email.trim())) {
            throw new InvalidInputException("This email is already used by another user.");
        }

        // Copy the new values into the model, then update the row
        user.setName(name.trim());
        user.setEmail(email.trim());
        user.setPassword(password.trim());

        boolean success = updateUser(user);
        if (!success) {
            throw new InvalidInputException("Update failed. Is the database running?");
        }

        // Read the user back so the GUI shows fresh values
        return findUserById(user.getUserId());
    }

    // Load one active user by id (used to refresh the logged-in user's points)
    public User findUserById(int userId) {
        User user = null;
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM users WHERE user_id = ? AND is_deleted = 0";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, userId);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                user = readUser(resultSet);
            }
        } catch (Exception e) {
            System.out.println("AuthController.findUserById error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, resultSet);
        }
        return user;
    }

    // UPDATE user info (name, email, password)
    public boolean updateUser(User user) {
        boolean success = false;
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: update profile fields by user_id
            String sql = "UPDATE users SET name = ?, email = ?, password = ? WHERE user_id = ?";
            statement = connection.prepareStatement(sql);
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setInt(4, user.getUserId());
            statement.executeUpdate();
            success = true;
        } catch (Exception e) {
            System.out.println("AuthController.updateUser error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return success;
    }

    // SOFT DELETE account: UPDATE flag, never DELETE FROM
    public boolean softDeleteUser(int userId) {
        boolean success = false;
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: soft delete flag = 1 (row stays in the database)
            String sql = "UPDATE users SET is_deleted = 1 WHERE user_id = ?";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, userId);
            statement.executeUpdate();
            success = true;
        } catch (Exception e) {
            System.out.println("AuthController.softDeleteUser error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return success;
    }

    // ADD points (positive changeAmount) or SUBTRACT points (negative changeAmount)
    public boolean updateUserPoints(int userId, int changeAmount) {
        boolean success = false;
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: points_balance = points_balance + changeAmount
            String sql = "UPDATE users SET points_balance = points_balance + ? WHERE user_id = ?";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, changeAmount);
            statement.setInt(2, userId);
            statement.executeUpdate();
            success = true;
        } catch (Exception e) {
            System.out.println("AuthController.updateUserPoints error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return success;
    }

    // ADD money (positive changeAmount) or SUBTRACT money (negative changeAmount)
    // from the buyer's RM balance. Rounded to 2 decimals to avoid float drift.
    public boolean updateUserBalance(int userId, double changeAmount) {
        boolean success = false;
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: balance = ROUND(balance + changeAmount, 2)
            String sql = "UPDATE users SET balance = ROUND(balance + ?, 2) WHERE user_id = ?";
            statement = connection.prepareStatement(sql);
            statement.setDouble(1, changeAmount);
            statement.setInt(2, userId);
            statement.executeUpdate();
            success = true;
        } catch (Exception e) {
            System.out.println("AuthController.updateUserBalance error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return success;
    }

    // Helper: turns the current ResultSet row into a User object
    public User readUser(ResultSet resultSet) throws Exception {
        User user = new User();
        user.setUserId(resultSet.getInt("user_id"));
        user.setName(resultSet.getString("name"));
        user.setEmail(resultSet.getString("email"));
        user.setPassword(resultSet.getString("password"));
        user.setRole(resultSet.getString("role"));
        user.setPointsBalance(resultSet.getInt("points_balance"));
        user.setBalance(resultSet.getDouble("balance"));
        user.setIsDeleted(resultSet.getInt("is_deleted"));
        return user;
    }
}
