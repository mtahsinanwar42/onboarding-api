package nl.tue.onboardingapi.repository;

import java.util.Optional;
import nl.tue.onboardingapi.domain.entity.Customer;
import nl.tue.onboardingapi.domain.enums.OnboardingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomerRepository extends JpaRepository<Customer, Long>, JpaSpecificationExecutor<Customer> {

    Optional<Customer> findByUserId(Long userId);

    Optional<Customer> findByUserEmailIgnoreCase(String email);

    boolean existsByUserId(Long userId);

    long countByOnboardingStatus(OnboardingStatus status);
}
