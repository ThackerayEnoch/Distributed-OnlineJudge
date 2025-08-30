package com.doj.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Spring Security UserDetails 自定义实现类
 *
 * @author ThackerayEnoch
 * @since 2024/11/26 23:07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SecurityUser implements UserDetails {
    // 用户属性
    private Long uid;
    private String username;
    private String password;
    private String nickname;
    private String school;
    private String course;
    private String number;
    private String realname;
    private String email;
    private String avatar;
    private String signature;
    private String titleName;
    private String titleColor;
    private Integer status;
    private Date gmtCreate;
    private Date gmtModified;
    private Long roleId;
    private Boolean isLoggedIn;
    private Date expireTime;
    private Set<String> perms;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return perms.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return expireTime == null || expireTime.after(new Date());
    }

    @Override
    public boolean isAccountNonLocked() {
        return status == 0;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}
