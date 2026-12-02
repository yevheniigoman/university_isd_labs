package com.runningtracker.training;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.runningtracker.domain.Training;
import com.runningtracker.domain.UserAccount;
import com.runningtracker.repository.MonthlyGoalRepository;
import com.runningtracker.repository.TrainingRepository;
import com.runningtracker.repository.UserAccountRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * REQ-F-8 and REQ-F-12: history is the full set of the account's Trainings, grouped by Month,
 * newest Month first and newest Training first, with each group headed by that Month's total
 * distance.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TrainingHistoryTest {

    private static final String PASSWORD = "correct-horse-battery";

    @Autowired private MockMvc mockMvc;

    @Autowired private TrainingRepository trainings;

    @Autowired private MonthlyGoalRepository goals;

    @Autowired private UserAccountRepository users;

    @BeforeEach
    void cleanDatabase() {
        trainings.deleteAll();
        goals.deleteAll();
        users.deleteAll();
    }

    private MockHttpSession registerAndLogin(String email) throws Exception {
        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"email\":\""
                                                + email
                                                + "\",\"password\":\""
                                                + PASSWORD
                                                + "\"}"))
                .andExpect(status().isNoContent());

        MvcResult login =
                mockMvc.perform(
                                post("/api/auth/login")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                "{\"email\":\""
                                                        + email
                                                        + "\",\"password\":\""
                                                        + PASSWORD
                                                        + "\"}"))
                        .andExpect(status().isOk())
                        .andReturn();

        return (MockHttpSession) login.getRequest().getSession(false);
    }

    private UserAccount account(String email) {
        return users.findByEmail(email).orElseThrow();
    }

    private Training saveTraining(UserAccount owner, LocalDate date, int distanceMetres) {
        return trainings.save(new Training(date, distanceMetres, 1800, owner));
    }

    @Test
    void
            givenTrainingsAcrossTwoMonths_whenRequestingHistory_thenMonthsAndTrainingsAreNewestFirstWithTotals()
                    throws Exception {
        MockHttpSession session = registerAndLogin("runner@example.com");
        UserAccount owner = account("runner@example.com");

        saveTraining(owner, LocalDate.of(2026, 11, 1), 4800);
        saveTraining(owner, LocalDate.of(2026, 11, 20), 5200);
        saveTraining(owner, LocalDate.of(2026, 10, 28), 7500);

        mockMvc.perform(get("/api/trainings").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.months", hasSize(2)))
                .andExpect(jsonPath("$.months[0].month").value("2026-11"))
                .andExpect(jsonPath("$.months[0].totalDistanceKm").value(10.0))
                .andExpect(jsonPath("$.months[0].trainings", hasSize(2)))
                .andExpect(jsonPath("$.months[0].trainings[0].date").value("2026-11-20"))
                .andExpect(jsonPath("$.months[0].trainings[1].date").value("2026-11-01"))
                .andExpect(jsonPath("$.months[1].month").value("2026-10"))
                .andExpect(jsonPath("$.months[1].totalDistanceKm").value(7.5))
                .andExpect(jsonPath("$.months[1].trainings", hasSize(1)));
    }

    @Test
    void givenNoTrainings_whenRequestingHistory_thenEmptyMonthsAreReturned() throws Exception {
        MockHttpSession session = registerAndLogin("runner@example.com");

        mockMvc.perform(get("/api/trainings").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.months").isEmpty());
    }
}
