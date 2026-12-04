package com.example.habittracker;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HabitService {

    private final HabitRepository habitRepository;
    private final HabitCompletionRepository completionRepository;

    public HabitService(HabitRepository habitRepository, HabitCompletionRepository completionRepository) {
        this.habitRepository = habitRepository;
        this.completionRepository = completionRepository;
    }

    @Transactional(readOnly = true)
    public List<DailyHabitView> getDailyHabits(LocalDate date) {
        return habitRepository.findAllByOrderByCreatedAtAscIdAsc().stream()
                .map(habit -> {
                    Set<LocalDate> completedDates = completionRepository.findByHabitId(habit.getId()).stream()
                            .map(HabitCompletion::getCompletedDate)
                            .collect(Collectors.toSet());
                    boolean completed = completedDates.contains(date);
                    int streak = calculateStreak(completedDates, date);
                    return new DailyHabitView(habit.getId(), habit.getName(), habit.getDescription(), completed, streak);
                })
                .toList();
    }

    @Transactional
    public Habit createHabit(HabitForm form) {
        String description = form.getDescription() == null ? "" : form.getDescription().trim();
        return habitRepository.save(new Habit(form.getName().trim(), description));
    }

    @Transactional
    public void deleteHabit(Long habitId) {
        completionRepository.deleteByHabitId(habitId);
        habitRepository.deleteById(habitId);
    }

    @Transactional
    public void toggleCompletion(Long habitId, LocalDate date) {
        Optional<HabitCompletion> existing = completionRepository.findByHabitIdAndCompletedDate(habitId, date);
        if (existing.isPresent()) {
            completionRepository.delete(existing.get());
        } else {
            Habit habit = habitRepository.findById(habitId)
                    .orElseThrow(() -> new IllegalArgumentException("Habit not found: " + habitId));
            completionRepository.save(new HabitCompletion(habit, date));
        }
    }

    /**
     * Counts consecutive completed days ending on {@code date} (or {@code date - 1} if not yet checked on {@code date}).
     */
    int calculateStreak(Set<LocalDate> completedDates, LocalDate date) {
        LocalDate cursor;
        if (completedDates.contains(date)) {
            cursor = date;
        } else if (completedDates.contains(date.minusDays(1))) {
            cursor = date.minusDays(1);
        } else {
            return 0;
        }

        int streak = 0;
        while (completedDates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }
}
