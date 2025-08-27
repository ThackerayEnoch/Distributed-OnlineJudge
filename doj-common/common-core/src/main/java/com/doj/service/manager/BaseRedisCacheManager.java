package com.doj.service.manager;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Set;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/26 21:35
 */
@Slf4j
@Data
@AllArgsConstructor
public abstract class BaseRedisCacheManager {
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 删除该Key下所有的缓存
     *
     * @param topKey 顶级Key，无需带通配符*
     * @author ThackerayEnoch
     * @since 2025/8/26 21:40
     **/
    protected void deleteAllCacheByTopKey(String topKey) {
        deleteCacheByPattern(topKey + "*");
    }

    /**
     * 该Key的缓存
     *
     * @param pattern 自定义删除模式，通配符请使用*
     * @author ThackerayEnoch
     * @since 2025/8/26 21:40
     **/
    protected void deleteCacheByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (ObjectUtil.isNotEmpty(keys)) {
            redisTemplate.delete(keys);
        }
    }
}
