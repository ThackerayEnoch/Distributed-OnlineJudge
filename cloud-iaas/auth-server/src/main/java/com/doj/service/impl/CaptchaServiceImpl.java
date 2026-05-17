package com.doj.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.doj.service.CaptchaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 验证码服务类
 * @author ThackerayEnoch
 * @since  2026/5/17 23:30
 */
@Service
@RequiredArgsConstructor
public class CaptchaServiceImpl implements CaptchaService {
    @Override
    public String generateCaptchaKey() {
        // 随机生成4位数字和字母组成的验证码（不含混淆字符如 0, o, O, I, l 等，体验更好）
        // RandomUtil.randomStringWithoutStr(4, "01oiIILl") 也可以，这里用标准混合：
        String randomCode = RandomUtil.randomStringWithoutStr(4, "01oiIILl");
        return randomCode.toUpperCase();
    }
}
