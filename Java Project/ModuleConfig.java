public class ModuleConfig {
    private final String label;
    private final String tableName;
    private final ModuleField[] keyFields;
    private final ModuleField[] dataFields;

    private final String ownerColumn;

    public ModuleConfig(String label, String tableName, ModuleField[] keyFields, ModuleField[] dataFields) {
        this(label, tableName, keyFields, dataFields, null);
    }

    public ModuleConfig(String label, String tableName, ModuleField[] keyFields,
                        ModuleField[] dataFields, String ownerColumn) {
        this.label = label;
        this.tableName = tableName;
        this.keyFields = keyFields;
        this.dataFields = dataFields;
        this.ownerColumn = ownerColumn;
    }

    public String getLabel() { return label; }
    public String getTableName() { return tableName; }
    public ModuleField[] getKeyFields() { return keyFields; }
    public ModuleField[] getDataFields() { return dataFields; }
    public String getOwnerColumn() { return ownerColumn; }

    public ModuleField[] getInsertFields() {
        int insertKeyCount = 0;
        for (ModuleField field : keyFields) {
            if (!field.isGenerated()) insertKeyCount++;
        }
        ModuleField[] fields = new ModuleField[insertKeyCount + dataFields.length];
        int position = 0;
        for (ModuleField field : keyFields) {
            if (!field.isGenerated()) fields[position++] = field;
        }
        for (ModuleField field : dataFields) fields[position++] = field;
        return fields;
    }
}
