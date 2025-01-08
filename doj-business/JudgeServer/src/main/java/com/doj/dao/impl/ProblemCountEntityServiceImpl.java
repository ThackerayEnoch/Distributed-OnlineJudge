package com.doj.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.common.entity.ProblemStatistics;
import com.doj.dao.ProblemCountEntityService;
import com.doj.mapper.ProblemStatisticsMapper;
import com.doj.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author Himit_ZH
 * @since 2020-10-23
 */
@Service
public class ProblemCountEntityServiceImpl extends ServiceImpl<ProblemStatisticsMapper, ProblemStatistics> implements ProblemCountEntityService {

    @Autowired
    private ProblemStatisticsMapper problemCountMapper;

    // 默认的事务隔离等级可重复读会产生幻读，读不到新的version数据，所以需要更换等级为读已提交
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    @Async
    @Override
    public void updateCount(int status, Long pid) {

        // 更新problem_count 表
        QueryWrapper<ProblemStatistics> problemCountQueryWrapper = new QueryWrapper<ProblemStatistics>();
        problemCountQueryWrapper.eq("pid", pid);
        ProblemStatistics problemCount = problemCountMapper.selectOne(problemCountQueryWrapper);
        ProblemStatistics newProblemCount = getNewProblemCount(status, problemCount);
        int num = problemCountMapper.updateById(newProblemCount);


        if (num == 1) {
            return;
        } else {
            // 进行重试操作
            tryAgainUpdate(status, pid);
        }

    }

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public boolean tryAgainUpdate(int status, Long pid) {
        boolean retryable;
        int attemptNumber = 0;
        do {
            // 查询最新版本号
            QueryWrapper<ProblemStatistics> problemCountQueryWrapper = new QueryWrapper<ProblemStatistics>();
            problemCountQueryWrapper.eq("pid", pid);
            ProblemStatistics problemCount = problemCountMapper.selectOne(problemCountQueryWrapper);

            // 更新
            ProblemStatistics newProblemCount = getNewProblemCount(status, problemCount);
            newProblemCount.setVersion(problemCount.getVersion());
            boolean success = problemCountMapper.updateById(newProblemCount) == 1;


            if (success) {
                return true;
            } else {
                attemptNumber++;
                retryable = attemptNumber < 8;
                if (attemptNumber == 8) {
                    log.error("超过最大重试次数");
                    break;
                }
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    log.error(e.getMessage());
                }
            }
        } while (retryable);

        return false;
    }

    public ProblemStatistics getNewProblemCount(int status, ProblemStatistics oldProblemCount) {

        ProblemStatistics newProblemCount = new ProblemStatistics();
        newProblemCount.setProblemId(oldProblemCount.getProblemId()).setSubmissionCount(oldProblemCount.getSubmissionCount() + 1);
        Constants.Judge type = Constants.Judge.getTypeByStatus(status);
        switch (type) {
            case STATUS_ACCEPTED:
                newProblemCount.setAcCount(oldProblemCount.getAcCount() + 1);
                break;
            case STATUS_MEMORY_LIMIT_EXCEEDED:
                newProblemCount.setMleCount(oldProblemCount.getMleCount() + 1);
                break;
            case STATUS_TIME_LIMIT_EXCEEDED:
                newProblemCount.setTleCount(oldProblemCount.getTleCount() + 1);
                break;
            case STATUS_RUNTIME_ERROR:
                newProblemCount.setReCount(oldProblemCount.getReCount() + 1);
                break;
            case STATUS_PRESENTATION_ERROR:
                newProblemCount.setOtherCount(oldProblemCount.getOtherCount() + 1);
                break;
            case STATUS_COMPILE_ERROR:
                newProblemCount.setCeCount(oldProblemCount.getCeCount() + 1);
                break;
            case STATUS_WRONG_ANSWER:
                newProblemCount.setWaCount(oldProblemCount.getWaCount() + 1);
                break;
            case STATUS_SYSTEM_ERROR:
                newProblemCount.setOtherCount(oldProblemCount.getOtherCount() + 1);
                break;
            case STATUS_PARTIAL_ACCEPTED:
                newProblemCount.setOtherCount(oldProblemCount.getOtherCount() + 1);
                break;
            default:
                break;
        }
        return newProblemCount;
    }

}
