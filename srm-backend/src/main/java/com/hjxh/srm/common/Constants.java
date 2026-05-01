package com.hjxh.srm.common;

/**
 * 常量定义
 *
 * @author hjxh
 * @date 2024
 */
public class Constants {

    /**
     * 成功状态码
     */
    public static final Integer SUCCESS_CODE = 200;

    /**
     * 失败状态码
     */
    public static final Integer FAIL_CODE = 500;

    /**
     * 未授权状态码
     */
    public static final Integer UNAUTHORIZED_CODE = 401;

    /**
     * 无权限状态码
     */
    public static final Integer FORBIDDEN_CODE = 403;

    /**
     * 默认密码
     */
    public static final String DEFAULT_PASSWORD = "123456";

    /**
     * 删除标记：已删除
     */
    public static final Integer DELETED = 1;

    /**
     * 删除标记：未删除
     */
    public static final Integer NOT_DELETED = 0;

    /**
     * 启用状态
     */
    public static final Integer STATUS_ENABLE = 1;

    /**
     * 禁用状态
     */
    public static final Integer STATUS_DISABLE = 0;

    /**
     * 用户类型：平台用户
     */
    public static final Integer USER_TYPE_PLATFORM = 1;

    /**
     * 用户类型：供应商用户
     */
    public static final Integer USER_TYPE_SUPPLIER = 2;

    /**
     * 性别：男
     */
    public static final Integer GENDER_MALE = 1;

    /**
     * 性别：女
     */
    public static final Integer GENDER_FEMALE = 2;

    /**
     * 性别：未知
     */
    public static final Integer GENDER_UNKNOWN = 0;

    /**
     * Redis缓存键前缀
     */
    public static final String REDIS_PREFIX = "srm:";

    /**
     * 用户token缓存键
     */
    public static final String REDIS_USER_TOKEN = REDIS_PREFIX + "user:token:";

    /**
     * 用户权限缓存键
     */
    public static final String REDIS_USER_PERMISSION = REDIS_PREFIX + "user:permission:";

    /**
     * 验证码缓存键
     */
    public static final String REDIS_CAPTCHA = REDIS_PREFIX + "captcha:";
}
