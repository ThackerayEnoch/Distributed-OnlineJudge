package com.doj.exception;

import com.doj.enums.BaseStatusEnum;
import lombok.Getter;

/**
 * TryCatch中二级异常
 * @author ThackerayEnoch
 * @since 2025/2/12 15:57
 */
@Getter
public class TryInternalException extends APIException {
    public TryInternalException(BaseStatusEnum status) {
        super(status);
    }
    public TryInternalException(BaseStatusEnum status, String message) {
        super(status,message);
    }

}
