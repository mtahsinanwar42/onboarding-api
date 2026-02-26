package nl.tue.onboardingapi.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nl.tue.onboardingapi.domain.enums.DocumentType;

@Entity
@Table(name = "KYC_SUBMISSION", schema = "ONBOARDING")
@Getter
@Setter
@NoArgsConstructor
public class KycSubmission implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kycSubmissionSeqGen")
    @SequenceGenerator(name = "kycSubmissionSeqGen", sequenceName = "ONBOARDING.KYC_SUBMISSION_SEQ", allocationSize = 1)
    private long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "CUSTOMER_ID", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType;

    @Column(nullable = false)
    private String documentNo;

    @Column(nullable = false)
    private String issuingCountry;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private Date expiryDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date submittedAt;

    @PrePersist
    public void prePersist() {
        this.submittedAt = new Date();
    }
}
