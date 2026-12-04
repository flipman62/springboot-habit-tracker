package com.example.habittracker;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;

@SpringBootApplication
public class HabitTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(HabitTrackerApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedData(HabitRepository habitRepository, HabitCompletionRepository completionRepository) {
        return args -> {
            Habit water = habitRepository.save(new Habit("Drink 2L of water", "Stay hydrated throughout the day"));
            Habit read = habitRepository.save(new Habit("Read 20 pages", "Any book or technical article"));
            habitRepository.save(new Habit("Exercise 30 minutes", "Walk, run, or gym"));

            LocalDate today = LocalDate.now();
            completionRepository.save(new HabitCompletion(water, today.minusDays(2)));
            completionRepository.save(new HabitCompletion(water, today.minusDays(1)));
            completionRepository.save(new HabitCompletion(read, today.minusDays(1)));
        };
    }
}
