package com.cybergyan.controller;

import com.cybergyan.model.Event;
import com.cybergyan.model.RegistrationStatus;
import com.cybergyan.service.EventService;
import com.cybergyan.service.PosterStorageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataAccessException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * REST controller for CyberGyan Event Management and safe poster uploads.
 * - Public: GET /api/events (published events only)
 * - Public read-only (published only; draft accessible to admins): GET /uploads/events/{filename}
 * - Admin-only (ROLE_ADMIN + CSRF): /api/admin/events/**
 */
@RestController
public class EventController {

    private final EventService eventService;
    private final PosterStorageService posterStorageService;

    public EventController(EventService eventService, PosterStorageService posterStorageService) {
        this.eventService = eventService;
        this.posterStorageService = posterStorageService;
    }

    // GET /api/events - Public endpoint returning only active published events
    @GetMapping("/api/events")
    public ResponseEntity<List<Event>> getPublishedEvents() {
        return ResponseEntity.ok(eventService.getPublishedEvents());
    }

    // GET /api/events/featured - Public endpoint returning the single featured published conference
    @GetMapping("/api/events/featured")
    public ResponseEntity<Event> getFeaturedEvent() {
        return eventService.getFeaturedEvent()
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.noContent().build());
    }

    // GET /uploads/events/{filename} - Read-only poster serving (keeps draft event posters private)
    @GetMapping("/uploads/events/{filename}")
    public ResponseEntity<Resource> serveEventPoster(
        @PathVariable String filename,
        Authentication authentication
    ) {
        if (!posterStorageService.isValidStoredFilename(filename)) {
            return ResponseEntity.notFound().build();
        }

        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        String posterPath = PosterStorageService.PUBLIC_URL_PREFIX + filename;
        boolean isPublished = eventService.isPosterPublished(posterPath);

        if (!isPublished && !isAdmin) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = posterStorageService.loadPoster(filename);
        if (resource == null) {
            return ResponseEntity.notFound().build();
        }

        CacheControl cacheControl = isPublished
            ? CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic()
            : CacheControl.noStore().cachePrivate();

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(posterStorageService.getContentTypeForFilename(filename)))
            .header("X-Content-Type-Options", "nosniff")
            .cacheControl(cacheControl)
            .body(resource);
    }

    // POST /api/admin/events (multipart/form-data) - Create event with optional poster upload
    @PostMapping(value = "/api/admin/events", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> createEventMultipart(
        @Valid @ModelAttribute EventForm form,
        @RequestPart(value = "poster", required = false) MultipartFile poster
    ) {
        Event saved = eventService.createEventWithPoster(form.toEvent(), poster);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", saved.isPublished()
            ? "Event created and published successfully."
            : "Event saved as draft.");
        body.put("data", saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    // POST /api/admin/events (application/json) - Backwards-compatible JSON creation
    @PostMapping(value = "/api/admin/events", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> createEventJson(@Valid @RequestBody Event event) {
        Event saved = eventService.createEvent(event);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", saved.isPublished()
            ? "Event created and published successfully."
            : "Event saved as draft.");
        body.put("data", saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    // GET /api/admin/events - List all events including drafts (Admin only)
    @GetMapping("/api/admin/events")
    public ResponseEntity<List<Event>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    // GET /api/admin/events/{id} - Get a single event by ID (Admin only)
    @GetMapping("/api/admin/events/{id}")
    public ResponseEntity<?> getEventById(@PathVariable Long id) {
        return eventService.getEventById(id)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> notFoundResponse(id));
    }

    // PUT /api/admin/events/{id} (multipart/form-data) - Update event & optionally replace/remove poster
    @PutMapping(value = "/api/admin/events/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateEventMultipart(
        @PathVariable Long id,
        @Valid @ModelAttribute EventForm form,
        @RequestPart(value = "poster", required = false) MultipartFile poster
    ) {
        return eventService.updateEventWithPoster(id, form.toEvent(), poster, form.isRemovePoster())
            .<ResponseEntity<?>>map(updated -> {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("message", "Event updated successfully.");
                body.put("data", updated);
                return ResponseEntity.ok(body);
            })
            .orElseGet(() -> notFoundResponse(id));
    }

    // PUT /api/admin/events/{id} (application/json) - Backwards-compatible JSON update
    @PutMapping(value = "/api/admin/events/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateEventJson(@PathVariable Long id, @Valid @RequestBody Event event) {
        return eventService.updateEvent(id, event)
            .<ResponseEntity<?>>map(updated -> {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("message", "Event updated successfully.");
                body.put("data", updated);
                return ResponseEntity.ok(body);
            })
            .orElseGet(() -> notFoundResponse(id));
    }

    // DELETE /api/admin/events/{id} - Delete an event and its managed poster file (Admin only)
    @DeleteMapping("/api/admin/events/{id}")
    public ResponseEntity<Map<String, String>> deleteEvent(@PathVariable Long id) {
        if (!eventService.deleteEvent(id)) {
            return notFoundResponse(id);
        }
        Map<String, String> body = new LinkedHashMap<>();
        body.put("message", "Event deleted successfully.");
        return ResponseEntity.ok(body);
    }

    // PATCH /api/admin/events/{id}/publish - Publish or unpublish an event (Admin only)
    @PatchMapping("/api/admin/events/{id}/publish")
    public ResponseEntity<?> updatePublishedStatus(
        @PathVariable Long id,
        @Valid @RequestBody PublishRequest request
    ) {
        return eventService.setPublishedStatus(id, request.published())
            .<ResponseEntity<?>>map(updated -> {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("message", updated.isPublished()
                    ? "Event published successfully."
                    : "Event moved to draft.");
                body.put("data", updated);
                return ResponseEntity.ok(body);
            })
            .orElseGet(() -> notFoundResponse(id));
    }

    // PATCH /api/admin/events/{id}/featured - Set/unset single featured conference (Admin only)
    @PatchMapping("/api/admin/events/{id}/featured")
    public ResponseEntity<?> updateFeaturedStatus(
        @PathVariable Long id,
        @Valid @RequestBody FeaturedRequest request
    ) {
        return eventService.setFeaturedStatus(id, request.featured())
            .<ResponseEntity<?>>map(updated -> {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("message", updated.isFeatured()
                    ? "Event set as the featured conference."
                    : "Event removed from featured conference.");
                body.put("data", updated);
                return ResponseEntity.ok(body);
            })
            .orElseGet(() -> notFoundResponse(id));
    }

    // PATCH /api/admin/events/{id}/archive - Archive or restore an event (Admin only)
    @PatchMapping("/api/admin/events/{id}/archive")
    public ResponseEntity<?> updateArchivedStatus(
        @PathVariable Long id,
        @Valid @RequestBody ArchiveRequest request
    ) {
        return eventService.setArchivedStatus(id, request.archived())
            .<ResponseEntity<?>>map(updated -> {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("message", updated.isArchived()
                    ? "Event archived."
                    : "Event restored as draft.");
                body.put("data", updated);
                return ResponseEntity.ok(body);
            })
            .orElseGet(() -> notFoundResponse(id));
    }

    private ResponseEntity<Map<String, String>> notFoundResponse(Long id) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Event not found with id: " + id);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<Map<String, Object>> handleValidation(BindException ex) {
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            String message = "eventDate".equals(err.getField()) && "typeMismatch".equals(err.getCode())
                ? "Event date must be in YYYY-MM-DD format."
                : err.getDefaultMessage();
            details.put(err.getField(), message);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "Please fix the highlighted validation errors.");
        body.put("details", details);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleFileTooLarge() {
        Map<String, String> body = new HashMap<>();
        body.put("error", "Poster image must not exceed 5 MB.");
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(body);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, String>> handleUnsupportedMediaType() {
        Map<String, String> body = new HashMap<>();
        body.put("error", "Unsupported request format. Please submit as multipart/form-data or application/json.");
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(body);
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<Map<String, String>> handleMultipartError() {
        Map<String, String> body = new HashMap<>();
        body.put("error", "Invalid file upload request. Please select a valid JPG, JPEG, PNG, or WebP image (max 5 MB).");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleInvalidUpload(IllegalArgumentException ex) {
        Map<String, String> body = new HashMap<>();
        body.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleStorageFailure(IllegalStateException ex) {
        Map<String, String> body = new HashMap<>();
        body.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson() {
        Map<String, String> body = new HashMap<>();
        body.put("error", "Invalid request body. Check event date format (YYYY-MM-DD) and field types.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> handleDatabaseError() {
        Map<String, String> body = new HashMap<>();
        body.put("error", "Unable to process event request due to a database error. Please try again.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    public record PublishRequest(
        @NotNull(message = "Published flag is required (true or false)")
        Boolean published
    ) {}

    public record FeaturedRequest(
        @NotNull(message = "Featured flag is required (true or false)")
        Boolean featured
    ) {}

    public record ArchiveRequest(
        @NotNull(message = "Archived flag is required (true or false)")
        Boolean archived
    ) {}

    public static class EventForm {

        @NotBlank(message = "Event title is required")
        @Size(min = 3, max = 160, message = "Event title must be between 3 and 160 characters")
        private String title;

        @NotBlank(message = "Event description is required")
        @Size(min = 10, max = 3000, message = "Event description must be between 10 and 3000 characters")
        private String description;

        @NotNull(message = "Event date is required")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate eventDate;

        @Size(max = 80, message = "Event time must not exceed 80 characters")
        private String eventTime;

        @Size(max = 160, message = "Location must not exceed 160 characters")
        private String location;

        @Size(max = 500, message = "Agenda URL must not exceed 500 characters")
        @Pattern(
            regexp = "^$|^https?://[^\\s]+$|^images/[A-Za-z0-9._/%-]+$",
            message = "Agenda link must start with http://, https://, or images/"
        )
        private String agendaUrl;

        @Size(max = 500, message = "Brochure URL must not exceed 500 characters")
        @Pattern(
            regexp = "^$|^https?://[^\\s]+$|^images/[A-Za-z0-9._/%-]+$",
            message = "Brochure link must start with http://, https://, or images/"
        )
        private String brochureUrl;

        @Size(max = 500, message = "Registration URL must not exceed 500 characters")
        @Pattern(
            regexp = "^$|^https?://[^\\s]+$",
            message = "Registration URL must start with http:// or https://"
        )
        private String registrationUrl;

        private RegistrationStatus registrationStatus = RegistrationStatus.HIDDEN;
        private boolean published = false;
        private boolean featured = false;
        private boolean archived = false;
        private boolean removePoster = false;

        public Event toEvent() {
            Event ev = new Event(title, description, eventDate, location, null, registrationUrl, published);
            ev.setEventTime(eventTime);
            ev.setAgendaUrl(agendaUrl);
            ev.setBrochureUrl(brochureUrl);
            ev.setRegistrationStatus(registrationStatus != null ? registrationStatus : RegistrationStatus.HIDDEN);
            ev.setFeatured(featured);
            ev.setArchived(archived);
            return ev;
        }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public LocalDate getEventDate() { return eventDate; }
        public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

        public String getEventTime() { return eventTime; }
        public void setEventTime(String eventTime) { this.eventTime = eventTime; }

        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }

        public String getAgendaUrl() { return agendaUrl; }
        public void setAgendaUrl(String agendaUrl) { this.agendaUrl = agendaUrl; }

        public String getBrochureUrl() { return brochureUrl; }
        public void setBrochureUrl(String brochureUrl) { this.brochureUrl = brochureUrl; }

        public String getRegistrationUrl() { return registrationUrl; }
        public void setRegistrationUrl(String registrationUrl) { this.registrationUrl = registrationUrl; }

        public RegistrationStatus getRegistrationStatus() { return registrationStatus; }
        public void setRegistrationStatus(RegistrationStatus registrationStatus) { this.registrationStatus = registrationStatus; }

        public boolean isPublished() { return published; }
        public void setPublished(boolean published) { this.published = published; }

        public boolean isFeatured() { return featured; }
        public void setFeatured(boolean featured) { this.featured = featured; }

        public boolean isArchived() { return archived; }
        public void setArchived(boolean archived) { this.archived = archived; }

        public boolean isRemovePoster() { return removePoster; }
        public void setRemovePoster(boolean removePoster) { this.removePoster = removePoster; }
    }
}
