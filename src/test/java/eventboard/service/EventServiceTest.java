package eventboard.service;

import eventboard.model.Event;
import eventboard.model.EventSummary;
import eventboard.model.Participant;
import eventboard.repository.EventRepository;
import eventboard.repository.ParticipantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EventServiceTest {
    private FakeEventRepo eventRepo;
    private FakePartRepo partRepo;
    private EventService service;

    @BeforeEach
    void setUp() {
        eventRepo = new FakeEventRepo();
        partRepo = new FakePartRepo();
        service = new EventService(eventRepo, partRepo);
    }

    @Test
    void registerParticipantSavesStudentWhenSeatsAreAvailable() {
        eventRepo.event = new Event(1L, "Java Basics", LocalDate.now().plusDays(1), 2);

        Participant part = service.registerParticipant(1L, "Ivan", "ivan@example.com");

        assertEquals(1L, part.getEventId());
        assertEquals("Ivan", part.getStudentName());
        assertEquals(1, partRepo.list.size());
    }

    @Test
    void registerParticipantThrowsExceptionWhenNoSeatsAreAvailable() {
        eventRepo.event = new Event(1L, "Java Basics", LocalDate.now().plusDays(1), 1);
        partRepo.list.add(new Participant(1L, 1L, "Olena", "olena@example.com"));

        assertThrows(IllegalStateException.class,
                () -> service.registerParticipant(1L, "Ivan", "ivan@example.com"));
    }

    @Test
    void createEventRejectsPastDate() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createEvent("Old event", LocalDate.now().minusDays(1), 10));
    }

    private static class FakeEventRepo implements EventRepository {
        private Event event;

        @Override
        public Event save(Event event) {
            event.setId(1L);
            this.event = event;
            return event;
        }

        @Override
        public Optional<Event> findById(long id) {
            if (event != null && event.getId() == id) {
                return Optional.of(event);
            }
            return Optional.empty();
        }

        @Override
        public List<EventSummary> findUpcomingWithStats(LocalDate today) {
            List<EventSummary> result = new ArrayList<>();
            if (event != null && !event.getEventDate().isBefore(today)) {
                result.add(new EventSummary(event, 0, event.getMaxSeats()));
            }
            return result;
        }
    }

    private static class FakePartRepo implements ParticipantRepository {
        private final List<Participant> list = new ArrayList<>();

        @Override
        public Participant save(Participant part) {
            part.setId((long) list.size() + 1);
            list.add(part);
            return part;
        }

        @Override
        public List<Participant> findByEventId(long eventId) {
            List<Participant> result = new ArrayList<>();
            for (Participant part : list) {
                if (part.getEventId() == eventId) {
                    result.add(part);
                }
            }
            return result;
        }

        @Override
        public int countByEventId(long eventId) {
            int count = 0;
            for (Participant part : list) {
                if (part.getEventId() == eventId) {
                    count++;
                }
            }
            return count;
        }
    }
}
