import java.sql.Types;

public class ModuleField {
    private final String columnName;
    private final String label;
    private final String type;
    private final boolean nullable;
    private final boolean generated;
    private final String[] choices;

    public ModuleField(String columnName, String label, String type, boolean nullable) {
        this(columnName, label, type, nullable, false);
    }

    public ModuleField(String columnName, String label, String type, boolean nullable, boolean generated) {
        this(columnName, label, type, nullable, generated, null);
    }

    public ModuleField(String columnName, String label, String type, boolean nullable, boolean generated,
                       String[] choices) {
        this.columnName = columnName;
        this.label = label;
        this.type = type;
        this.nullable = nullable;
        this.generated = generated;
        this.choices = choices;
    }

    public String getColumnName() { return columnName; }
    public String getLabel() { return label; }
    public String getType() { return type; }
    public boolean isNullable() { return nullable; }
    public boolean isGenerated() { return generated; }
    public String[] getChoices() { return choices; }

    public int getJdbcType() {
        if ("INTEGER".equals(type)) return Types.INTEGER;
        if ("DECIMAL".equals(type)) return Types.DECIMAL;
        if ("DATETIME".equals(type)) return Types.TIMESTAMP;
        return Types.VARCHAR;
    }
}
