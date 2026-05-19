package com.doj.controller;

import cloud.tianai.captcha.application.ImageCaptchaApplication;
import cloud.tianai.captcha.application.vo.ImageCaptchaVO;
import cloud.tianai.captcha.common.constant.CaptchaTypeConstant;
import cloud.tianai.captcha.common.response.ApiResponse;
import com.doj.pojo.dto.CheckCaptchaData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

/**
 * 验证码
 * @author ThackerayEnoch
 * @since  2026/5/18 21:39
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class CaptchaController {

    private final ImageCaptchaApplication application;
    /**
     * 生成验证码
     * @return 验证码数据
     */
    @PostMapping("/captcha/gen")
    public ApiResponse<ImageCaptchaVO> genCaptcha() {
        // 1.生成验证码(该数据返回给前端用于展示验证码数据)
        // 参数1为具体的验证码类型， 默认支持 SLIDER、ROTATE、WORD_IMAGE_CLICK、CONCAT 等验证码类型，详见： `CaptchaTypeConstant`类
        return application.generateCaptcha(CaptchaTypeConstant.SLIDER);
    }
    /**
     * 校验验证码
     * @param data 验证码数据
     * @return 校验结果
     */
    @PostMapping("/captcha/check")
    @ResponseBody
    public ApiResponse<?> checkCaptcha(@Valid @RequestBody CheckCaptchaData data) {
        ApiResponse<?> response = application.matching(data.getId(), data.getData());
        if (response.isSuccess()) {
            return ApiResponse.ofSuccess(Collections.singletonMap("id", data.getId()));
        }
        return response;
    }
}
