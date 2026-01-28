package com.example.telegram;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import javax.sql.DataSource;

public class UserProfileStore {
    private final DataSource dataSource;

    public UserProfileStore(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void ensureTables() {
        String sql = "CREATE TABLE IF NOT EXISTS bot_users ("
            + "chat_id BIGINT PRIMARY KEY,"
            + "name TEXT NULL,"
            + "phone TEXT NULL,"
            + "created_at TIMESTAMPTZ DEFAULT now(),"
            + "updated_at TIMESTAMPTZ DEFAULT now()"
            + ")";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.execute();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize bot_users table", e);
        }
    }

    public UserProfile getOrCreate(long chatId) {
        return find(chatId).orElseGet(() -> insertEmpty(chatId));
    }

    public Optional<UserProfile> find(long chatId) {
        String sql = "SELECT chat_id, name, phone FROM bot_users WHERE chat_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, chatId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(new UserProfile(
                        resultSet.getLong("chat_id"),
                        resultSet.getString("name"),
                        resultSet.getString("phone")
                    ));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to read user profile", e);
        }
    }

    public void saveName(long chatId, String name) {
        String sql = "UPDATE bot_users SET name = ?, updated_at = now() WHERE chat_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setLong(2, chatId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save user name", e);
        }
    }

    public void savePhone(long chatId, String phone) {
        String sql = "UPDATE bot_users SET phone = ?, updated_at = now() WHERE chat_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, phone);
            statement.setLong(2, chatId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save user phone", e);
        }
    }

    private UserProfile insertEmpty(long chatId) {
        String sql = "INSERT INTO bot_users (chat_id) VALUES (?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, chatId);
            statement.executeUpdate();
            return new UserProfile(chatId, null, null);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to create user profile", e);
        }
    }
}
