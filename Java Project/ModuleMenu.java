import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Scanner;

public class ModuleMenu {
    private static final DateTimeFormatter DATE_TIME_FORMAT =
        DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner;
    private final DatabaseOperations databaseOperations;
    private final UserAccount currentUser;

    public ModuleMenu(Scanner scanner, UserAccount currentUser) {
        this.scanner = scanner;
        this.databaseOperations = new DatabaseOperations();
        this.currentUser = currentUser;
    }

    public void run(String groupName, ModuleConfig[] modules) {
        while (true) {
            ModuleConfig module = chooseModule(groupName, modules);
            if (module == null) return;
            runOperations(module);
            if (modules.length == 1) return;
        }
    }

    private ModuleConfig chooseModule(String groupName, ModuleConfig[] modules) {
        if (modules.length == 1) return modules[0];
        System.out.println("\n" + groupName);
        for (int index = 0; index < modules.length; index++) {
            System.out.println((index + 1) + ". " + modules[index].getLabel());
        }
        System.out.println("0. Back");
        int choice = readChoice("Choose a record type: ", 0, modules.length);
        return choice == 0 ? null : modules[choice - 1];
    }

    private void runOperations(ModuleConfig module) {
        while (true) {
            System.out.println("\n" + module.getLabel());
            System.out.println("1. Add");
            System.out.println("2. View all");
            System.out.println("3. Update");
            System.out.println("4. Delete");
            System.out.println("5. View my records");
            System.out.println("0. Back");
            int choice = readChoice("Choose an operation: ", 0, 5);
            if (choice == 0) return;

            try {
                if (choice == 1) addRecord(module);
                else if (choice == 2 && !isPrivate(module)) databaseOperations.listRecords(module);
                else if (choice == 3) updateRecord(module);
                else if (choice == 4) deleteRecord(module);
                else {
                    if (choice == 2) System.out.println("These records are private, so only yours are shown.");
                    databaseOperations.listMyRecords(module, currentUser.getResidentId());
                }
            } catch (FormCancelledException exception) {
                System.out.println("Operation cancelled.");
            } catch (SQLException exception) {
                System.out.println(describe(exception));
            } catch (ClassNotFoundException exception) {
                System.out.println("Database operation failed: " + exception.getMessage());
            } catch (IllegalArgumentException exception) {
                System.out.println("The value is invalid: " + exception.getMessage());
            }
        }
    }

    private String describe(SQLException exception) {
        switch (exception.getErrorCode()) {
            case 1062: return "That value is already in use, and it must be unique (for example a house or phone number).";
            case 1452: return "An ID you entered does not exist (check the event, poll, provider, pet or resident ID).";
            case 1451: return "This record is still used by other records, so it cannot be changed or removed.";
            default: return "Database operation failed: " + exception.getMessage();
        }
    }

    private void addRecord(ModuleConfig module) throws SQLException, ClassNotFoundException {
        String[] values = readValues(module.getInsertFields(), module);
        if (values == null) return;
        databaseOperations.addRecord(module, values);
    }

    private void updateRecord(ModuleConfig module) throws SQLException, ClassNotFoundException {
        while (true) {
            System.out.println("Enter the record key to update.");
            String[] keyValues = readValues(module.getKeyFields(), module);
            if (keyValues == null) return;
            if (!ownsRecord(module, keyValues)) continue;

            System.out.println("Enter the replacement values.");
            String[] dataValues = readValues(module.getDataFields(), module);
            if (dataValues == null) continue;
            databaseOperations.updateRecord(module, keyValues, dataValues);
                return;
        }
    }

    private void deleteRecord(ModuleConfig module) throws SQLException, ClassNotFoundException {
        if ("residents".equals(module.getTableName())) {
            System.out.println("Resident records are linked to logins, so they cannot be deleted here.");
            return;
        }
        System.out.println("Enter the record key to delete.");
        String[] keyValues = readValues(module.getKeyFields(), module);
        if (keyValues == null || !ownsRecord(module, keyValues)) return;
        databaseOperations.deleteRecord(module, keyValues);
    }

    private boolean ownsRecord(ModuleConfig module, String[] keyValues)
        throws SQLException, ClassNotFoundException {
        boolean owns = databaseOperations.isOwnedBy(module, keyValues, currentUser.getResidentId());
        if (!owns) System.out.println("No record with that key belongs to you.");
        return owns;
    }

    private boolean isPrivate(ModuleConfig module) {
        return "visitors".equals(module.getTableName()) || "deliveries".equals(module.getTableName());
    }

    private boolean isOwnerField(ModuleField field, ModuleConfig module) {
        return field.getColumnName().equals(module.getOwnerColumn());
    }

