package com.finpilot.goals.controller;

import com.finpilot.common.ApiResponse;
import com.finpilot.goals.dto.GoalsDtos;
import com.finpilot.goals.service.GoalService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/goals")
@PreAuthorize("hasRole('USER')")
public class GoalsController {
    private final GoalService service;

    public GoalsController(GoalService service) {
        this.service = service;
    }

    @GetMapping
    ApiResponse<GoalsDtos.GoalsOverview> overview(Authentication auth) {
        return ApiResponse.ok(service.overview(auth.getName()));
    }

    @PostMapping
    ApiResponse<GoalsDtos.GoalResponse> create(Authentication auth,
                                                @Valid @RequestBody GoalsDtos.GoalRequest body) {
        return ApiResponse.ok("Goal created", service.create(auth.getName(), body));
    }

    @GetMapping("/{id}")
    ApiResponse<GoalsDtos.GoalResponse> get(Authentication auth, @PathVariable UUID id) {
        return ApiResponse.ok(service.get(auth.getName(), id));
    }

    @PutMapping("/{id}")
    ApiResponse<GoalsDtos.GoalResponse> update(Authentication auth, @PathVariable UUID id,
                                                @Valid @RequestBody GoalsDtos.GoalRequest body) {
        return ApiResponse.ok("Goal updated", service.update(auth.getName(), id, body));
    }

    @DeleteMapping("/{id}")
    ApiResponse<Void> delete(Authentication auth, @PathVariable UUID id) {
        service.delete(auth.getName(), id);
        return ApiResponse.ok("Goal deleted", null);
    }

    @PutMapping("/{id}/status")
    ApiResponse<GoalsDtos.GoalResponse> status(Authentication auth, @PathVariable UUID id,
                                                @Valid @RequestBody GoalsDtos.StatusRequest body) {
        return ApiResponse.ok("Goal status updated", service.setStatus(auth.getName(), id, body.status()));
    }

    @PostMapping("/{id}/contributions")
    ApiResponse<GoalsDtos.GoalResponse> addContribution(Authentication auth, @PathVariable UUID id,
                                                          @Valid @RequestBody GoalsDtos.ContributionRequest body) {
        return ApiResponse.ok("Contribution added", service.addContribution(auth.getName(), id, body));
    }

    @PutMapping("/{id}/contributions/{contributionId}")
    ApiResponse<GoalsDtos.GoalResponse> updateContribution(Authentication auth, @PathVariable UUID id,
                                                            @PathVariable UUID contributionId,
                                                            @Valid @RequestBody GoalsDtos.ContributionRequest body) {
        return ApiResponse.ok("Contribution updated",
                service.updateContribution(auth.getName(), id, contributionId, body));
    }

    @DeleteMapping("/{id}/contributions/{contributionId}")
    ApiResponse<GoalsDtos.GoalResponse> deleteContribution(Authentication auth, @PathVariable UUID id,
                                                            @PathVariable UUID contributionId) {
        return ApiResponse.ok("Contribution removed",
                service.deleteContribution(auth.getName(), id, contributionId));
    }
}
