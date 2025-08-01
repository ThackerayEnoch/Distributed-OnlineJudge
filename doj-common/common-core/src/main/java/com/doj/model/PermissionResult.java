package com.doj.model;

import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.ObjectUtils;

import java.io.Serializable;

/**
 * 权限结果类
 *
 * @author ThackerayEnoch
 * @since 2025/4/30 14:09
 */
@Data
@Builder
@Accessors(chain = true)
@AllArgsConstructor
public class PermissionResult implements Serializable {
    private boolean hasAccess;
    private APIException exception;
    private Object data;

    public PermissionResult() {
        hasAccess = false;
        exception = null;
        data = null;
    }
    public static void checkResult(PermissionResult result) {
        if (!result.isHasAccess()) {
            if (ObjectUtils.isNotEmpty(result.exception)) {
                throw result.exception;
            } else {
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "权限校验空指针异常! 请检查代码是否规范");
            }
        }
    }
}
