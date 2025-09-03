package com.doj.service.factory;

import com.doj.constant.Constants;
import com.doj.constant.RemoteOJConstants;
import com.doj.service.ConnectionTestStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/9/2 15:21
 */
@Service
@RequiredArgsConstructor
public class ConnectionTestStrategyFactory {
    @Autowired
    private final Map<String, ConnectionTestStrategy> connectionTestStrategyMap = new HashMap<>();

    public ConnectionTestStrategy getConnectionTestStrategy(String oj) {
        return connectionTestStrategyMap.get(oj);
    }
}
