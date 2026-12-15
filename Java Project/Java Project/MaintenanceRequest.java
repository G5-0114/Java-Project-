import java.sql.Timestamp;

public class MaintenanceRequest implements Comparable<MaintenanceRequest> {
    private final int requestId;
    private final int residentId;
    private final String title;
    private final String description;
    private final String category;
    private final String priority;
    private final String status;
    private final String location;
    private final String assignedTeam;
    private final Timestamp createdAt;

    public MaintenanceRequest(int requestId, int residentId, String title, String description, String category,
                              String priority, String status, String location,
                              String assignedTeam, Timestamp createdAt) {
        this.requestId = requestId;
        this.residentId = residentId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = status;
        this.location = location;
        this.assignedTeam = assignedTeam;
        this.createdAt = createdAt;
    }

    public MaintenanceRequest(int residentId, String title, String description, String category,
                              String priority, String status, String location, String assignedTeam) {
        this(0, residentId, title, description, category, priority, status, location, assignedTeam, null);
    }

    public int getRequestId() { return requestId; }
    public int getResidentId() { return residentId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public String getLocation() { return location; }
    public String getAssignedTeam() { return assignedTeam; }
    public Timestamp getCreatedAt() { return createdAt; }

    @Override
    public int compareTo(MaintenanceRequest other) {
        int byPriority = Integer.compare(other.priorityRank(), priorityRank());
        return byPriority != 0 ? byPriority : Integer.compare(requestId, other.requestId);
    }

    private int priorityRank() {
        if ("URGENT".equals(priority)) return 3;
        if ("HIGH".equals(priority)) return 2;
        if ("NORMAL".equals(priority)) return 1;
        return 0;
    }

    @Override
    public String toString() {
        return RecordFormatter.format(
            new String[] {"Request ID", "Resident ID", "Title", "Description", "Category", "Priority",
                "Status", "Location", "Assigned team", "Created at"},
            new String[] {String.valueOf(requestId), String.valueOf(residentId), title, description, category,
                priority, status, location, assignedTeam, RecordFormatter.time(createdAt)});
    }
}
