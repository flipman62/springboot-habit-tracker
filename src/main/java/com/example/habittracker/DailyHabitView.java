package com.example.habittracker;

public record DailyHabitView(Long id, String name, String description, boolean completed, int streak) {
}
