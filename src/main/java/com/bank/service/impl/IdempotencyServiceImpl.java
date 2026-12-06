package com.bank.service.impl;

import com.bank.entity.IdempotencyRecord;
import com.bank.exception.IdempotencyKeyConflictException;
import com.bank.repository.IdempotencyRecordRepository;
import com.bank.service.IdempotencyService;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class IdempotencyServiceImpl implements IdempotencyService {
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final ObjectMapper objectMapper;

    public IdempotencyServiceImpl(IdempotencyRecordRepository idempotencyRecordRepository,
                                  ObjectMapper objectMapper) {
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public String generateRequestHash(Object request) {
        try {
            String json = objectMapper.writeValueAsString(request);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(json.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate request hash" ,ex);
        }
    }

    @Override
    public Optional<IdempotencyRecord> findAndValidate(String idempotencyKey, String requestHash) {
        Optional<IdempotencyRecord> existingRecord = idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey);
        if (existingRecord.isPresent()) {
            IdempotencyRecord record = existingRecord.get();
            if (!record.getRequestHash().equals(requestHash)) {
                throw new IdempotencyKeyConflictException("Idempotency Key already used with a different request");
            }
        }
        return existingRecord;
    }

    @Override
    public IdempotencyRecord reserve(String idempotencyKey,
                                     String requestHash) {
        IdempotencyRecord record = IdempotencyRecord.createProcessing(idempotencyKey, requestHash);
        return idempotencyRecordRepository.save(record);
    }

    @Override
    public void complete(String idempotencyKey,
                         String responseBody,
                         Integer responseStatus) {
        IdempotencyRecord record = idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new IllegalStateException("Idempotency Record not found"));
        record.complete(responseBody, responseStatus);
        idempotencyRecordRepository.save(record);
    }

    @Override
    public void fail(String idempotencyKey, Integer responseStatus) {
        IdempotencyRecord record = idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new IllegalStateException("Idempotency Record not found"));
        record.fail(responseStatus);
        idempotencyRecordRepository.save(record);
    }
}
