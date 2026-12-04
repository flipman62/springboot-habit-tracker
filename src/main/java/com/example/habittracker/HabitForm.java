package com.example.habittracker;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class HabitForm {

    @NotBlank(message = "Habit name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Size(max = 300, message = "Description must be at most 300 characters")
    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
