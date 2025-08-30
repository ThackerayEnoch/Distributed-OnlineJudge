package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.doj.domain.Language;
import com.doj.enums.LanguageType;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.LanguageMapper;
import com.doj.mapper.ProblemMapper;
import com.doj.pojo.vo.LanguageVO;
import com.doj.service.LanguageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/15 19:38
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LanguageServiceImpl implements LanguageService {

    private final LanguageMapper languageMapper;
    private final RedissonClient redissonClient;

    @Override
    @Cacheable(value = "allLanguages")
    public List<LanguageVO> getAllLanguages() {
        String lockKey = "lock:allLanguages";
        // 缓存未命中，获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    List<Language> languages = languageMapper.selectList(null);
                    List<LanguageVO> languageVOS = new ArrayList<>();
                    for (Language language : languages) {
                        languageVOS.add(LanguageVO.builder()
                                .id(language.getId())
                                .description(language.getDescription())
                                .name(language.getName())
                                .oj(language.getOj())
                                .isSpj(language.getIsSpj())
                                .build());
                    }
                    return languageVOS;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取allLanguages锁失败");
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取allLanguages锁失败");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("allLanguages线程被意外中断");
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "allLanguages线程被意外中断");
        }
    }

    @Override
    @Cacheable(value = "localLanguages", key = "#type.getValue()")
    public List<LanguageVO> getLanguagesByType(LanguageType type) {
        if(type == null){
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "不支持的远程OJ");
        }
        String lockKey = "lock:localLanguages";
        // 缓存未命中，获取分布式锁
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待 1 秒，锁 TTL 10 秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    List<Language> languages = languageMapper.selectList(new LambdaQueryWrapper<Language>()
                            .eq(Language::getOj, type.getValue())
                            .select(Language::getId, Language::getDescription,
                                    Language::getIsSpj, Language::getName, Language::getOj));
                    List<LanguageVO> languageVOS = new ArrayList<>();
                    for (Language language : languages) {
                        languageVOS.add(LanguageVO.builder()
                                .id(language.getId())
                                .description(language.getDescription())
                                .name(language.getName())
                                .oj(language.getOj())
                                .isSpj(language.getIsSpj())
                                .build());
                    }
                    return languageVOS;
                } finally {
                    lock.unlock();
                }
            } else {
                log.error("获取localLanguages锁失败");
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取localLanguages锁失败");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("localLanguages线程被意外中断");
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "localLanguages线程被意外中断");
        }
    }
}
