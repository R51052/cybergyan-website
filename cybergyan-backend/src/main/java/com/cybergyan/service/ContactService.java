
package com.cybergyan.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cybergyan.model.Contact;
import com.cybergyan.repository.ContactRepository;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    // Constructor injection
    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    // Save contact enquiry
    @Transactional
    public Contact saveContact(Contact contact) {

        // Remove unnecessary spaces
        contact.setName(contact.getName().trim());

        contact.setEmail(
            contact.getEmail().trim().toLowerCase()
        );

        contact.setSubject(
            contact.getSubject().trim()
        );

        contact.setMessage(
            contact.getMessage().trim()
        );

        // Save data into contact table
        return contactRepository.save(contact);
    }

    // Get all contact enquiries
    @Transactional(readOnly = true)
    public List<Contact> getAllContacts() {

        return contactRepository.findAllByOrderByCreatedAtDesc();
    }

    // Find contact enquiry using ID
    @Transactional(readOnly = true)
    public Optional<Contact> getContactById(Long id) {

        return contactRepository.findById(id);
    }
}
