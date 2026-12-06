package com.bank.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "idempotency_records", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_idempotency_key",
                columnNames = "idempotency_key"
        )
})
@Getter
public class IdempotencyRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "response_status")
    private Integer responseStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private IdempotencyStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected IdempotencyRecord() {}

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public static IdempotencyRecord createProcessing(
            String idempotencyKey,
            String requestHash) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.idempotencyKey = idempotencyKey;
        record.requestHash = requestHash;
        record.status = IdempotencyStatus.PROCESSING;
        return record;
    }

    public void complete(String responseBody,
                         Integer responseStatus) {
        this.responseBody = responseBody;
        this.responseStatus = responseStatus;
        this.status = IdempotencyStatus.COMPLETED;
    }

    public void fail(Integer responseStatus) {
        this.responseStatus = responseStatus;
        this.status = IdempotencyStatus.FAILED;

    }
}
