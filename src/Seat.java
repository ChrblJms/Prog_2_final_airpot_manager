public class Seat {

    private int row;           // starts at 1
    private int column;        // 0 = A
    private String occupantId; // passenger id, null when free

    public Seat(int row, int column) {
        this.row = row;
        this.column = column;
        this.occupantId = null;
    }

    public int getRow() {
        return this.row;
    }

    public int getColumn() {
        return this.column;
    }

    public String getOccupantId() {
        return this.occupantId;
    }

    public String getLabel() {
        char letter = (char) ('A' + this.column);
        return this.row + "" + letter;
    }

    public boolean isFree() {
        return this.occupantId == null;
    }

    public void occupy(String passengerId) {
        this.occupantId = passengerId;
    }

    public void free() {
        this.occupantId = null;
    }
}
