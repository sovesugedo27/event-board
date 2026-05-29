package eventboard.repository;

import eventboard.model.Event;
import eventboard.model.EventSummary;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EventRepository {
    Event save(Event event);

    Optional<Event> findById(long id);

    List<EventSummary> findUpcomingWithStats(LocalDate today);
}
