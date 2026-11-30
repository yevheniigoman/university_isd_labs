package com.runningtracker.training;

import com.runningtracker.training.dto.HistoryResponse;
import com.runningtracker.training.dto.TrainingRequest;
import com.runningtracker.training.dto.TrainingResponse;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Training endpoints (see {@code docs/openapi.yml}): history, details, creation, edit, and
 * deletion.
 *
 * <p>Every endpoint acts on the authenticated account, and the {@code {id}} path segment is a
 * Training's database identity. A Training that belongs to another account is reported exactly like
 * a missing one, so the identifier cannot be used to probe for existence.
 */
@RestController
@RequestMapping("/api/trainings")
public class TrainingController {

    private final TrainingService trainingService;
    private final TrainingHistoryService trainingHistoryService;

    public TrainingController(
            TrainingService trainingService, TrainingHistoryService trainingHistoryService) {
        this.trainingService = trainingService;
        this.trainingHistoryService = trainingHistoryService;
    }

    /**
     * Returns the account's full Training history, grouped by Month and newest Month first
     * (REQ-F-8).
     *
     * <p>There is no pagination or limit: every Training the account has ever recorded is included,
     * and an empty account yields an empty array.
     *
     * <pre>{@code
     * GET /api/trainings
     * 200 {"months": [{"month": "2026-11", "totalDistanceKm": 42.0, "trainings": [...]}, ...]}
     * }</pre>
     *
     * @param authentication the authenticated principal supplied by Spring Security
     * @return every Month that contains Trainings, newest first, each with its own total
     */
    @GetMapping
    public HistoryResponse history(Authentication authentication) {
        return trainingHistoryService.history(authentication.getName());
    }

    /**
     * Returns one Training owned by the session's account (REQ-F-9).
     *
     * @param id the Training's database identity
     * @param authentication the authenticated principal supplied by Spring Security
     * @return the requested Training
     * @throws TrainingNotFoundException if no such Training belongs to the account, including when
     *     the identifier belongs to another account
     */
    @GetMapping("/{id}")
    public TrainingResponse get(@PathVariable long id, Authentication authentication) {
        return trainingService.get(authentication.getName(), id);
    }

    /**
     * Records a Training for the session's account (REQ-F-4).
     *
     * <p>The response is {@code 201} with the new Training in the body and a {@code Location}
     * header pointing at its details endpoint.
     *
     * <pre>{@code
     * POST /api/trainings
     * {"date": "2026-11-30", "distanceKm": 5.0, "durationSeconds": 1800}
     * 201 Location: /api/trainings/17 {"id": 17, ...}
     * }</pre>
     *
     * @param request the submitted Date, Distance, and Duration
     * @param authentication the authenticated principal supplied by Spring Security
     * @return the stored Training, including its assigned identity
     * @throws com.runningtracker.validation.TrainingValidationException if a field is invalid
     */
    @PostMapping
    public ResponseEntity<TrainingResponse> create(
            @RequestBody TrainingRequest request, Authentication authentication) {
        TrainingResponse created = trainingService.create(authentication.getName(), request);

        return ResponseEntity.created(URI.create("/api/trainings/" + created.id())).body(created);
    }

    /**
     * Replaces a Training's Date, Distance, and Duration under the same validation rules as
     * creation (REQ-F-10).
     *
     * <p>Validation runs before any field is changed, so a rejected request leaves the stored
     * Training untouched.
     *
     * @param id the Training's database identity
     * @param request the submitted Date, Distance, and Duration
     * @param authentication the authenticated principal supplied by Spring Security
     * @return the Training after the replacement
     * @throws TrainingNotFoundException if no such Training belongs to the account, including when
     *     the identifier belongs to another account
     * @throws com.runningtracker.validation.TrainingValidationException if a field is invalid
     */
    @PutMapping("/{id}")
    public TrainingResponse update(
            @PathVariable long id,
            @RequestBody TrainingRequest request,
            Authentication authentication) {
        return trainingService.update(authentication.getName(), id, request);
    }

    /**
     * Permanently removes a Training (REQ-F-11). The response is {@code 204} with no body.
     *
     * @param id the Training's database identity
     * @param authentication the authenticated principal supplied by Spring Security
     * @throws TrainingNotFoundException if no such Training belongs to the account, including when
     *     the identifier belongs to another account
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id, Authentication authentication) {
        trainingService.delete(authentication.getName(), id);
    }
}
