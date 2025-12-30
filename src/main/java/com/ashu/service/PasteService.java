package com.ashu.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ashu.model.Paste;
import com.ashu.repositary.PasteRepositary;

@Service
public class PasteService {

    @Autowired
    private PasteRepositary repository;

    public Paste createPaste(String content, Integer ttlSeconds, Integer maxViews) {
        Paste paste = new Paste();
        paste.setContent(content);
        paste.setMaxViews(maxViews);
        paste.setRemainingViews(maxViews);

        if (ttlSeconds != null && ttlSeconds >= 1) {
            paste.setExpiresAt(LocalDateTime.now().plusSeconds(ttlSeconds));
        }
        return repository.save(paste);
    }

    public Optional<Paste> getPaste(String id, Long testNowMs) {
        Optional<Paste> optionalPaste = repository.findById(id);
        if (optionalPaste.isEmpty()) return Optional.empty();

        Paste paste = optionalPaste.get();
        LocalDateTime now = (testNowMs != null) ?
                Instant.ofEpochMilli(testNowMs).atZone(ZoneId.systemDefault()).toLocalDateTime()
                : LocalDateTime.now();

        // TTL check
        if (paste.getExpiresAt() != null && now.isAfter(paste.getExpiresAt())) return Optional.empty();

        // Max views check
        if (paste.getRemainingViews() != null && paste.getRemainingViews() <= 0) return Optional.empty();

        // Decrement remaining views
        if (paste.getRemainingViews() != null) {
            paste.setRemainingViews(paste.getRemainingViews() - 1);
            repository.save(paste);
        }
        return Optional.of(paste);
    }
}
