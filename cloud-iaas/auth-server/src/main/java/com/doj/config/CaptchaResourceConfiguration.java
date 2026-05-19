package com.doj.config;

import cloud.tianai.captcha.common.constant.CaptchaTypeConstant;
import cloud.tianai.captcha.resource.ResourceStore;
import cloud.tianai.captcha.resource.common.model.dto.Resource;
import cloud.tianai.captcha.resource.impl.LocalMemoryResourceStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Configuration
public class CaptchaResourceConfiguration {

    @Bean
    public ResourceStore resourceStore() {
        LocalMemoryResourceStore resourceStore = new LocalMemoryResourceStore();

        // 扫描 classpath:background 下的所有图片
        String backgroundDirectory = "background";
        List<String> backgroundList = new ArrayList<>();
        try {
            String pattern = "classpath*:" + backgroundDirectory + "/**";
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            org.springframework.core.io.Resource[] resources = resolver.getResources(pattern);
            for (org.springframework.core.io.Resource resource : resources) {
                String path = resource.getURL().getPath();
                if (!path.endsWith("/")) {
                    String background = path.substring(path.lastIndexOf(backgroundDirectory));
                    backgroundList.add(background);
                }
            }
        } catch (Exception e) {
            log.error("加载背景图资源失败", e);
        }

        // 批量注册资源
        for (String background : backgroundList) {
            Resource res = new Resource("classpath", background, "default");
            resourceStore.addResource(CaptchaTypeConstant.SLIDER, res);
            resourceStore.addResource(CaptchaTypeConstant.ROTATE, res);
            resourceStore.addResource(CaptchaTypeConstant.CONCAT, res);
            resourceStore.addResource(CaptchaTypeConstant.WORD_IMAGE_CLICK, res);
        }

        return resourceStore;
    }

}
