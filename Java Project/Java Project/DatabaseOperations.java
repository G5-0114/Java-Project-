import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public class DatabaseOperations {
    private final ResidentDAO residentDAO = new ResidentDAO();
    private final MaintenanceRequestDAO maintenanceRequestDAO = new MaintenanceRequestDAO();

    public void addRecord(ModuleConfig module, String[] values) throws SQLException, ClassNotFoundException {
        if (isResidents(module)) {
            int id = residentDAO.add(new Resident(values[0], values[1], values[2]));
            System.out.println("Resident added with ID: " + id);
            return;
        }
        if (isMaintenanceRequests(module)) {
            int id = maintenanceRequestDAO.add(new MaintenanceRequest(
                Integer.parseInt(values[0]), values[1], values[2], values[3], values[4],
                values[5], values[6], values[7]
            ));
            System.out.println("Maintenance request added with ID: " + id);
            return;
        }
        addGenericRecord(module, values);
    }

    public void listRecords(ModuleConfig module) throws SQLException, ClassNotFoundException {
        CrudDAO<?> dao = typedDao(module);
        if (dao != null) printTypedRecords(dao.findAll());
        else listGenericRecords(module);
    }

    public void listMyRecords(ModuleConfig module, int residentId)
        throws SQLException, ClassNotFoundException {
        if (module.getOwnerColumn() == null) {
            System.out.println("This record type is not linked to an individual resident.");
            return;
        }

        String sql = "SELECT * FROM " + module.getTableName() + " WHERE " + module.getOwnerColumn()
            + " = ? ORDER BY " + module.getKeyFields()[0].getColumnName();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, residentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                int count = 0;
                while (resultSet.next()) {
                    count++;
                    printRow(resultSet);
                }
                System.out.println(count == 0 ? "No records found for your account." : count + " record(s) found.");
            }
        }
    }

    public void updateRecord(ModuleConfig module, String[] keyValues, String[] dataValues)
        throws SQLException, ClassNotFoundException {
        if (isResidents(module)) {
            boolean updated = residentDAO.update(Integer.parseInt(keyValues[0]),
                new Resident(dataValues[0], dataValues[1], dataValues[2]));
            printChangeResult(updated, "updated");
            return;
        }
        if (isMaintenanceRequests(module)) {
            boolean updated = maintenanceRequestDAO.update(Integer.parseInt(keyValues[0]),
                new MaintenanceRequest(Integer.parseInt(dataValues[0]), dataValues[1], dataValues[2],
                    dataValues[3], dataValues[4], dataValues[5], dataValues[6], dataValues[7]));
            printChangeResult(updated, "updated");
            return;
        }
        updateGenericRecord(module, keyValues, dataValues);
    }

    public void deleteRecord(ModuleConfig module, String[] keyValues)
        throws SQLException, ClassNotFoundException {
        CrudDAO<?> dao = typedDao(module);
        if (dao != null) printChangeResult(dao.deleteById(Integer.parseInt(keyValues[0])), "deleted");
        else deleteGenericRecord(module, keyValues);
    }

    public boolean isOwnedBy(ModuleConfig module, String[] keyValues, int residentId)
        throws SQLException, ClassNotFoundException {
        if (module.getOwnerColumn() == null) return true;

        StringBuilder sql = new StringBuilder("SELECT 1 FROM ").append(module.getTableName()).append(" WHERE ");
        appendConditions(sql, module.getKeyFields());
        sql.append(" AND ").append(module.getOwnerColumn()).append(" = ?");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int nextPosition = bindValues(statement, module.getKeyFields(), keyValues, 1);
            statement.setInt(nextPosition, residentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private CrudDAO<?> typedDao(ModuleConfig module) {
        if (isResidents(module)) return residentDAO;
        if (isMaintenanceRequests(module)) return maintenanceRequestDAO;
        return null;
    }

    private boolean isResidents(ModuleConfig module) {
        return "residents".equals(module.getTableName());
    }

    private boolean isMaintenanceRequests(ModuleConfig module) {
        return "maintenance_requests".equals(module.getTableName());
    }

    private void printTypedRecords(List<?> records) {
        if (records.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        records.stream().map(Object::toString).forEach(System.out::println);
        System.out.println(records.size() + " record(s) found.");
    }

    private void printChangeResult(boolean changed, String operation) {
        if (changed) System.out.println("1 record " + operation + ".");
        else System.out.println("No matching record was found.");
    }

    private void addGenericRecord(ModuleConfig module, String[] values)
        throws SQLException, ClassNotFoundException {
        ModuleField[] fields = module.getInsertFields();
        StringBuilder sql = new StringBuilder("INSERT INTO ").append(module.getTableName()).append(" (");
        appendColumnNames(sql, fields);
        sql.append(") VALUES (");
        appendPlaceholders(sql, fields.length);
        sql.append(')');

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindValues(statement, fields, values, 1);
            int rows = statement.executeUpdate();
            System.out.println(rows + " record added.");
        }
    }

    private void listGenericRecords(ModuleConfig module) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM " + module.getTableName() + " ORDER BY "
            + module.getKeyFields()[0].getColumnName();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            int count = 0;
            while (resultSet.next()) {
                count++;
                printRow(resultSet);
            }
            System.out.println(count == 0 ? "No records found." : count + " record(s) found.");
        }
    }

    private void updateGenericRecord(ModuleConfig module, String[] keyValues, String[] dataValues)
        throws SQLException, ClassNotFoundException {
        ModuleField[] fields = module.getDataFields();
        ModuleField[] keys = module.getKeyFields();
        StringBuilder sql = new StringBuilder("UPDATE ").append(module.getTableName()).append(" SET ");
        appendAssignments(sql, fields);
        sql.append(" WHERE ");
        appendConditions(sql, keys);

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int nextPosition = bindValues(statement, fields, dataValues, 1);
            bindValues(statement, keys, keyValues, nextPosition);
            printChangeResult(statement.executeUpdate() > 0, "updated");
        }
    }

    private void deleteGenericRecord(ModuleConfig module, String[] keyValues)
        throws SQLException, ClassNotFoundException {
        ModuleField[] keys = module.getKeyFields();
        StringBuilder sql = new StringBuilder("DELETE FROM ").append(module.getTableName()).append(" WHERE ");
        appendConditions(sql, keys);

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindValues(statement, keys, keyValues, 1);
            printChangeResult(statement.executeUpdate() > 0, "deleted");
        }
    }

    private void printRow(ResultSet resultSet) throws SQLException {
        ResultSetMetaData metadata = resultSet.getMetaData();
        int count = metadata.getColumnCount();
        String[] labels = new String[count];
        String[] values = new String[count];
        for (int column = 1; column <= count; column++) {
            labels[column - 1] = RecordFormatter.label(metadata.getColumnLabel(column));
            values[column - 1] = resultSet.getString(column);
        }
        System.out.println(RecordFormatter.format(labels, values));
    }

    private int bindValues(PreparedStatement statement, ModuleField[] fields, String[] values, int start)
        throws SQLException {
        int position = start;
        for (int index = 0; index < fields.length; index++) {
            ModuleField field = fields[index];
            String value = values[index];
            if (value == null || value.trim().isEmpty()) {
                statement.setNull(position, field.getJdbcType());
            } else if ("INTEGER".equals(field.getType())) {
                statement.setInt(position, Integer.parseInt(value));
            } else if ("DATETIME".equals(field.getType())) {
                statement.setTimestamp(position, Timestamp.valueOf(value));
            } else {
                statement.setString(position, value);
            }
            position++;
        }
        return position;
    }

    private void appendColumnNames(StringBuilder sql, ModuleField[] fields) {
        for (int index = 0; index < fields.length; index++) {
            if (index > 0) sql.append(", ");
            sql.append(fields[index].getColumnName());
        }
    }

    private void appendPlaceholders(StringBuilder sql, int count) {
        for (int index = 0; index < count; index++) {
            if (index > 0) sql.append(", ");
            sql.append('?');
        }
    }

    private void appendAssignments(StringBuilder sql, ModuleField[] fields) {
        for (int index = 0; index < fields.length; index++) {
            if (index > 0) sql.append(", ");
            sql.append(fields[index].getColumnName()).append(" = ?");
        }
    }

    private void appendConditions(StringBuilder sql, ModuleField[] keys) {
        for (int index = 0; index < keys.length; index++) {
            if (index > 0) sql.append(" AND ");
            sql.append(keys[index].getColumnName()).append(" = ?");
        }
    }
}
