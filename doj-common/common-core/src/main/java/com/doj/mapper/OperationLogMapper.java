package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.OperationLog;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OperationLogMapper extends BaseMapper<com.doj.domain.OperationLog> {
    int batchInsert(@Param("list") List<OperationLog> list);
}