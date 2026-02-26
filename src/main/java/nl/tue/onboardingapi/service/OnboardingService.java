package nl.tue.onboardingapi.service;

import nl.tue.onboardingapi.domain.entity.Customer;
import nl.tue.onboardingapi.domain.entity.User;
import nl.tue.onboardingapi.domain.enums.OnboardingStatus;
import nl.tue.onboardingapi.dto.customer.CreateOnboardingRequest;
import nl.tue.onboardingapi.dto.customer.CustomerResponse;
import nl.tue.onboardingapi.exception.ConflictException;
import nl.tue.onboardingapi.exception.NotFoundException;
import nl.tue.onboardingapi.repository.CustomerRepository;
import nl.tue.onboardingapi.repository.UserRepository;
import nl.tue.onboardingapi.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OnboardingService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public CustomerResponse createOwnOnboarding(String authenticatedEmail, CreateOnboardingRequest request) {
        String email = StringUtils.normalizeEmail(authenticatedEmail);
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (customerRepository.existsByUserId(user.getId())) {
            throw new ConflictException("Onboarding profile already exists for user");
        }

        Customer customer = new Customer();
        customer.setUser(user);
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setPhone(request.phone());
        customer.setNationality(request.nationality());
        customer.setOnboardingStatus(OnboardingStatus.STARTED);

        return toCustomerResponse(customerRepository.save(customer));
    }

    public CustomerResponse getOwnOnboarding(String authenticatedEmail) {
        return toCustomerResponse(findCustomerByEmail(authenticatedEmail));
    }

    private Customer findCustomerByEmail(String email) {
        return customerRepository.findByUserEmailIgnoreCase(StringUtils.normalizeEmail(email))
                .orElseThrow(() -> new NotFoundException("Customer onboarding profile not found"));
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
}
