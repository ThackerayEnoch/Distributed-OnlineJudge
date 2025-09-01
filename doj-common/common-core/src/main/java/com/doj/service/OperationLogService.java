package com.doj.service;

import com.doj.domain.OperationLog;

import java.util.Date;

public interface OperationLogService {
    void recordOperation(OperationLog operationLog);
    void simpleRecordOperation(String type, String name,Long targetId,String targetType, Date operationTime, String description);
}
