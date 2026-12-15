import java.sql.SQLException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.TreeMap;

public class ReportService {
    private static final String[] STATUSES = {"OPEN", "ASSIGNED", "IN_PROGRESS", "COMPLETED"};
    private static final String[] PRIORITIES = {"LOW", "NORMAL", "HIGH", "URGENT"};

    private final MaintenanceRequestDAO requestDAO = new MaintenanceRequestDAO();

    public void printPendingByUrgency() throws SQLException, ClassNotFoundException {
        Queue<MaintenanceRequest> queue = new PriorityQueue<>();
        requestDAO.findAll().stream()
            .filter(request -> !"COMPLETED".equals(request.getStatus()))
            .forEach(queue::add);
        if (queue.isEmpty()) System.out.println("No pending requests.");
        while (!queue.isEmpty()) System.out.println(queue.poll());
    }

    public void printSummaryTable() throws SQLException, ClassNotFoundException {
        int[][] counts = new int[STATUSES.length][PRIORITIES.length];
        for (MaintenanceRequest request : requestDAO.findAll()) {
            int row = Arrays.asList(STATUSES).indexOf(request.getStatus());
            int column = Arrays.asList(PRIORITIES).indexOf(request.getPriority());
            if (row >= 0 && column >= 0) counts[row][column]++;
        }

        StringBuilder table = new StringBuilder(String.format("%-12s", "STATUS"));
        for (String priority : PRIORITIES) table.append(String.format("%8s", priority));
        for (int row = 0; row < STATUSES.length; row++) {
            table.append('\n').append(String.format("%-12s", STATUSES[row]));
            for (int count : counts[row]) table.append(String.format("%8d", count));
        }
        System.out.println(table);
    }

    public void printLatestAndCategories() throws SQLException, ClassNotFoundException {
        List<MaintenanceRequest> requests = requestDAO.findAll();
        System.out.println("Latest 5 requests:");
        requests.stream()
            .sorted(Comparator.comparingInt(MaintenanceRequest::getRequestId).reversed())
            .limit(5)
            .forEach(System.out::println);

        Map<String, Integer> byCategory = new TreeMap<>();
        for (MaintenanceRequest request : requests) byCategory.merge(request.getCategory(), 1, Integer::sum);
        System.out.println("Requests per category: " + byCategory);
    }
}
