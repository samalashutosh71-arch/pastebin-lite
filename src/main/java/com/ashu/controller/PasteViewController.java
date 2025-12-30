package com.ashu.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.ashu.model.Paste;
import com.ashu.service.PasteService;


@Controller
public class PasteViewController {

    @Autowired
    private PasteService service;

    @GetMapping("/p/{id}")
    public String viewPaste(
            @PathVariable String id,
            @RequestHeader(name="x-test-now-ms", required=false) Long testNowMs,
            Model model) {

        Optional<Paste> optionalPaste = service.getPaste(id, testNowMs);
        if (optionalPaste.isEmpty()) {
            return "404";
        }

        model.addAttribute("content", optionalPaste.get().getContent());
        return "paste"; // templates/paste.html
    }
}

