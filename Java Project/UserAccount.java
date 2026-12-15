public class UserAccount {
    private final int residentId;
    private final String fullName;
    private final String houseNumber;
    private final String mobile;

    public UserAccount(int residentId, String fullName, String houseNumber, String mobile) {
        this.residentId = residentId;
        this.fullName = fullName;
        this.houseNumber = houseNumber;
        this.mobile = mobile;
    }

    public int getResidentId() { return residentId; }
    public String getFullName() { return fullName; }
    public String getHouseNumber() { return houseNumber; }
    public String getMobile() { return mobile; }
}
