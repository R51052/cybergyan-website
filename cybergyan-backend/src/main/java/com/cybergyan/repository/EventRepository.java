package com.cybergyan.repository;

import com.cybergyan.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("SELECT e FROM Event e WHERE e.published = true AND (e.archived = false OR e.archived IS NULL) ORDER BY e.eventDate ASC")
    List<Event> findActivePublishedEvents();

    @Query("SELECT e FROM Event e WHERE e.published = true AND e.featured = true AND (e.archived = false OR e.archived IS NULL)")
    Optional<Event> findFeaturedPublishedEvent();

    List<Event> findAllByOrderByEventDateDesc();

    @Query("SELECT COUNT(e) FROM Event e WHERE e.published = true AND (e.archived = false OR e.archived IS NULL)")
    long countActivePublished();

    @Query("SELECT COUNT(e) FROM Event e WHERE e.published = false AND (e.archived = false OR e.archived IS NULL)")
    long countActiveDrafts();

    @Query("SELECT COUNT(e) FROM Event e WHERE e.archived = true")
    long countArchived();

    boolean existsByPosterUrlAndPublishedTrue(String posterUrl);

    @Modifying
    @Query("UPDATE Event e SET e.featured = false WHERE e.featured = true")
    int clearAllFeatured();
}
