import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AccountDAO {
    public UserAccount register(String fullName, String houseNumber, String mobile, String password)
        throws SQLException, ClassNotFoundException {
        validateRegistration(fullName, houseNumber, mobile, password);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (accountExists(connection, mobile)) {
                    throw new InvalidInputException("An account already exists for this mobile number.");
                }

                int residentId = findResidentIdByPhone(connection, mobile);
                if (residentId == 0) {
                    residentId = addResident(connection, fullName, houseNumber, mobile);
                } else if (!residentDetailsMatch(connection, residentId, fullName, houseNumber)) {
                    throw new InvalidInputException(
                        "This mobile number is already registered with different resident details.");
                }

                String sql = "INSERT INTO user_accounts (resident_id, mobile, password_hash) VALUES (?, ?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, residentId);
                    statement.setString(2, mobile);
                    statement.setString(3, hashPassword(password));
                    statement.executeUpdate();
                }
                connection.commit();
                return findByResidentId(connection, residentId);
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public UserAccount login(String mobile, String password) throws SQLException, ClassNotFoundException {
        if (!isValidMobile(mobile)) {
            throw new InvalidInputException("Mobile number must contain exactly 10 digits.");
        }
        if (password == null || password.isEmpty()) {
            throw new InvalidInputException("Password cannot be empty.");
        }

        String sql = "SELECT r.resident_id, r.full_name, r.house_number, a.mobile "
            + "FROM user_accounts a JOIN residents r ON r.resident_id = a.resident_id "
            + "WHERE a.mobile = ? AND a.password_hash = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, mobile);
            statement.setString(2, hashPassword(password));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) return null;
                UserAccount account = mapAccount(resultSet);
                updateLastLogin(connection, mobile);
                return account;
            }
        }
    }

    private void validateRegistration(String fullName, String houseNumber, String mobile, String password) {
        if (fullName == null || fullName.trim().length() < 2) {
            throw new InvalidInputException("Name must have at least 2 characters.");
        }
        if (houseNumber == null || houseNumber.trim().isEmpty()) {
            throw new InvalidInputException("House number is required.");
        }
        if (!isValidMobile(mobile)) {
            throw new InvalidInputException("Mobile number must contain exactly 10 digits.");
        }
        if (password == null || password.length() < 4) {
            throw new InvalidInputException("Password must have at least 4 characters.");
        }
    }

    private boolean accountExists(Connection connection, String mobile) throws SQLException {
        String sql = "SELECT 1 FROM user_accounts WHERE mobile = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, mobile);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private int findResidentIdByPhone(Connection connection, String mobile) throws SQLException {
        String sql = "SELECT resident_id FROM residents WHERE phone = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, mobile);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("resident_id") : 0;
            }
        }
    }

    private boolean residentDetailsMatch(Connection connection, int residentId, String fullName,
                                         String houseNumber) throws SQLException {
        String sql = "SELECT 1 FROM residents WHERE resident_id = ? AND full_name = ? AND house_number = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, residentId);
            statement.setString(2, fullName.trim());
            statement.setString(3, houseNumber.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private int addResident(Connection connection, String fullName, String houseNumber, String mobile)
        throws SQLException {
        String sql = "INSERT INTO residents (full_name, house_number, phone) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, fullName.trim());
            statement.setString(2, houseNumber.trim());
            statement.setString(3, mobile);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Could not create resident account.");
    }

    private UserAccount findByResidentId(Connection connection, int residentId) throws SQLException {
        String sql = "SELECT r.resident_id, r.full_name, r.house_number, a.mobile "
            + "FROM residents r JOIN user_accounts a ON a.resident_id = r.resident_id "
            + "WHERE r.resident_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, residentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapAccount(resultSet);
            }
        }
        throw new SQLException("Account could not be loaded after registration.");
    }

    private void updateLastLogin(Connection connection, String mobile) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
            "UPDATE user_accounts SET last_login_at = CURRENT_TIMESTAMP WHERE mobile = ?")) {
            statement.setString(1, mobile);
            statement.executeUpdate();
        }
    }

    private UserAccount mapAccount(ResultSet resultSet) throws SQLException {
        return new UserAccount(resultSet.getInt("resident_id"), resultSet.getString("full_name"),
            resultSet.getString("house_number"), resultSet.getString("mobile"));
    }

    private boolean isValidMobile(String mobile) {
        return mobile != null && mobile.matches("\\d{10}");
    }

    private String hashPassword(String password) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                .digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hash = new StringBuilder();
            for (byte value : bytes) hash.append(String.format("%02x", value));
            return hash.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }
}
