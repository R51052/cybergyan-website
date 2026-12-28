package com.cybergyan.service;

import com.cybergyan.model.Event;
import com.cybergyan.model.RegistrationStatus;
import com.cybergyan.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for CyberGyan events & featured conference management.
 * Guarantees at most one published, non-archived event is featured at any time.
 */
@Service
public class EventService {

    private final EventRepository eventRepository;
    private final PosterStorageService posterStorageService;

    public EventService(EventRepository eventRepository, PosterStorageService posterStorageService) {
        this.eventRepository = eventRepository;
        this.posterStorageService = posterStorageService;
    }

    public List<Event> getPublishedEvents() {
        return eventRepository.findActivePublishedEvents();
    }

    public Optional<Event> getFeaturedEvent() {
        return eventRepository.findFeaturedPublishedEvent();
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAllByOrderByEventDateDesc();
    }

    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }

    public boolean isPosterPublished(String posterPath) {
        return eventRepository.existsByPosterUrlAndPublishedTrue(posterPath);
    }

    @Transactional
    public Event createEvent(Event event) {
        normalizeFields(event);
        enforceLifecycleRules(event);
        event.setId(null);
        if (event.isFeatured()) {
            eventRepository.clearAllFeatured();
        }
        return eventRepository.save(event);
    }

    @Transactional
    public Event createEventWithPoster(Event event, MultipartFile posterFile) {
        String storedPath = null;
        if (hasUploadedFile(posterFile)) {
            storedPath = posterStorageService.storePoster(posterFile);
            event.setPosterUrl(storedPath);
        }

        try {
            normalizeFields(event);
            enforceLifecycleRules(event);
            event.setId(null);
            if (event.isFeatured()) {
                eventRepository.clearAllFeatured();
            }
            return eventRepository.save(event);
        } catch (RuntimeException ex) {
            posterStorageService.deleteIfManaged(storedPath);
            throw ex;
        }
    }

    @Transactional
    public Optional<Event> updateEvent(Long id, Event updatedData) {
        return eventRepository.findById(id).map(existing -> {
            String oldPoster = existing.getPosterUrl();
            copyEditableFields(existing, updatedData);
            existing.setPosterUrl(updatedData.getPosterUrl());
            normalizeFields(existing);
            enforceLifecycleRules(existing);
            if (existing.isFeatured()) {
                eventRepository.clearAllFeatured();
                existing.setFeatured(true);
            }
            Event saved = eventRepository.save(existing);

            if (oldPoster != null && !oldPoster.equals(saved.getPosterUrl())) {
                posterStorageService.deleteIfManaged(oldPoster);
            }
            return saved;
        });
    }

    @Transactional
    public Optional<Event> updateEventWithPoster(
        Long id,
        Event updatedData,
        MultipartFile posterFile,
        boolean removePoster
    ) {
        Optional<Event> maybeExisting = eventRepository.findById(id);
        if (maybeExisting.isEmpty()) {
            return Optional.empty();
        }

        Event existing = maybeExisting.get();
        String oldPoster = existing.getPosterUrl();
        String newStoredPath = null;

        if (hasUploadedFile(posterFile)) {
            newStoredPath = posterStorageService.storePoster(posterFile);
            existing.setPosterUrl(newStoredPath);
        } else if (removePoster) {
            existing.setPosterUrl(null);
        }

        copyEditableFields(existing, updatedData);

        Event saved;
        try {
            normalizeFields(existing);
            enforceLifecycleRules(existing);
            if (existing.isFeatured()) {
                eventRepository.clearAllFeatured();
                existing.setFeatured(true);
            }
            saved = eventRepository.save(existing);
        } catch (RuntimeException ex) {
            posterStorageService.deleteIfManaged(newStoredPath);
            throw ex;
        }

        if (oldPoster != null && !oldPoster.equals(saved.getPosterUrl())) {
            posterStorageService.deleteIfManaged(oldPoster);
        }

        return Optional.of(saved);
    }

    @Transactional
    public Optional<Event> setPublishedStatus(Long id, boolean published) {
        return eventRepository.findById(id).map(existing -> {
            if (published && existing.isArchived()) {
                throw new IllegalArgumentException("Restore this archived event before publishing it.");
            }
            existing.setPublished(published);
            if (!published) {
                existing.setFeatured(false);
            }
            return eventRepository.save(existing);
        });
    }

    @Transactional
    public Optional<Event> setFeaturedStatus(Long id, boolean featured) {
        Optional<Event> maybeExisting = eventRepository.findById(id);
        if (maybeExisting.isEmpty()) {
            return Optional.empty();
        }

        Event existing = maybeExisting.get();
        if (featured) {
            if (!existing.isPublished() || existing.isArchived()) {
                throw new IllegalArgumentException("Only a published, non-archived event can be set as featured.");
            }
            eventRepository.clearAllFeatured();
        }
        existing.setFeatured(featured);
        return Optional.of(eventRepository.save(existing));
    }

    @Transactional
    public Optional<Event> setArchivedStatus(Long id, boolean archived) {
        return eventRepository.findById(id).map(existing -> {
            existing.setArchived(archived);
            if (archived) {
                existing.setPublished(false);
                existing.setFeatured(false);
            }
            return eventRepository.save(existing);
        });
    }

    @Transactional
    public boolean deleteEvent(Long id) {
        Optional<Event> maybeExisting = eventRepository.findById(id);
        if (maybeExisting.isEmpty()) {
            return false;
        }
        String posterPath = maybeExisting.get().getPosterUrl();
        eventRepository.deleteById(id);
        posterStorageService.deleteIfManaged(posterPath);
        return true;
    }

    private void copyEditableFields(Event target, Event source) {
        target.setTitle(source.getTitle());
        target.setDescription(source.getDescription());
        target.setEventDate(source.getEventDate());
        target.setEventTime(source.getEventTime());
        target.setLocation(source.getLocation());
        target.setAgendaUrl(source.getAgendaUrl());
        target.setBrochureUrl(source.getBrochureUrl());
        target.setRegistrationUrl(source.getRegistrationUrl());
        target.setRegistrationStatus(source.getRegistrationStatus());
        target.setPublished(source.isPublished());
        target.setFeatured(source.isFeatured());
        target.setArchived(source.isArchived());
    }

    private void enforceLifecycleRules(Event event) {
        if (event.isArchived()) {
            event.setPublished(false);
            event.setFeatured(false);
        }
        if (event.isFeatured() && !event.isPublished()) {
            throw new IllegalArgumentException("Only a published, non-archived event can be set as featured.");
        }
        if (event.getRegistrationStatus() == null) {
            event.setRegistrationStatus(RegistrationStatus.HIDDEN);
        }
    }

    private boolean hasUploadedFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

    private void normalizeFields(Event event) {
        event.setTitle(event.getTitle().trim());
        event.setDescription(event.getDescription().trim());
        event.setEventTime(trimToNull(event.getEventTime()));
        event.setLocation(trimToNull(event.getLocation()));
        event.setPosterUrl(trimToNull(event.getPosterUrl()));
        event.setAgendaUrl(trimToNull(event.getAgendaUrl()));
        event.setBrochureUrl(trimToNull(event.getBrochureUrl()));
        event.setRegistrationUrl(trimToNull(event.getRegistrationUrl()));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
