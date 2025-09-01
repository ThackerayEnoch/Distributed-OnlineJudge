package com.doj.service.impl;

import com.doj.domain.OperationLog;
import com.doj.mapper.OperationLogMapper;
import com.doj.service.OperationLogService;
import com.doj.util.AuthUtils;
import com.doj.util.RequestUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/9/1 07:55
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {
    private final OperationLogMapper operationLogMapper;

    @Override
    public void recordOperation(OperationLog operationLog) {
        if (ObjectUtils.isEmpty(operationLog) || ObjectUtils.isEmpty(operationLog.getType())
            || ObjectUtils.isEmpty(operationLog.getName()) || ObjectUtils.isEmpty(operationLog.getOperationTime())) {
            log.warn("OperationLogService.recordOperation: operationLog is null or params is null");
            return;
        }

        operationLog.setIpAddress(RequestUtils.getIpAddress());
        operationLog.setCreateTime(new Date());
        operationLog.setUpdateTime(new Date());
        operationLog.setUserId(AuthUtils.getLoginUserId());
        operationLogMapper.insert(operationLog);
    }

    @Override
    public void simpleRecordOperation(String type, String name, Long targetId,
                                      String targetType, Date operationTime, String description) {
        if (ObjectUtils.isEmpty(type) || ObjectUtils.isEmpty(name) || ObjectUtils.isEmpty(operationTime)) {
            log.warn("OperationLogService.simpleRecordOperation: params is null");
            return;
        }
        OperationLog operationLog = new OperationLog();
        operationLog.setType(type);
        operationLog.setName(name);
        operationLog.setTargetId(targetId);
        operationLog.setTargetType(targetType);
        operationLog.setOperationTime(operationTime);
        operationLog.setContent(description);
        recordOperation(operationLog);
    }
}
