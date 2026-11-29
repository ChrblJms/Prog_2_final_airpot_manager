// Counters are created at startup and are not saved to CSV
public class CheckInCounter {

    private String counterId;
    private boolean open;

    public CheckInCounter(String counterId) {
        this.counterId = counterId;
        this.open = false;
    }

    public String getCounterId() {
        return this.counterId;
    }

    public boolean isOpen() {
        return this.open;
    }

    public void open() {
        this.open = true;
    }

    public void close() {
        this.open = false;
    }
}
