package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.domain.Labels;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.LabelsMapper;
import com.doj.mapper.ProblemTagMapper;
import com.doj.pojo.vo.TagVO;
import com.doj.service.TagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/4 15:46
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {
    private final LabelsMapper labelsMapper;
    private final RedissonClient redissonClient;

    @Override
    @Cacheable(value = "problemTags", key = "#id")
    public List<TagVO> getTags(Long id) {
        String lockKey = "lock:problemTags:" + id;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    // 直接依赖 @Cacheable，Spring Cache 会先检查缓存
                    // 如果缓存未命中，执行数据库查询
                    return labelsMapper.getTagsByPid(id);
                } finally {
                    lock.unlock();
                }
            } else {
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取problemTags锁失败: " + id);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("problemCache线程被异常中断: {}", id, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "problemTags线程被异常中断: " + id);
        }
    }

    @Override
    @Cacheable(value = "allTags")
    public List<TagVO> getTags() {
        String lockKey = "lock:allTags";
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    // 直接依赖 @Cacheable，Spring Cache 会先检查缓存
                    // 如果缓存未命中，执行数据库查询
                    List<Labels> result = labelsMapper.selectList(new LambdaQueryWrapper<Labels>()
                            .gt(Labels::getId, 1000)
                            .select(Labels::getId, Labels::getName, Labels::getColor));
                    return result.stream()
                            .map(label -> TagVO.builder()
                                    .id(label.getId())
                                    .name(label.getName())
                                    .color(label.getColor())
                                    .build())
                            .toList();
                } finally {
                    lock.unlock();
                }
            } else {
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取allTags锁失败: ");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("allTags线程被异常中断:", e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "allTags线程被异常中断: ");
        }
    }
}
