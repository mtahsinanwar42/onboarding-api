package nl.tue.onboardingapi.service;

import java.util.Date;
import nl.tue.onboardingapi.domain.entity.Customer;
import nl.tue.onboardingapi.domain.entity.KycSubmission;
import nl.tue.onboardingapi.domain.enums.OnboardingStatus;
import nl.tue.onboardingapi.dto.kyc.KycResponse;
import nl.tue.onboardingapi.dto.kyc.SubmitKycRequest;
import nl.tue.onboardingapi.exception.BusinessRuleException;
import nl.tue.onboardingapi.exception.ConflictException;
import nl.tue.onboardingapi.exception.ForbiddenException;
import nl.tue.onboardingapi.exception.NotFoundException;
import nl.tue.onboardingapi.repository.CustomerRepository;
import nl.tue.onboardingapi.repository.KycSubmissionRepository;
import nl.tue.onboardingapi.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class KycService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private KycSubmissionRepository kycSubmissionRepository;

    public KycResponse submitOwnKyc(String authenticatedEmail, SubmitKycRequest request) {
        if (hasAdminRole()) {
            throw new ForbiddenException("ADMIN cannot submit own KYC");
        }

        Customer customer = findCustomerByEmail(authenticatedEmail);

        if (kycSubmissionRepository.existsByCustomerId(customer.getId())) {
            throw new ConflictException("KYC is already submitted for this customer");
        }

        if (!request.expiryDate().after(new Date())) {
            throw new BusinessRuleException("KYC document expiryDate must be in the future");
        }

        KycSubmission kycSubmission = new KycSubmission();
        kycSubmission.setCustomer(customer);
        kycSubmission.setDocumentType(request.documentType());
        kycSubmission.setDocumentNo(request.documentNo());
        kycSubmission.setIssuingCountry(request.issuingCountry());
        kycSubmission.setExpiryDate(request.expiryDate());

        KycSubmission saved = kycSubmissionRepository.save(kycSubmission);

        customer.setOnboardingStatus(OnboardingStatus.KYC_PENDING);
        customerRepository.save(customer);

        return toKycResponse(saved);
    }

    public KycResponse getOwnKyc(String authenticatedEmail) {
        Customer customer = findCustomerByEmail(authenticatedEmail);
        KycSubmission kyc = kycSubmissionRepository.findByCustomerId(customer.getId())
                .orElseThrow(() -> new NotFoundException("KYC not found for customer"));
        return toKycResponse(kyc);
    }

    private Customer findCustomerByEmail(String email) {
        return customerRepository.findByUserEmailIgnoreCase(StringUtils.normalizeEmail(email))
                .orElseThrow(() -> new NotFoundException("Customer onboarding profile not found"));
    }

    private KycResponse toKycResponse(KycSubmission kyc) {
        return new KycResponse(
                kyc.getId(),
                kyc.getCustomer().getId(),
                kyc.getDocumentType(),
                kyc.getDocumentNo(),
                kyc.getIssuingCountry(),
                kyc.getExpiryDate(),
                kyc.getSubmittedAt());
    }

    private boolean hasAdminRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities() == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> "ROLE_ADMIN".equals(grantedAuthority.getAuthority()));
    }
}
