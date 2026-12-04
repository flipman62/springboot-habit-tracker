package com.example.habittracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HabitTrackerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private HabitService habitService;

    @Test
    void unauthenticatedUserIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser
    void authenticatedUserCanViewHomePage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("habits", "habitForm", "activeDate"));
    }

    @Test
    @WithMockUser
    void createHabitValidationFailsWhenNameBlank() throws Exception {
        mockMvc.perform(post("/habits")
                        .with(csrf())
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(model().hasErrors());
    }

    @Test
    @WithMockUser
    void createToggleAndDeleteHabitWithStreak() throws Exception {
        int initialCount = habitRepository.findAll().size();

        mockMvc.perform(post("/habits")
                        .with(csrf())
                        .param("name", "Stretch")
                        .param("description", "5 minutes"))
                .andExpect(status().is3xxRedirection());

        Habit created = habitRepository.findAll().stream()
                .filter(h -> h.getName().equals("Stretch"))
                .findFirst()
                .orElseThrow();

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        // Toggle yesterday and today -> streak should be 2
        mockMvc.perform(post("/habits/" + created.getId() + "/toggle")
                        .with(csrf())
                        .param("date", yesterday.toString()))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/habits/" + created.getId() + "/toggle")
                        .with(csrf())
                        .param("date", today.toString()))
                .andExpect(status().is3xxRedirection());

        DailyHabitView viewAfterCheck = habitService.getDailyHabits(today).stream()
                .filter(v -> v.id().equals(created.getId()))
                .findFirst()
                .orElseThrow();
        assertThat(viewAfterCheck.completed()).isTrue();
        assertThat(viewAfterCheck.streak()).isEqualTo(2);

        // Uncheck today -> streak from yesterday remains 1
        mockMvc.perform(post("/habits/" + created.getId() + "/toggle")
                        .with(csrf())
                        .param("date", today.toString()))
                .andExpect(status().is3xxRedirection());

        DailyHabitView viewAfterUncheck = habitService.getDailyHabits(today).stream()
                .filter(v -> v.id().equals(created.getId()))
                .findFirst()
                .orElseThrow();
        assertThat(viewAfterUncheck.completed()).isFalse();
        assertThat(viewAfterUncheck.streak()).isEqualTo(1);

        // Delete habit
        mockMvc.perform(post("/habits/" + created.getId() + "/delete")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(habitRepository.findAll()).hasSize(initialCount);
    }

    @Test
    @WithMockUser
    void createHabitValidationFailsWhenNameTooShort() throws Exception {
        mockMvc.perform(post("/habits")
                        .with(csrf())
                        .param("name", "a"))
                .andExpect(status().isOk())
                .andExpect(model().hasErrors());
    }

    @Test
    @WithMockUser
    void createHabitValidationFailsWhenDescriptionTooLong() throws Exception {
        mockMvc.perform(post("/habits")
                        .with(csrf())
                        .param("name", "Valid Habit")
                        .param("description", "x".repeat(301)))
                .andExpect(status().isOk())
                .andExpect(model().hasErrors());
    }

    @Test
    void streakResetsWhenDaysAreMissed() {
        LocalDate today = LocalDate.now();

        // Completed 3 days ago and today (missed 2 days ago and yesterday) -> streak is 1
        int brokenStreak = habitService.calculateStreak(
                Set.of(today.minusDays(3), today), today);
        assertThat(brokenStreak).isEqualTo(1);

        // Completed only 2 days ago (missed yesterday and today) -> streak is 0
        int expiredStreak = habitService.calculateStreak(
                Set.of(today.minusDays(2)), today);
        assertThat(expiredStreak).isEqualTo(0);
    }

    @Test
    @WithMockUser
    void canBrowseSpecificDate() throws Exception {
        LocalDate target = LocalDate.of(2026, 12, 1);

        mockMvc.perform(get("/").param("date", target.toString()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("activeDate", target))
                .andExpect(model().attribute("prevDate", target.minusDays(1)))
                .andExpect(model().attribute("nextDate", target.plusDays(1)));
    }

    @Test
    @WithMockUser
    void postWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/habits")
                        .param("name", "No CSRF"))
                .andExpect(status().isForbidden());
    }

    @Test
    void togglingMissingHabitThrowsException() {
        assertThatThrownBy(() -> habitService.toggleCompletion(99999L, LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Habit not found");
    }
}