    private String[] readValues(ModuleField[] fields, ModuleConfig module) {
        String[] values = new String[fields.length];
        int index = 0;
        while (index < fields.length) {
            ModuleField field = fields[index];
            if (isOwnerField(field, module)) {
                values[index] = String.valueOf(currentUser.getResidentId());
                System.out.println(field.getLabel() + ": " + values[index] + " (your logged-in account)");
                index++;
                continue;
            }

            String input = prompt(field.getLabel() + optionalMessage(field) + " [B = back, C = cancel]: ");
            if (input.equalsIgnoreCase("B")) {
                int previous = previousEditableIndex(fields, module, index);
                if (previous < 0) return null;
                index = previous;
                continue;
            }

            String error = checkValue(field, input);
            if (error != null) System.out.println(error);
            else values[index++] = clean(field, input);
        }
        return confirmOrEdit(fields, values, module);
    }

    private String[] confirmOrEdit(ModuleField[] fields, String[] values, ModuleConfig module) {
        while (true) {
            System.out.println("\nCheck the entered values:");
            for (int index = 0; index < fields.length; index++) {
                String automatic = isOwnerField(fields[index], module) ? " (automatic)" : "";
                System.out.println((index + 1) + ". " + fields[index].getLabel() + ": "
                    + printableValue(values[index]) + automatic);
            }
            String choice = prompt("Press Enter to confirm, enter a field number to edit, or C to cancel: ");
            if (choice.isEmpty()) return values;
            try {
                int editIndex = Integer.parseInt(choice) - 1;
                if (editIndex < 0 || editIndex >= fields.length) {
                    System.out.println("Choose a field number shown above.");
                } else if (isOwnerField(fields[editIndex], module)) {
                    System.out.println("The logged-in account field is filled automatically.");
                } else {
                    values[editIndex] = readReplacementValue(fields[editIndex]);
                }
            } catch (NumberFormatException exception) {
                System.out.println("Enter a field number, press Enter, or type C.");
            }
        }
    }

    private String readReplacementValue(ModuleField field) {
        while (true) {
            String input = prompt("New " + field.getLabel() + optionalMessage(field) + ": ");
            String error = checkValue(field, input);
            if (error == null) return clean(field, input);
            System.out.println(error);
        }
    }

    private String prompt(String message) {
        System.out.print(message);
        if (!scanner.hasNextLine()) throw new FormCancelledException();
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase("C")) throw new FormCancelledException();
        return input;
    }

    private String checkValue(ModuleField field, String value) {
        if (value.isEmpty()) return field.isNullable() ? null : "This value is required.";
        if (field.getChoices() != null) {
            for (String choice : field.getChoices()) {
                if (choice.equalsIgnoreCase(value)) return null;
            }
            return "Choose one of: " + String.join(", ", field.getChoices());
        }
        try {
            if ("INTEGER".equals(field.getType())) Integer.parseInt(value);
            if ("DECIMAL".equals(field.getType()) && Double.parseDouble(value) < 0) {
                return "The value cannot be negative.";
            }
            if ("DATETIME".equals(field.getType())) LocalDateTime.parse(normalizeDateTime(value), DATE_TIME_FORMAT);
        } catch (IllegalArgumentException | DateTimeException exception) {
            return "DATETIME".equals(field.getType())
                ? "Use the format YYYY-MM-DD HH:MM:SS." : "Enter a valid number.";
        }
        if ("MOBILE".equals(field.getType()) && !value.matches("\\d{10}")) return "Enter exactly 10 digits.";
        return null;
    }

    private String clean(ModuleField field, String value) {
        if (value.isEmpty()) return null;
        if ("DATETIME".equals(field.getType())) return normalizeDateTime(value);
        return field.getChoices() == null ? value : value.toUpperCase();
    }

    private String normalizeDateTime(String value) {
        if (value.matches("\\d{4}-\\d{2}-\\d{2}")) return value + " 00:00:00";
        if (value.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}")) return value + ":00";
        return value;
    }

    private String optionalMessage(ModuleField field) {
        return field.isNullable() ? " (leave blank for none)" : "";
    }

    private int previousEditableIndex(ModuleField[] fields, ModuleConfig module, int fromIndex) {
        for (int index = fromIndex - 1; index >= 0; index--) {
            if (!isOwnerField(fields[index], module)) return index;
        }
        return -1;
    }

    private String printableValue(String value) {
        return value == null ? "(none)" : value;
    }

    private int readChoice(String prompt, int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) return 0;
            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= minimum && choice <= maximum) return choice;
            } catch (NumberFormatException exception) {
            }
            System.out.println("Enter a number from " + minimum + " to " + maximum + ".");
        }
    }

    private static class FormCancelledException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private FormCancelledException() {
            super("Operation cancelled.");
        }
    }
}
