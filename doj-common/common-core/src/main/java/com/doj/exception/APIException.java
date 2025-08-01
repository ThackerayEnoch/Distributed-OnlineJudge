package com.doj.exception;

import com.doj.enums.BaseStatusEnum;
import lombok.Getter;

import java.io.Serializable;

/**
 * 自定义API异常类 用于service中错误处理 那里不对就抛异常 具体信息填入其中
 * 交给全局异常处理器处理状态码 打包
 *
 * @author ThackerayEnoch
 */
@Getter
public class APIException extends RuntimeException implements Serializable {
    protected BaseStatusEnum status;
    public APIException(BaseStatusEnum status, String message) {
        super(message);
        this.status = status;
    }
    public APIException(BaseStatusEnum status) {
        super(status.getName());
        this.status = status;
    }
}
