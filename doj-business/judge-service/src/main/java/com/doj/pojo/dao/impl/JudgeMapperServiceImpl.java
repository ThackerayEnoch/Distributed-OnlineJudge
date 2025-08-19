package com.doj.pojo.dao.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.constant.JudgeConstants;
import com.doj.pojo.dao.JudgeMapperService;
import com.doj.pojo.domain.ContestRecord;
import com.doj.pojo.domain.Judge;
import com.doj.pojo.mapper.ContestRecordMapper;
import com.doj.pojo.mapper.JudgeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/19 16:38
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JudgeMapperServiceImpl extends ServiceImpl<JudgeMapper, Judge> implements JudgeMapperService {

    private final JudgeMapper judgeMapper;

    private final ContestRecordMapper contestRecordMapper;

    @Override
    public void updateOtherTable(Long submitId, Long cid, int status, String s) {
        judgeMapper.update(new LambdaUpdateWrapper<Judge>()
                .eq(Judge::getSubmitId, submitId)
                .set(Judge::getStatus, status)
                .set(Judge::getErrorMessage, s));
        if (cid != null && cid > 0) {
            int stat= JudgeConstants.ACCEPTED == status ? 1 : 0;
            contestRecordMapper.update(new LambdaUpdateWrapper<ContestRecord>()
                    .eq(ContestRecord::getSubmitId, submitId)
                    .set(ContestRecord::getStatus, stat ));
        }
    }
}
