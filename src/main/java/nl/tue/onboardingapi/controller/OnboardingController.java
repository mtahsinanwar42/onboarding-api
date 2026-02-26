package nl.tue.onboardingapi.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import nl.tue.onboardingapi.dto.customer.CreateOnboardingRequest;
import nl.tue.onboardingapi.dto.customer.CustomerResponse;
import nl.tue.onboardingapi.dto.error.ErrorResponse;
import nl.tue.onboardingapi.service.OnboardingService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me/onboarding")
@PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
@Tag(name = "Onboarding", description = "Onboarding profile endpoints")
public class OnboardingController {

    @Autowired
    private OnboardingService onboardingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create own onboarding profile")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Profile created",
                    content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Profile already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CustomerResponse createOnboarding(@Valid @RequestBody CreateOnboardingRequest request, Principal principal) {
        return onboardingService.createOwnOnboarding(principal.getName(), request);
    }

    @GetMapping
    @Operation(summary = "Get own onboarding profile")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile returned",
                    content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Profile not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CustomerResponse getOnboarding(Principal principal) {
        return onboardingService.getOwnOnboarding(principal.getName());
    }
}
