package com.notesbuddy.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.annotation.PostConstruct;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Service;

@Service
public class OtpCacheService {

    private Cache<String, String> otpCache;

    @PostConstruct
    void init() {
        otpCache = Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .maximumSize(1000)
                .build();
    }

    public void storeOtp(String email, String otp) {
        otpCache.put(email, otp);
    }

    public String getOtp(String email) {
        return otpCache.getIfPresent(email);
    }

    public void removeOtp(String email) {
        otpCache.invalidate(email);
    }
}
