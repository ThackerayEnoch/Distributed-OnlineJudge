package com.doj.service;

import com.doj.model.SecurityUser;

public interface UserConvertService {
    SecurityUser convertUserFromOldOJ(String username);
}
