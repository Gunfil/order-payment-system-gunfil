package dev.sorokin.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class OrderEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(name = "customer_id")
    private long customerId;

    @Column(name = "address")
    private String address;

    @Column(name = "client_estimate", nullable = false)
    private BigDecimal clientEstimate;

    @Setter
    @Column(name = "final_amount")
    private BigDecimal finalAmount;

    @Column(name = "authorized_amount")
    private BigDecimal authorizedAmount;

    @Column(name = "captured_amount")
    private BigDecimal capturedAmount;

    @Column(name = "payment_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public void nonAuthorized(String reason) {
        paymentStatus = PaymentStatus.AUTHORIZATION_FAILED;
        failureReason = reason;
    }

    public void authorized(BigDecimal amount) {
        paymentStatus = PaymentStatus.AUTHORIZED;
        authorizedAmount = amount;
    }

    public void repricingFailed(String reason) {
        paymentStatus = PaymentStatus.PRICE_CHANGED_FAILED;
        failureReason = reason;
    }

    public void captureFailed(String reason) {
        paymentStatus = PaymentStatus.CAPTURE_FAILED;
        failureReason = reason;
    }

    public void paid(BigDecimal amount) {
        paymentStatus = PaymentStatus.SUCCEED_PAID;
        capturedAmount = amount;
    }

}
