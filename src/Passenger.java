public class Passenger implements CsvConvertible {

    private final String passengerId;
    private final String fullName;
    private final String passportNo;
    private String email;
    private String phone;

    public Passenger(String passengerId, String fullName, String passportNo,
                     String email, String phone) {
        this.passengerId = passengerId;
        this.fullName = fullName;
        this.passportNo = passportNo;
        this.email = email;
        this.phone = phone;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPassportNo() {
        return passportNo;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toCsv() {
        return passengerId + "," + fullName + "," + passportNo + "," + email + "," + phone;
    }
}
