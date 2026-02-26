package nl.tue.onboardingapi.repository;

import java.util.Optional;
import nl.tue.onboardingapi.domain.entity.KycSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KycSubmissionRepository extends JpaRepository<KycSubmission, Long> {

    Optional<KycSubmission> findByCustomerId(Long customerId);

    boolean existsByCustomerId(Long customerId);
}
