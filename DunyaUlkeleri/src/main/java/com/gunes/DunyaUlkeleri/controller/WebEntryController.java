package com.gunes.DunyaUlkeleri.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebEntryController {
    @GetMapping({"/web", "/web/"})
    public String entry() {
        return "redirect:/web/index.html";
    }
}
