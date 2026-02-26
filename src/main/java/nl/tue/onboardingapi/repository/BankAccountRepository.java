package nl.tue.onboardingapi.repository;

import java.util.List;
import nl.tue.onboardingapi.domain.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    List<BankAccount> findAllByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
