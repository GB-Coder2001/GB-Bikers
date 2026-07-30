package com.gbbikers.pitshop.service;

import com.gbbikers.pitshop.dto.ContactRequest;
import com.gbbikers.pitshop.entity.ContactMessage;
import com.gbbikers.pitshop.repository.ContactMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactMessageRepository contactMessageRepository;

    @Transactional
    public ContactMessage create(ContactRequest req) {
        ContactMessage msg = ContactMessage.builder()
                .name(req.getName())
                .phone(req.getPhone())
                .email(req.getEmail())
                .subject(req.getSubject())
                .message(req.getMessage())
                .isRead(false)
                .build();
        return contactMessageRepository.save(msg);
    }

    public List<ContactMessage> findAll() {
        return contactMessageRepository.findAll();
    }
}
