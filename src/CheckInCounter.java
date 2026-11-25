/** Counters are fixed objects created at startup and are not saved to CSV. */
public class CheckInCounter {

    private final String counterId;
    private boolean open;

    public CheckInCounter(String counterId) {
        this.counterId = counterId;
        this.open = false;
    }

    public String getCounterId() {
        return counterId;
    }

    public boolean isOpen() {
        return open;
    }

    public void open() {
        this.open = true;
    }

    public void close() {
        this.open = false;
    }
}
