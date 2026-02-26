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
import nl.tue.onboardingapi.dto.error.ErrorResponse;
import nl.tue.onboardingapi.dto.kyc.KycResponse;
import nl.tue.onboardingapi.dto.kyc.SubmitKycRequest;
import nl.tue.onboardingapi.service.KycService;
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
@RequestMapping("/api/me/onboarding/kyc")
@PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
@Tag(name = "KYC", description = "KYC submission endpoints")
public class KycController {

    @Autowired
    private KycService kycService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Submit own KYC")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "KYC submitted",
                    content = @Content(schema = @Schema(implementation = KycResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation/business rule failure",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden for admin own KYC",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "KYC already submitted",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public KycResponse submitKyc(@Valid @RequestBody SubmitKycRequest request, Principal principal) {
        return kycService.submitOwnKyc(principal.getName(), request);
    }

    @GetMapping
    @Operation(summary = "Get own KYC")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "KYC returned",
                    content = @Content(schema = @Schema(implementation = KycResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "KYC not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public KycResponse getKyc(Principal principal) {
        return kycService.getOwnKyc(principal.getName());
    }
}
