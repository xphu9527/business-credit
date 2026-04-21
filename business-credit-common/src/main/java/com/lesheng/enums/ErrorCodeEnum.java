package com.lesheng.enums;

/**
 * 返回码值枚举类
 *
 * @author xphu
 * @version 1.0
 * @date 2023/7/18
 * @company lesheng.com
 **/
public enum ErrorCodeEnum
{
    /**
     * 公共返回码
     */
    SUCCESS("0","成功！"),
    FAILED("1","失败！"),
    EXCEPTION("-1","操作异常！"),

    /**
     * 认证授权相关返回码 (20xxx)
     */
    TOKEN_INVALID("20001", "token无效！"),
    TOKEN_EXPIRED("20003", "token已经失效！"),
    TOKEN_BLACKLISTED("20004", "token已被注销！"),
    UNAUTHORIZED("20005", "未登录，请先登录！"),
    FORBIDDEN("20006", "无权访问，权限不足！"),
    USER_NOT_FOUND("20007", "用户不存在！"),
    USER_DISABLED("20008", "用户已被禁用！"),
    USERNAME_EXISTS("20009", "用户名已存在！"),
    API_KEY_INVALID("20010", "API Key无效或已过期！"),
    REFRESH_TOKEN_EXPIRED("20011", "刷新token已失效，请重新登录！"),
    PASSWORD_ERROR("20012", "密码错误！"),

    /**
     * 请求相关返回码 (300xxx)
     */
    SEND_REQUEST_FAILED("300000", "发送请求失败！"),
    PARAM_VALIDATE_FAILED("300001", "参数检验失败！"),
    PARAM_MISSING_ERROR("300002", "参数缺失！"),
    PARAM_TYPE_ERROR("300003", "参数格式类型有误，请检查！"),

    /**
     * 数据相关返回码 (400xxx)
     */
    RECORD_NOT_FOUND("400001", "记录不存在！"),
    RECORD_EXISTS("400002", "记录已存在！");


    ErrorCodeEnum(String code, String msg)
    {
        this.code = code;
        this.msg = msg;
    }

    private final String code;

    private final String msg;

    public String code()
    {
        return code;
    }

    public String msg()
    {
        return msg;
    }

}
