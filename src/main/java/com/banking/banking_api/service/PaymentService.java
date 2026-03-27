package com.banking.banking_api.service;

import com.banking.banking_api.dto.TransferRequest;
import com.banking.banking_api.model.Account;
import com.banking.banking_api.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final AccountRepository accountRepository;
    private final StringRedisTemplate redisTemplate;

    private static final String BALANCE_KEY = "balance:";
    private static final String IDEM_KEY    = "idempotency:";

    public Map<String, Object> getBalance(Long accountId) {
        String key    = BALANCE_KEY + accountId;
        String cached = redisTemplate.opsForValue().get(key);

        if (cached != null) {
            return Map.of("accountId", accountId,
                          "balance",   cached,
                          "source",    "REDIS CACHE");
        }

        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new RuntimeException("Account not found"));

        String balance = account.getBalance().toString();
        redisTemplate.opsForValue().set(key, balance, Duration.ofSeconds(10));

        return Map.of("accountId", accountId,
                      "balance",   balance,
                      "owner",     account.getOwnerName(),
                      "source",    "DATABASE");
    }

    @Transactional
    public Map<String, Object> transfer(TransferRequest req) {
        String iKey  = IDEM_KEY + req.getIdempotencyKey();
        Boolean isNew = redisTemplate.opsForValue()
                           .setIfAbsent(iKey, "done", Duration.ofHours(24));

        if (Boolean.FALSE.equals(isNew)) {
            return Map.of("status",  "DUPLICATE",
                          "message", "This request was already processed. Money NOT deducted again.");
        }

        Account from = accountRepository.findById(req.getFromAccountId())
            .orElseThrow(() -> new RuntimeException("Source account not found"));
        Account to   = accountRepository.findById(req.getToAccountId())
            .orElseThrow(() -> new RuntimeException("Destination account not found"));

        if (from.getBalance().compareTo(req.getAmount()) < 0) {
            redisTemplate.delete(iKey);
            throw new RuntimeException("Insufficient funds in account");
        }

        from.setBalance(from.getBalance().subtract(req.getAmount()));
        to.setBalance(to.getBalance().add(req.getAmount()));
        accountRepository.save(from);
        accountRepository.save(to);

        redisTemplate.delete(BALANCE_KEY + from.getId());
        redisTemplate.delete(BALANCE_KEY + to.getId());

        return Map.of("status",      "SUCCESS",
                      "transferred", req.getAmount(),
                      "from",        from.getOwnerName(),
                      "to",          to.getOwnerName(),
                      "newBalance",  from.getBalance());
    }
}