package dev.sorokin.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@Setter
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

    @PrePersist
    public void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }

    public void nonAuthorized(String reason) {
        paymentStatus = PaymentStatus.AUTHORIZATION_FAILED;
        failureReason = reason;
    }

    public void repricingFailed(String reason) {
        paymentStatus = PaymentStatus.PRICE_CHANGED_FAILED;
        failureReason = reason;
    }

    public void captureFailed(String reason) {
        paymentStatus = PaymentStatus.CAPTURE_FAILED;
        failureReason = reason;
    }

}
