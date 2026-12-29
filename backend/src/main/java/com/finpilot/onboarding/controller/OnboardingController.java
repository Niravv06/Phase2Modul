package com.finpilot.onboarding.controller;

import com.finpilot.common.ApiResponse;
import com.finpilot.onboarding.dto.OnboardingDtos;
import com.finpilot.onboarding.config.RiskQuestionConfig;
import com.finpilot.onboarding.service.OnboardingService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/onboarding")
@PreAuthorize("hasRole('USER')")
public class OnboardingController {
    private final OnboardingService service;
    private final RiskQuestionConfig questions;
    public OnboardingController(OnboardingService service, RiskQuestionConfig questions) { this.service = service; this.questions = questions; }
    @GetMapping("/status")
    ApiResponse<OnboardingDtos.Status> status(Authentication auth) { return ApiResponse.ok(service.status(auth.getName())); }
    @GetMapping("/risk-questions")
    ApiResponse<java.util.List<RiskQuestionConfig.Question>> riskQuestions() { return ApiResponse.ok(questions.questions()); }
    @GetMapping("/profile")
    ApiResponse<OnboardingDtos.Profile> profile(Authentication auth) { return ApiResponse.ok(service.profile(auth.getName())); }
    @RequestMapping(value = "/personal-info", method = {RequestMethod.POST, RequestMethod.PUT})
    ApiResponse<Void> personal(Authentication auth, @Valid @RequestBody OnboardingDtos.PersonalInfo body) { service.personal(auth.getName(), body); return ApiResponse.ok("Personal information saved", null); }
    @RequestMapping(value = "/personal-profile", method = {RequestMethod.POST, RequestMethod.PUT})
    ApiResponse<Void> personalProfile(Authentication auth, @Valid @RequestBody OnboardingDtos.PersonalProfile body) { service.personalProfile(auth.getName(), body); return ApiResponse.ok("Personal profile saved", null); }
    @RequestMapping(value = "/financial-preferences", method = {RequestMethod.POST, RequestMethod.PUT})
    ApiResponse<Void> financialPreferences(Authentication auth, @Valid @RequestBody OnboardingDtos.FinancialPreferencesUpgrade body) { service.financialPreferences(auth.getName(), body); return ApiResponse.ok("Financial preferences saved", null); }
    @RequestMapping(value = "/financial-details", method = {RequestMethod.POST, RequestMethod.PUT})
    ApiResponse<Void> financialDetails(Authentication auth, @Valid @RequestBody OnboardingDtos.FinancialDetails body) { service.financialDetails(auth.getName(), body); return ApiResponse.ok("Financial details saved", null); }
    @GetMapping("/income-sources")
    ApiResponse<java.util.List<OnboardingDtos.IncomeSource>> incomeSources(Authentication auth) { return ApiResponse.ok(service.incomeSources(auth.getName())); }
    @PostMapping("/income-sources")
    ApiResponse<OnboardingDtos.IncomeSource> createIncomeSource(Authentication auth, @Valid @RequestBody OnboardingDtos.IncomeSource body) { return ApiResponse.ok("Income source created", service.createIncomeSource(auth.getName(), body)); }
    @PutMapping("/income-sources/{id}")
    ApiResponse<OnboardingDtos.IncomeSource> updateIncomeSource(Authentication auth, @PathVariable java.util.UUID id, @Valid @RequestBody OnboardingDtos.IncomeSource body) { return ApiResponse.ok("Income source updated", service.updateIncomeSource(auth.getName(), id, body)); }
    @DeleteMapping("/income-sources/{id}")
    ApiResponse<Void> deleteIncomeSource(Authentication auth, @PathVariable java.util.UUID id) { service.deleteIncomeSource(auth.getName(), id); return ApiResponse.ok("Income source deleted", null); }
    @RequestMapping(value = "/income", method = {RequestMethod.POST, RequestMethod.PUT})
    ApiResponse<Void> income(Authentication auth, @Valid @RequestBody OnboardingDtos.Income body) { service.income(auth.getName(), body); return ApiResponse.ok("Income details saved", null); }
    @RequestMapping(value = "/employment", method = {RequestMethod.POST, RequestMethod.PUT})
    ApiResponse<Void> employment(Authentication auth, @Valid @RequestBody OnboardingDtos.Employment body) { service.employment(auth.getName(), body); return ApiResponse.ok("Employment details saved", null); }
    @RequestMapping(value = "/experience", method = {RequestMethod.POST, RequestMethod.PUT})
    ApiResponse<Void> experience(Authentication auth, @Valid @RequestBody OnboardingDtos.Experience body) { service.experience(auth.getName(), body); return ApiResponse.ok("Financial experience saved", null); }
    @RequestMapping(value = "/risk-questionnaire", method = {RequestMethod.POST, RequestMethod.PUT})
    ApiResponse<OnboardingDtos.RiskResult> risk(Authentication auth, @Valid @RequestBody OnboardingDtos.RiskQuestionnaire body) { return ApiResponse.ok(service.risk(auth.getName(), body)); }
    @RequestMapping(value = "/preferences", method = {RequestMethod.POST, RequestMethod.PUT})
    ApiResponse<Void> preferences(Authentication auth, @Valid @RequestBody OnboardingDtos.Preferences body) { service.preferences(auth.getName(), body); return ApiResponse.ok("Preferences saved", null); }
    @RequestMapping(value = "/goal", method = {RequestMethod.POST, RequestMethod.PUT})
    ApiResponse<Void> goal(Authentication auth, @Valid @RequestBody OnboardingDtos.Goal body) { service.goal(auth.getName(), body); return ApiResponse.ok("Goal saved", null); }
    @PostMapping("/goal/suggestion")
    ApiResponse<OnboardingDtos.GoalSuggestion> goalSuggestion(Authentication auth, @Valid @RequestBody OnboardingDtos.Goal body) {
        return ApiResponse.ok(service.goalSuggestion(auth.getName(), body));
    }
    @PostMapping("/complete")
    ApiResponse<OnboardingDtos.RiskResult> complete(Authentication auth) { return ApiResponse.ok("Financial profile completed", service.complete(auth.getName())); }
}
