package nl.tue.onboardingapi.config;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import nl.tue.onboardingapi.domain.entity.BankAccount;
import nl.tue.onboardingapi.domain.entity.Customer;
import nl.tue.onboardingapi.domain.entity.KycSubmission;
import nl.tue.onboardingapi.domain.entity.User;
import nl.tue.onboardingapi.domain.enums.AccountType;
import nl.tue.onboardingapi.domain.enums.DocumentType;
import nl.tue.onboardingapi.domain.enums.OnboardingStatus;
import nl.tue.onboardingapi.domain.enums.Role;
import nl.tue.onboardingapi.repository.BankAccountRepository;
import nl.tue.onboardingapi.repository.CustomerRepository;
import nl.tue.onboardingapi.repository.KycSubmissionRepository;
import nl.tue.onboardingapi.repository.UserRepository;
import nl.tue.onboardingapi.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private KycSubmissionRepository kycSubmissionRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmin();
        seedCustomer(
                "john.doe@onboarding.com",
                "password",
                "John",
                "Doe",
                LocalDate.of(1991, 5, 14),
                "+31610000001",
                "Dutch",
                OnboardingStatus.COMPLETED,
                "KYC verified successfully",
                DocumentType.PASSPORT,
                "P-JOHN-1001",
                "Netherlands",
                LocalDate.now().plusYears(5),
                List.of(new SeedAccount("NL11BANK0000000001", AccountType.CURRENT))
        );
        seedCustomer(
                "jane.smith@onboarding.com",
                "password",
                "Jane",
                "Smith",
                LocalDate.of(1994, 2, 23),
                "+31610000002",
                "Dutch",
                OnboardingStatus.COMPLETED,
                "KYC verified successfully",
                DocumentType.ID_CARD,
                "ID-JANE-2002",
                "Netherlands",
                LocalDate.now().plusYears(4),
                List.of(new SeedAccount("NL12BANK0000000002", AccountType.SAVINGS))
        );
        seedCustomer(
                "mike.ross@onboarding.com",
                "password",
                "Mike",
                "Ross",
                LocalDate.of(1989, 10, 2),
                "+31610000003",
                "Dutch",
                OnboardingStatus.COMPLETED,
                "KYC verified successfully",
                DocumentType.PASSPORT,
                "P-MIKE-3003",
                "Netherlands",
                LocalDate.now().plusYears(6),
                List.of(
                        new SeedAccount("NL13BANK0000000003", AccountType.CURRENT),
                        new SeedAccount("NL14BANK0000000004", AccountType.SAVINGS)
                )
        );
    }

    private void seedAdmin() {
        String adminEmail = StringUtils.normalizeEmail("admin@onboarding.com");
        User admin = userRepository.findByEmailIgnoreCase(adminEmail).orElseGet(() -> {
            User user = new User();
            user.setEmail(adminEmail);
            user.setPasswordHash(passwordEncoder.encode("admin"));
            user.setEnabled(true);
            user.setRoles(new ArrayList<>());
            return user;
        });

        boolean changed = false;
        if (!admin.isEnabled()) {
            admin.setEnabled(true);
            changed = true;
        }
        if (admin.getRoles() == null) {
            admin.setRoles(new ArrayList<>());
            changed = true;
        }
        if (!admin.getRoles().contains(Role.ADMIN)) {
            admin.getRoles().add(Role.ADMIN);
            changed = true;
        }
        if (changed || admin.getId() == 0) {
            userRepository.save(admin);
        }
    }

    private void seedCustomer(
            String email,
            String password,
            String firstName,
            String lastName,
            LocalDate dob,
            String phone,
            String nationality,
            OnboardingStatus status,
            String statusNotes,
            DocumentType documentType,
            String documentNo,
            String issuingCountry,
            LocalDate expiryDate,
            List<SeedAccount> accounts
    ) {
        String normalizedEmail = StringUtils.normalizeEmail(email);
        User user = upsertCustomerUser(normalizedEmail, password);
        Customer customer = upsertCustomerProfile(user, firstName, lastName, dob, phone, nationality, status, statusNotes);
        upsertKyc(customer, documentType, documentNo, issuingCountry, expiryDate);
        upsertAccounts(customer, accounts);
    }

    private User upsertCustomerUser(String email, String password) {
        User user = userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            User candidate = new User();
            candidate.setEmail(email);
            candidate.setPasswordHash(passwordEncoder.encode(password));
            candidate.setEnabled(true);
            candidate.setRoles(new ArrayList<>());
            return candidate;
        });

        boolean changed = false;
        if (!user.isEnabled()) {
            user.setEnabled(true);
            changed = true;
        }
        if (user.getRoles() == null) {
            user.setRoles(new ArrayList<>());
            changed = true;
        }
        if (!user.getRoles().contains(Role.CUSTOMER)) {
            user.getRoles().add(Role.CUSTOMER);
            changed = true;
        }
        if (changed || user.getId() == 0) {
            user = userRepository.save(user);
        }
        return user;
    }

    private Customer upsertCustomerProfile(
            User user,
            String firstName,
            String lastName,
            LocalDate dob,
            String phone,
            String nationality,
            OnboardingStatus status,
            String statusNotes
    ) {
        Customer customer = customerRepository.findByUserId(user.getId()).orElseGet(Customer::new);
        customer.setUser(user);
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setDateOfBirth(toDate(dob));
        customer.setPhone(phone);
        customer.setNationality(nationality);
        customer.setOnboardingStatus(status);
        customer.setStatusUpdateNotes(statusNotes);
        customer.setStatusUpdatedAt(new Date());
        return customerRepository.save(customer);
    }

    private void upsertKyc(
            Customer customer,
            DocumentType documentType,
            String documentNo,
            String issuingCountry,
            LocalDate expiryDate
    ) {
        KycSubmission kyc = kycSubmissionRepository.findByCustomerId(customer.getId()).orElseGet(KycSubmission::new);
        kyc.setCustomer(customer);
        kyc.setDocumentType(documentType);
        kyc.setDocumentNo(documentNo);
        kyc.setIssuingCountry(issuingCountry);
        kyc.setExpiryDate(toDate(expiryDate));
        if (kyc.getSubmittedAt() == null) {
            kyc.setSubmittedAt(new Date());
        }
        kycSubmissionRepository.save(kyc);
    }

    private void upsertAccounts(Customer customer, List<SeedAccount> accounts) {
        List<BankAccount> existingAccounts = bankAccountRepository.findAllByCustomerIdOrderByCreatedAtDesc(customer.getId());
        for (SeedAccount seedAccount : accounts) {
            boolean present = existingAccounts.stream()
                    .anyMatch(existing -> seedAccount.iban().equalsIgnoreCase(existing.getIban()));
            if (present) {
                continue;
            }
            BankAccount account = new BankAccount();
            account.setCustomer(customer);
            account.setIban(seedAccount.iban());
            account.setAccountType(seedAccount.accountType());
            bankAccountRepository.save(account);
        }
    }

    private Date toDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private record SeedAccount(String iban, AccountType accountType) {
    }
}
