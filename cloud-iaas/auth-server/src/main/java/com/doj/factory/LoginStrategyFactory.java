package com.doj.factory;

import com.doj.strategy.LoginStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录策略工场
 *
 * @author ThackerayEnoch
 * @since 2024/10/13 22:32
 */
@Component
@RequiredArgsConstructor
public class LoginStrategyFactory {

    @Autowired
    private Map<String, LoginStrategy> loginStrategyMap = new HashMap<>();
    /**
     * 根据用户登录类型获取具体的登录策略
     * @param loginType
     */
    public LoginStrategy getInstance(String loginType) {
        return loginStrategyMap.get(loginType);
    }
}
