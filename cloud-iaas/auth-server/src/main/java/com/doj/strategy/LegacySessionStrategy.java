package com.doj.strategy;

import com.doj.model.SecurityUser;

public interface LegacySessionStrategy {
    SecurityUser loadUserByLegacySession(String legacySessionId);
}
