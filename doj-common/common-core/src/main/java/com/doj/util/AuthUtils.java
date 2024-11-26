package com.doj.util;

import com.doj.model.SecurityUser;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;

/**
 * 认证授权工具类
 * @author ThackerayEnoch
 */
public class AuthUtils {


    /**
     * 获取Security容器中的认证用户对象
     * @return
     */
    public static SecurityUser getLoginUser() {
        return (SecurityUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /**
     * 获取Security容器中认证用户对象标识
     * @return
     */
    public static Integer getLoginUserId() {
        return getLoginUser().getUid();
    }

    /**
     * 获取Security容器中认证用户对象的操作权限集合
     * @return
     */
    public static Set<String> getLoginUserPerms() {
        return getLoginUser().getPerms();
    }

}
