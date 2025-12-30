package com.ashu.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ashu.model.Paste;
import com.ashu.service.PasteService;

@RestController
@RequestMapping("/api")
public class PasteController {

    @Autowired
    private PasteService service;

    @Value("${app.domain.url:http://localhost:8080}")
    private String domainUrl;

    // Health check
    @GetMapping("/healthz")
    public Map<String, Boolean> health() {
        return Map.of("ok", true);
    }

    // Create paste
    @PostMapping("/pastes")
    public ResponseEntity<?> createPaste(@RequestBody Map<String, Object> body) {
        String content = (String) body.get("content");
        if (content == null || content.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "content is required"));
        }

        Integer ttl = body.get("ttl_seconds") != null ? (Integer) body.get("ttl_seconds") : null;
        Integer maxViews = body.get("max_views") != null ? (Integer) body.get("max_views") : null;

        Paste paste = service.createPaste(content, ttl, maxViews);
        String url = domainUrl + "/p/" + paste.getId();
        return ResponseEntity.ok(Map.of("id", paste.getId(), "url", url));
    }

    // Fetch paste (JSON)
    @GetMapping("/pastes/{id}")
    public ResponseEntity<?> getPaste(
            @PathVariable String id,
            @RequestHeader(name="x-test-now-ms", required=false) Long testNowMs) {

        Optional<Paste> optionalPaste = service.getPaste(id, testNowMs);
        if (optionalPaste.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Paste not found or expired"));
        }

        Paste paste = optionalPaste.get();
        Map<String, Object> response = new HashMap<>();
        response.put("content", paste.getContent());
        response.put("remaining_views", paste.getRemainingViews());
        response.put("expires_at", paste.getExpiresAt());
        return ResponseEntity.ok(response);
    }
}

