package com.cybergyan.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cybergyan.model.Contact;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    List<Contact> findAllByOrderByCreatedAtDesc();

    List<Contact> findTop8ByOrderByCreatedAtDesc();

    long countByCreatedAtGreaterThanEqual(LocalDateTime since);
}