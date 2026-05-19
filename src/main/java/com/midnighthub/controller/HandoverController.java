package com.midnighthub.controller;

import com.midnighthub.entity.Dash;
import com.midnighthub.repository.DashRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class HandoverController {

    private final DashRepository dashRepository;

    @GetMapping("/handover/{slug}")
    public String viewHandover(@PathVariable String slug, Model model) {
        Dash dash = dashRepository.findBySlugUrl(slug)
                .orElseThrow(() -> new RuntimeException("Dashboard não encontrado"));
        model.addAttribute("dash", dash);
        return "handover";
    }
}
