package com.cybergyan.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Event title is required")
    @Size(min = 3, max = 160, message = "Event title must be between 3 and 160 characters")
    @Column(nullable = false, length = 160)
    private String title;

    @NotBlank(message = "Event description is required")
    @Size(min = 10, max = 3000, message = "Event description must be between 10 and 3000 characters")
    @Column(nullable = false, length = 3000)
    private String description;

    @NotNull(message = "Event date is required")
    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Size(max = 80, message = "Event time must not exceed 80 characters")
    @Column(name = "event_time", length = 80)
    private String eventTime;

    @Size(max = 160, message = "Location must not exceed 160 characters")
    @Column(length = 160)
    private String location;

    @Size(max = 500, message = "Poster image path must not exceed 500 characters")
    @Pattern(
        regexp = "^$|^https?://[^\\s]+$|^images/[A-Za-z0-9._/%-]+$|^/uploads/events/[a-f0-9-]{36}\\.(jpg|jpeg|png|webp)$",
        message = "Poster path must be a valid uploaded poster path, images/ asset, or http(s) URL"
    )
    @Column(name = "poster_url", length = 500)
    private String posterUrl;

    @Size(max = 500, message = "Agenda URL must not exceed 500 characters")
    @Pattern(
        regexp = "^$|^https?://[^\\s]+$|^images/[A-Za-z0-9._/%-]+$",
        message = "Agenda link must start with http://, https://, or images/"
    )
    @Column(name = "agenda_url", length = 500)
    private String agendaUrl;

    @Size(max = 500, message = "Brochure URL must not exceed 500 characters")
    @Pattern(
        regexp = "^$|^https?://[^\\s]+$|^images/[A-Za-z0-9._/%-]+$",
        message = "Brochure link must start with http://, https://, or images/"
    )
    @Column(name = "brochure_url", length = 500)
    private String brochureUrl;

    @Size(max = 500, message = "Registration URL must not exceed 500 characters")
    @Pattern(
        regexp = "^$|^https?://[^\\s]+$",
        message = "Registration URL must start with http:// or https://"
    )
    @Column(name = "registration_url", length = 500)
    private String registrationUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "registration_status", length = 20)
    private RegistrationStatus registrationStatus = RegistrationStatus.HIDDEN;

    @Column(nullable = false)
    private boolean published = false;

    @Column(name = "featured")
    private Boolean featured = false;

    @Column(name = "archived")
    private Boolean archived = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Event() {
    }

    public Event(
        String title,
        String description,
        LocalDate eventDate,
        String location,
        String posterUrl,
        String registrationUrl,
        boolean published
    ) {
        this.title = title;
        this.description = description;
        this.eventDate = eventDate;
        this.location = location;
        this.posterUrl = posterUrl;
        this.registrationUrl = registrationUrl;
        this.published = published;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.registrationStatus == null) {
            this.registrationStatus = RegistrationStatus.HIDDEN;
        }
        if (this.featured == null) {
            this.featured = false;
        }
        if (this.archived == null) {
            this.archived = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.registrationStatus == null) {
            this.registrationStatus = RegistrationStatus.HIDDEN;
        }
        if (this.featured == null) {
            this.featured = false;
        }
        if (this.archived == null) {
            this.archived = false;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(String eventTime) {
        this.eventTime = eventTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getAgendaUrl() {
        return agendaUrl;
    }

    public void setAgendaUrl(String agendaUrl) {
        this.agendaUrl = agendaUrl;
    }

    public String getBrochureUrl() {
        return brochureUrl;
    }

    public void setBrochureUrl(String brochureUrl) {
        this.brochureUrl = brochureUrl;
    }

    public String getRegistrationUrl() {
        return registrationUrl;
    }

    public void setRegistrationUrl(String registrationUrl) {
        this.registrationUrl = registrationUrl;
    }

    public RegistrationStatus getRegistrationStatus() {
        return registrationStatus != null ? registrationStatus : RegistrationStatus.HIDDEN;
    }

    public void setRegistrationStatus(RegistrationStatus registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public boolean isFeatured() {
        return Boolean.TRUE.equals(featured);
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isArchived() {
        return Boolean.TRUE.equals(archived);
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
