public class Passenger implements CsvConvertible {

    private String passengerId;
    private String fullName;
    private String passportNumber;
    private String email;
    private String phoneNumber;

    public Passenger(String passengerId, String fullName, String passportNumber,
                     String email, String phoneNumber) {
        this.passengerId = passengerId;
        this.fullName = fullName;
        this.passportNumber = passportNumber;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public String getFullName() {
        return fullName;
    }

    public boolean validateDetails() {
        return passengerId != null && !passengerId.isBlank()
                && fullName != null && !fullName.isBlank()
                && passportNumber != null && !passportNumber.isBlank()
                && email != null && email.contains("@")
                && phoneNumber != null && !phoneNumber.isBlank();
    }

    public void updateContactInfo(String email, String phone) {
        this.email = email;
        this.phoneNumber = phone;
    }

    @Override
    public String toCsv() {
        return CsvConvertible.clean(passengerId) + "," + CsvConvertible.clean(fullName) + ","
                + CsvConvertible.clean(passportNumber) + "," + CsvConvertible.clean(email) + ","
                + CsvConvertible.clean(phoneNumber);
    }
}
