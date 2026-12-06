package com.bank.service;

import com.bank.entity.IdempotencyRecord;

import java.util.Optional;

public interface IdempotencyService {
    String generateRequestHash(Object request);

    Optional<IdempotencyRecord> findAndValidate(
            String idempotencyKey,
            String requestHash
    );

    IdempotencyRecord reserve(String idempotencyKey,
                              String requestHash);

    void complete(String idempotencyKey,
                  String responseBody,
                  Integer responseStatus);

    void fail(String idempotencyKey, Integer responseStatus);

}
