package cn.gulimall.core.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author Z
 */
@Getter
@RequiredArgsConstructor
public enum ResultErrorEnum implements IResultError{

    /** 成功 */
    OK(0, "OK"),
    /** 通用错误：未指定错误码的业务提示，也是未知异常的兜底 */
    ERROR(10000, "系统异常，请稍后重试"),
    /** 参数校验失败 */
    PARAM_INVALID(10001, "参数校验失败"),
    /** 请求格式错误：请求体无法解析、缺少参数、参数类型不匹配 */
    BAD_REQUEST(10002, "请求格式错误"),
    /** 未登录 */
    UNAUTHORIZED(20000, "未登录或登录已过期"),
    /** 无权限 */
    FORBIDDEN(20001, "没有访问权限，请联系管理员授权")
    ;

    private final Integer code;
    private final String msg;

}
