package eventboard.model;

public class EventSummary {
    private final Event event;
    private final int count;
    private final int free;

    public EventSummary(Event event, int count, int free) {
        this.event = event;
        this.count = count;
        this.free = free;
    }

    public Event getEvent() {
        return event;
    }

    public int getCount() {
        return count;
    }

    public int getFree() {
        return free;
    }
}
