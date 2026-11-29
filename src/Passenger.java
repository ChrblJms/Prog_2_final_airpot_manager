public class Passenger implements CsvConvertible {

    private String passengerId;
    private String fullName;
    private String passportNo;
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
        return this.passengerId;
    }

    public String getFullName() {
        return this.fullName;
    }

    public String getPassportNo() {
        return this.passportNo;
    }

    public String getEmail() {
        return this.email;
    }

    public String getPhone() {
        return this.phone;
    }

    @Override
    public String toCsv() {
        return this.passengerId + "," + this.fullName + "," + this.passportNo + ","
                + this.email + "," + this.phone;
    }
}
