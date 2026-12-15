import java.sql.Timestamp;

public class Resident {
    private final int residentId;
    private final String fullName;
    private final String houseNumber;
    private final String phone;
    private final Timestamp createdAt;

    public Resident(int residentId, String fullName, String houseNumber, String phone,
                    Timestamp createdAt) {
        this.residentId = residentId;
        this.fullName = fullName;
        this.houseNumber = houseNumber;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    public Resident(String fullName, String houseNumber, String phone) {
        this(0, fullName, houseNumber, phone, null);
    }

    public int getResidentId() { return residentId; }
    public String getFullName() { return fullName; }
    public String getHouseNumber() { return houseNumber; }
    public String getPhone() { return phone; }
    public Timestamp getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return RecordFormatter.format(
            new String[] {"Resident ID", "Full name", "House number", "Phone", "Created at"},
            new String[] {String.valueOf(residentId), fullName, houseNumber, phone, RecordFormatter.time(createdAt)});
    }
}
