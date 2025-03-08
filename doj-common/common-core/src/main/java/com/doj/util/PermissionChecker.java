package com.doj.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("Perm")
public class PermissionChecker {
    
    // 校验用户是否具备指定后缀的创建权限
    // 示例: hasCreatePermission('admin') → 检查是否有 user:create:admin
    public static boolean hasCreatePermission(String roleType) {
        String requiredPermission = "user:create:" + roleType;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(perm -> perm.equals(requiredPermission));
    }

    // 通用方法：校验权限前缀
    // 示例: hasPermissionPrefix('user:create') → 存在任何以 user:create 开头的权限
    public static boolean hasPermissionPrefix(String prefix) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(perm -> perm.startsWith(prefix));
    }
}