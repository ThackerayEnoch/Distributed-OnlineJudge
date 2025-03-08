package com.doj.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LogError {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 错误发生时间
     */
    private Date timestamp;

    /**
     * 错误等级，ERROR WARNING
     */
    private String errorLevel;

    /**
     * 错误类名
     */
    private String exceptionClass;

    /**
     * 错误消息
     */
    private String errorMessage;

    /**
     * 请求url
     */
    private String requestUri;

    /**
     * http请求方法
     */
    private String httpMethod;

    /**
     * 请求ip
     */
    private String clientIp;
}