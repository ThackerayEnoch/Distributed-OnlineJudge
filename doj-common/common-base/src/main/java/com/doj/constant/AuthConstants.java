package com.doj.constant;

/**
 * 认证授权常量类
 *
 * @author ThackerayEnoch
 */
public interface AuthConstants {

    /**
     * 在请求头中存放token值的KEY
     */
    String AUTHORIZATION = "Authorization";

    String CAPTCHA_TOKEN = "captchaToken";
    String DEFAULT_PASSWORD = "ujn@12345";
    /**
     * token值的前缀
     */
    String BEARER = "bearer ";

    /**
     * token值存放在redis中的前缀
     */
    String LOGIN_TOKEN_PREFIX = "login_token:";
    String LOGIN_USER_PREFIX = "login_user:";

    /**
     * 登录URL
     */
    String LOGIN_URL = "/doLogin";

    /**
     * 登出URL
     */
    String LOGOUT_URL = "/doLogout";

    /**
     * 登录类型
     */
    String LOGIN_TYPE = "loginType";

    /**
     * 登录类型值：后台管理系统用户
     */
    String SYS_USER_LOGIN = "sysUserLogin";

    /**
     * 登录类型值：用户
     */
    String MEMBER_LOGIN = "memberLogin";
    String HUSTOJ_LOGIN = "hustojLogin";
    String OLD_LOGIN = "oldLogin";

    /**
     * TOKEN有效时长（单位：秒，1个小时）
     */
    Long TOKEN_TIME = 3600L;

    /**
     * TOKEN的阈值：1800秒（0.5个小时）
     */
    Long TOKEN_EXPIRE_THRESHOLD_TIME = 1800L;
    Boolean USER_DISABLE = true;
    Boolean USER_ENABLE = false;

    String HUSTOJ_SESSION_ID = "PHPSESSID";
}
