import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceRequestDAO implements CrudDAO<MaintenanceRequest> {
    @Override
    public int add(MaintenanceRequest request) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO maintenance_requests "
            + "(resident_id, title, description, category, priority, status, location, assigned_team) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindRequest(statement, request);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public List<MaintenanceRequest> findAll() throws SQLException, ClassNotFoundException {
        String sql = "SELECT request_id, resident_id, title, description, category, priority, status, "
            + "location, assigned_team, created_at FROM maintenance_requests ORDER BY request_id";
        List<MaintenanceRequest> requests = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) requests.add(mapRequest(resultSet));
        }
        return requests;
    }

    @Override
    public boolean update(int requestId, MaintenanceRequest request) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE maintenance_requests SET resident_id = ?, title = ?, description = ?, "
            + "category = ?, priority = ?, status = ?, location = ?, assigned_team = ? WHERE request_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindRequest(statement, request);
            statement.setInt(9, requestId);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(int requestId) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM maintenance_requests WHERE request_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, requestId);
            return statement.executeUpdate() > 0;
        }
    }

    private void bindRequest(PreparedStatement statement, MaintenanceRequest request) throws SQLException {
        statement.setInt(1, request.getResidentId());
        statement.setString(2, request.getTitle());
        statement.setString(3, request.getDescription());
        statement.setString(4, request.getCategory());
        statement.setString(5, request.getPriority());
        statement.setString(6, request.getStatus());
        statement.setString(7, request.getLocation());
        statement.setString(8, request.getAssignedTeam());
    }

    private MaintenanceRequest mapRequest(ResultSet resultSet) throws SQLException {
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        return new MaintenanceRequest(
            resultSet.getInt("request_id"),
            resultSet.getInt("resident_id"),
            resultSet.getString("title"),
            resultSet.getString("description"),
            resultSet.getString("category"),
            resultSet.getString("priority"),
            resultSet.getString("status"),
            resultSet.getString("location"),
            resultSet.getString("assigned_team"),
            createdAt
        );
    }
}
