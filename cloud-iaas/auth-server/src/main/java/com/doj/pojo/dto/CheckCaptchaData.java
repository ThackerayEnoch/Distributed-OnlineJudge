package com.doj.pojo.dto;

import cloud.tianai.captcha.validator.common.model.dto.ImageCaptchaTrack;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author ThackerayEnoch
 * @since  2026/5/18 21:56
 */
@Data
@AllArgsConstructor
public class CheckCaptchaData {
    // 验证码id,前端回传的验证码ID
    @NotBlank(message = "验证码ID不能为空")
    private String  id;
    // 验证码数据,前端回传的验证码轨迹数据
    @NotNull(message = "验证码数据不能为空")
    private ImageCaptchaTrack data;
}
