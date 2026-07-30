package com.gbbikers.pitshop.repository;

import com.gbbikers.pitshop.entity.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {
}
