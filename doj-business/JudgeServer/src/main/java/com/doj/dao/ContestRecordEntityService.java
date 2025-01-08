package com.doj.dao;

import com.baomidou.mybatisplus.extension.service.IService;
import com.doj.common.entity.ContestRecord;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author Himit_ZH
 * @since 2020-10-23
 */
public interface ContestRecordEntityService extends IService<ContestRecord> {
    void updateContestRecord(Integer score, Integer status, Long submitId, Integer useTime);
}
