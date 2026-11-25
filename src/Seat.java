public class Seat {

    private final int row;      // 1-based
    private final int column;   // 0 = A
    private String occupantId;  // passenger id, null when free

    public Seat(int row, int column) {
        this.row = row;
        this.column = column;
        this.occupantId = null;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public String getOccupantId() {
        return occupantId;
    }

    public String getLabel() {
        return row + String.valueOf((char) ('A' + column));
    }

    public boolean isFree() {
        return occupantId == null;
    }

    public void occupy(String passengerId) {
        this.occupantId = passengerId;
    }

    public void free() {
        this.occupantId = null;
    }
}
