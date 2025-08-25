package ro.mpp2025.persistance.repository.jdbc;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.domain.SoftUser;
import ro.mpp2025.persistance.repository.ISoftUserRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class SoftUserDBRepository implements ISoftUserRepository {
    private final JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger(SoftUserDBRepository.class);

    public SoftUserDBRepository(Properties props) {
        logger.info("Initializing SoftUserDatabaseRepository with properties: {}", props);
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public SoftUser findOne(Long id) {
        logger.traceEntry("Finding user with ID {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement("SELECT * FROM soft_users WHERE id = ?")) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                SoftUser user = new SoftUser(rs.getString("username"), rs.getString("password"));
                user.setId(rs.getLong("id"));
                return user;
            }
        } catch (SQLException e) {
            logger.error("Error finding user", e);
        }
        return null;
    }

    @Override
    public Iterable<SoftUser> findAll() {
        logger.traceEntry("Finding all users");
        List<SoftUser> users = new ArrayList<>();
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement("SELECT * FROM soft_users"); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                SoftUser user = new SoftUser(rs.getString("username"), rs.getString("password"));
                user.setId(rs.getLong("id"));
                users.add(user);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving users", e);
        }
        return users;
    }

    @Override
    public boolean save(SoftUser user) {
        logger.traceEntry("Saving user {}", user);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement("INSERT INTO soft_users (username, password) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) return false;

            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                user.setId(generatedKeys.getLong(1));
            }
            return true;
        } catch (SQLException e) {
            logger.error("Error saving user", e);
        }
        return false;
    }

    @Override
    public boolean delete(Long id) {
        logger.traceEntry("Deleting user with id {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement("DELETE FROM soft_users WHERE id = ?")) {
            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error deleting user", e);
        }
        return false;
    }

    @Override
    public boolean update(SoftUser user) {
        logger.traceEntry("Updating user {}", user);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement("UPDATE soft_users SET username = ?, password = ? WHERE id = ?")) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setLong(3, user.getId());
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error updating user", e);
        }
        return false;
    }

    @Override
    public SoftUser findByUsernameAndPassword(String username, String password) {
        logger.traceEntry("Finding user by username {} and password", username);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement("SELECT * FROM soft_users WHERE username = ? AND password = ?")) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                SoftUser user = new SoftUser(rs.getString("username"), rs.getString("password"));
                user.setId(rs.getLong("id"));
                return user;
            }
        } catch (SQLException e) {
            logger.error("Error finding user by username and password", e);
        }
        return null;
    }
}
