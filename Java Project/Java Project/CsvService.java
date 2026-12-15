import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CsvService {
    private static final String HEADER = "title,description,category,priority,location";
    private static final String[] COLUMNS = HEADER.split(",");
    private static final String IMPORT_FILE = "sample_import.csv";
    private static final List<String> CATEGORIES = Arrays.asList("PLUMBING", "ELECTRICAL", "GENERAL");
    private static final List<String> PRIORITIES = Arrays.asList("LOW", "NORMAL", "HIGH", "URGENT");

    private final MaintenanceRequestDAO requestDAO = new MaintenanceRequestDAO();

    public void exportRequests(int residentId) throws IOException, SQLException, ClassNotFoundException {
        List<MaintenanceRequest> mine = requestDAO.findAll().stream()
            .filter(request -> request.getResidentId() == residentId)
            .collect(Collectors.toList());
        if (mine.isEmpty()) {
            System.out.println("You have no requests to export.");
            return;
        }
        String fileName = "requests_resident_" + residentId + ".csv";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(HEADER);
            writer.newLine();
            for (MaintenanceRequest request : mine) {
                writer.write(String.join(",", safe(request.getTitle()), safe(request.getDescription()),
                    request.getCategory(), request.getPriority(), safe(request.getLocation())));
                writer.newLine();
            }
        }
        System.out.println(mine.size() + " request(s) saved to " + new File(fileName).getAbsolutePath());
    }

    public void importRequests(int residentId) throws IOException, SQLException, ClassNotFoundException {
        File file = new File(IMPORT_FILE);
        if (!file.exists()) {
            System.out.println(IMPORT_FILE + " was not found. Place it in the folder the program is run from.");
            return;
        }
        Set<String> existing = requestDAO.findAll().stream()
            .filter(request -> request.getResidentId() == residentId)
            .map(this::duplicateKey)
            .collect(Collectors.toCollection(HashSet::new));
        int added = 0;
        int skipped = 0;
        int lineNumber = 1;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;
                try {
                    MaintenanceRequest request = parse(residentId, line);
                    if (existing.contains(duplicateKey(request))) throw new InvalidInputException("already exists");
                    requestDAO.add(request);
                    existing.add(duplicateKey(request));
                    added++;
                } catch (InvalidInputException | SQLException exception) {
                    skipped++;
                    System.out.println("Line " + lineNumber + " skipped (" + exception.getMessage() + "): " + line);
                }
            }
        }
        System.out.println(added + " request(s) imported, " + skipped + " skipped.");
    }

    private MaintenanceRequest parse(int residentId, String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != COLUMNS.length) {
            throw new InvalidInputException("expected " + COLUMNS.length + " columns, found " + parts.length);
        }
        for (int index = 0; index < parts.length; index++) {
            parts[index] = parts[index].trim();
            if (parts[index].isEmpty()) throw new InvalidInputException(COLUMNS[index] + " is empty");
        }
        String category = parts[2].toUpperCase();
        String priority = parts[3].toUpperCase();
        if (!CATEGORIES.contains(category)) throw new InvalidInputException("unknown category " + category);
        if (!PRIORITIES.contains(priority)) throw new InvalidInputException("unknown priority " + priority);
        return new MaintenanceRequest(residentId, parts[0], parts[1], category, priority, "OPEN", parts[4], null);
    }

    private String duplicateKey(MaintenanceRequest request) {
        return (request.getTitle() + "|" + request.getLocation()).toLowerCase();
    }

    private String safe(String value) {
        return value.replace(',', ';').replace('\r', ' ').replace('\n', ' ');
    }
}
