import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ResidentDAO implements CrudDAO<Resident> {
    @Override
    public int add(Resident resident) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO residents (full_name, house_number, phone) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, resident.getFullName());
            statement.setString(2, resident.getHouseNumber());
            statement.setString(3, resident.getPhone());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public List<Resident> findAll() throws SQLException, ClassNotFoundException {
        String sql = "SELECT resident_id, full_name, house_number, phone, created_at "
            + "FROM residents ORDER BY resident_id";
        List<Resident> residents = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) residents.add(mapResident(resultSet));
        }
        return residents;
    }

    @Override
    public boolean update(int residentId, Resident resident) throws SQLException, ClassNotFoundException {
        String residentSql = "UPDATE residents SET full_name = ?, house_number = ?, phone = ? "
            + "WHERE resident_id = ?";

        String accountSql = "UPDATE user_accounts SET mobile = ? WHERE resident_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement residentStatement = connection.prepareStatement(residentSql);
             PreparedStatement accountStatement = connection.prepareStatement(accountSql)) {
            connection.setAutoCommit(false);
            try {
                residentStatement.setString(1, resident.getFullName());
                residentStatement.setString(2, resident.getHouseNumber());
                residentStatement.setString(3, resident.getPhone());
                residentStatement.setInt(4, residentId);
                boolean updated = residentStatement.executeUpdate() > 0;

                accountStatement.setString(1, resident.getPhone());
                accountStatement.setInt(2, residentId);
                accountStatement.executeUpdate();
                connection.commit();
                return updated;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    @Override
    public boolean deleteById(int residentId) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM residents WHERE resident_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, residentId);
            return statement.executeUpdate() > 0;
        }
    }

    private Resident mapResident(ResultSet resultSet) throws SQLException {
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        return new Resident(
            resultSet.getInt("resident_id"),
            resultSet.getString("full_name"),
            resultSet.getString("house_number"),
            resultSet.getString("phone"),
            createdAt
        );
    }
}
