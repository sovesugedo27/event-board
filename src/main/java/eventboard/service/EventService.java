package eventboard.service;

import eventboard.model.Event;
import eventboard.model.EventSummary;
import eventboard.model.Participant;
import eventboard.repository.EventRepository;
import eventboard.repository.ParticipantRepository;

import java.time.LocalDate;
import java.util.List;

public class EventService {
    private final EventRepository eventRepo;
    private final ParticipantRepository partRepo;

    public EventService(EventRepository eventRepo, ParticipantRepository partRepo) {
        this.eventRepo = eventRepo;
        this.partRepo = partRepo;
    }

    public List<EventSummary> listUpcomingEvents() {
        return eventRepo.findUpcomingWithStats(LocalDate.now());
    }

    public Event createEvent(String title, LocalDate date, int seats) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Назва заходу обов'язкова");
        }
        if (date == null) {
            throw new IllegalArgumentException("Дата заходу обов'язкова");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Дата заходу не може бути в минулому");
        }
        if (seats <= 0) {
            throw new IllegalArgumentException("Кількість місць має бути більшою за нуль");
        }

        Event event = new Event(null, title.trim(), date, seats);
        return eventRepo.save(event);
    }

    public Event getEvent(long id) {
        return eventRepo.findById(id).orElse(null);
    }

    public List<Participant> getParticipants(long eventId) {
        return partRepo.findByEventId(eventId);
    }

    public int getFreeSeats(long eventId) {
        Event event = getEvent(eventId);
        if (event == null) {
            return 0;
        }

        int count = partRepo.countByEventId(eventId);
        return event.getMaxSeats() - count;
    }

    public Participant registerParticipant(long eventId, String name, String email) {
        Event event = getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Захід не знайдено");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Ім'я студента обов'язкове");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email студента обов'язковий");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Введіть коректний email");
        }

        int count = partRepo.countByEventId(eventId);
        if (count >= event.getMaxSeats()) {
            throw new IllegalStateException("На цей захід вже немає вільних місць");
        }

        Participant part = new Participant(null, eventId, name.trim(), email.trim());
        return partRepo.save(part);
    }
}
