
package com.cybergyan.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.cybergyan.model.Contact;
import com.cybergyan.repository.ContactRepository;
import com.cybergyan.repository.EventRepository;

@Service
public class AdminService {

    private final ContactRepository contactRepository;
    private final EventRepository eventRepository;

    public AdminService(ContactRepository contactRepository,
                        EventRepository eventRepository) {
        this.contactRepository = contactRepository;
        this.eventRepository = eventRepository;
    }

    public Map<String, Object> getDashboardSummary() {

        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);

        long totalContacts = contactRepository.count();
        long contactsToday =
                contactRepository.countByCreatedAtGreaterThanEqual(startOfToday);

        long contactsLast7Days =
                contactRepository.countByCreatedAtGreaterThanEqual(sevenDaysAgo);

        long totalEvents = eventRepository.count();
        long publishedEvents = eventRepository.countActivePublished();
        long draftEvents = eventRepository.countActiveDrafts();
        long archivedEvents = eventRepository.countArchived();

        String featuredEventTitle = eventRepository.findFeaturedPublishedEvent()
                .map(e -> e.getTitle())
                .orElse(null);

        List<Contact> recentContacts =
                contactRepository.findTop8ByOrderByCreatedAtDesc();

        LocalDateTime latestSubmissionAt = recentContacts.isEmpty()
                ? null
                : recentContacts.getFirst().getCreatedAt();

        Map<String, Object> summary = new LinkedHashMap<>();

        summary.put("totalContacts", totalContacts);
        summary.put("contactsToday", contactsToday);
        summary.put("contactsLast7Days", contactsLast7Days);
        summary.put("totalEvents", totalEvents);
        summary.put("publishedEvents", publishedEvents);
        summary.put("draftEvents", draftEvents);
        summary.put("archivedEvents", archivedEvents);
        summary.put("featuredEventTitle", featuredEventTitle);
        summary.put("latestSubmissionAt", latestSubmissionAt);
        summary.put("recentSubmissions", recentContacts);

        return summary;
    }

    public List<Contact> getAllContacts() {
        return contactRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Contact> getContactById(Long id) {
        return contactRepository.findById(id);
    }
}
