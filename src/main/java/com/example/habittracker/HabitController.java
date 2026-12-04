package com.example.habittracker;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    @GetMapping("/")
    public String index(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {
        LocalDate activeDate = date != null ? date : LocalDate.now();
        populateModel(model, activeDate, new HabitForm());
        return "index";
    }

    @PostMapping("/habits")
    public String createHabit(
            @Valid HabitForm habitForm,
            BindingResult bindingResult,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {
        LocalDate activeDate = date != null ? date : LocalDate.now();
        if (bindingResult.hasErrors()) {
            populateModel(model, activeDate, habitForm);
            return "index";
        }
        habitService.createHabit(habitForm);
        return "redirect:/?date=" + activeDate;
    }

    @PostMapping("/habits/{id}/toggle")
    public String toggleHabit(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate activeDate = date != null ? date : LocalDate.now();
        habitService.toggleCompletion(id, activeDate);
        return "redirect:/?date=" + activeDate;
    }

    @PostMapping("/habits/{id}/delete")
    public String deleteHabit(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate activeDate = date != null ? date : LocalDate.now();
        habitService.deleteHabit(id);
        return "redirect:/?date=" + activeDate;
    }

    private void populateModel(Model model, LocalDate activeDate, HabitForm habitForm) {
        model.addAttribute("activeDate", activeDate);
        model.addAttribute("prevDate", activeDate.minusDays(1));
        model.addAttribute("nextDate", activeDate.plusDays(1));
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("habits", habitService.getDailyHabits(activeDate));
        model.addAttribute("habitForm", habitForm);
    }
}
