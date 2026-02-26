package nl.tue.onboardingapi.service;

import java.util.Date;
import java.util.List;
import nl.tue.onboardingapi.domain.entity.BankAccount;
import nl.tue.onboardingapi.domain.entity.Customer;
import nl.tue.onboardingapi.domain.entity.KycSubmission;
import nl.tue.onboardingapi.domain.entity.User;
import nl.tue.onboardingapi.domain.enums.OnboardingStatus;
import nl.tue.onboardingapi.dto.account.AccountResponse;
import nl.tue.onboardingapi.dto.account.CreateAccountRequest;
import nl.tue.onboardingapi.dto.customer.CreateCustomerRequest;
import nl.tue.onboardingapi.dto.customer.CustomerResponse;
import nl.tue.onboardingapi.dto.customer.UpdateStatusRequest;
import nl.tue.onboardingapi.dto.kyc.KycResponse;
import nl.tue.onboardingapi.exception.BusinessRuleException;
import nl.tue.onboardingapi.exception.ConflictException;
import nl.tue.onboardingapi.exception.ForbiddenException;
import nl.tue.onboardingapi.exception.NotFoundException;
import nl.tue.onboardingapi.repository.BankAccountRepository;
import nl.tue.onboardingapi.repository.CustomerRepository;
import nl.tue.onboardingapi.repository.KycSubmissionRepository;
import nl.tue.onboardingapi.repository.UserRepository;
import nl.tue.onboardingapi.util.IbanUtils;
import nl.tue.onboardingapi.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private KycSubmissionRepository kycSubmissionRepository;

    public AccountResponse createOwnAccount(String authenticatedEmail, CreateAccountRequest request) {
        Customer customer = findCustomerByEmail(authenticatedEmail);

        if (customer.getOnboardingStatus() != OnboardingStatus.COMPLETED) {
            throw new ConflictException("Account creation is only allowed when onboarding status is COMPLETED");
        }

        BankAccount account = new BankAccount();
        account.setCustomer(customer);
        account.setAccountType(request.accountType());
        account.setIban(IbanUtils.generateDummyIban());

        return toAccountResponse(bankAccountRepository.save(account));
    }

    public List<AccountResponse> getOwnAccounts(String authenticatedEmail) {
        Customer customer = findCustomerByEmail(authenticatedEmail);
        return bankAccountRepository.findAllByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(this::toAccountResponse)
                .toList();
    }

    public CustomerResponse createOnboardingOnBehalf(CreateCustomerRequest request) {
        String userEmail = StringUtils.normalizeEmail(request.userEmail());
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new NotFoundException("User not found for email: " + request.userEmail()));

        if (customerRepository.existsByUserId(user.getId())) {
            throw new ConflictException("Onboarding profile already exists for user");
        }

        var payload = request.customer();

        Customer customer = new Customer();
        customer.setUser(user);
        customer.setFirstName(payload.firstName());
        customer.setLastName(payload.lastName());
        customer.setDateOfBirth(payload.dateOfBirth());
        customer.setPhone(payload.phone());
        customer.setNationality(payload.nationality());
        customer.setOnboardingStatus(OnboardingStatus.STARTED);

        return toCustomerResponse(customerRepository.save(customer));
    }

    public Page<CustomerResponse> listCustomers(OnboardingStatus status, Pageable pageable) {
        Specification<Customer> spec = (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("onboardingStatus"), status);
        };

        return customerRepository.findAll(spec, pageable).map(this::toCustomerResponse);
    }

    public CustomerResponse getCustomer(Long customerId) {
        return toCustomerResponse(findCustomer(customerId));
    }

    public CustomerResponse updateStatus(Long customerId, UpdateStatusRequest request, String authenticatedEmail) {
        Customer customer = findCustomer(customerId);
        if (isOwnCustomerProfile(authenticatedEmail, customer)) {
            throw new ForbiddenException("ADMIN cannot update own KYC status");
        }

        OnboardingStatus current = customer.getOnboardingStatus();
        OnboardingStatus target = request.status();

        validateTransition(current, target);

        customer.setOnboardingStatus(target);
        customer.setStatusUpdateNotes(request.reason());
        customer.setStatusUpdatedAt(new Date());

        return toCustomerResponse(customerRepository.save(customer));
    }

    public KycResponse getKyc(Long customerId) {
        KycSubmission submission = kycSubmissionRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("KYC not found for customer"));
        return toKycResponse(submission);
    }

    public List<AccountResponse> getAccounts(Long customerId) {
        findCustomer(customerId);
        return bankAccountRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::toAccountResponse)
                .toList();
    }

    private Customer findCustomer(long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found with id: " + customerId));
    }

    private Customer findCustomerByEmail(String email) {
        return customerRepository.findByUserEmailIgnoreCase(StringUtils.normalizeEmail(email))
                .orElseThrow(() -> new NotFoundException("Customer onboarding profile not found"));
    }

    private boolean isOwnCustomerProfile(String authenticatedEmail, Customer customer) {
        String normalizedAuthenticatedEmail = StringUtils.normalizeEmail(authenticatedEmail);
        String normalizedCustomerEmail = StringUtils.normalizeEmail(customer.getUser().getEmail());
        return normalizedAuthenticatedEmail.equals(normalizedCustomerEmail);
    }

    private void validateTransition(OnboardingStatus current, OnboardingStatus target) {
        boolean valid = (current == OnboardingStatus.STARTED && target == OnboardingStatus.KYC_PENDING)
                || (current == OnboardingStatus.KYC_PENDING
                && (target == OnboardingStatus.COMPLETED || target == OnboardingStatus.REJECTED));

        if (!valid) {
            throw new BusinessRuleException("Invalid status transition: " + current + " -> " + target);
        }
    }

    private CustomerResponse toCustomerResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getUser().getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getDateOfBirth(),
                customer.getUser().getEmail(),
                customer.getPhone(),
                customer.getNationality(),
                customer.getOnboardingStatus(),
                customer.getStatusUpdateNotes(),
                customer.getStatusUpdatedAt(),
                customer.getCreatedAt(),
                customer.getUpdatedAt());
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

    private AccountResponse toAccountResponse(BankAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getCustomer().getId(),
                account.getIban(),
                account.getAccountType(),
                account.getCreatedAt());
    }
}
