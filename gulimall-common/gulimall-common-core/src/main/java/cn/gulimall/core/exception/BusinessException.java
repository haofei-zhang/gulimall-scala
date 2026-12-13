package cn.gulimall.core.exception;

import cn.gulimall.core.domain.IResultError;
import cn.gulimall.core.domain.ResultErrorEnum;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import lombok.Getter;

import java.io.Serial;

/**
 * 业务异常。
 * <p>
 * 业务条件不满足时由业务代码主动抛出，全局异常处理会把它的提示原样返回给前端，
 * 所以提示要写成用户看得懂的话。程序缺陷、基础设施故障不要用它，直接抛原始异常，
 * 由全局异常处理统一兜底（不向前端暴露内部信息）。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@Getter
public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 错误码，决定返回给前端的 code
     */
    private final IResultError error;

    /**
     * 业务异常，code 为 {@link ResultErrorEnum#ERROR}。
     *
     * @param message 返回给前端的提示
     */
    public BusinessException(String message) {
        this(ResultErrorEnum.ERROR, message);
    }

    /**
     * 业务异常，code 和提示都取自错误码。
     *
     * @param error 错误码
     */
    public BusinessException(IResultError error) {
        this(error, error.getMsg());
    }

    /**
     * 业务异常，code 取自错误码，提示用 args 填充错误码信息里的 {} 占位符。
     *
     * @param error 错误码
     * @param args  占位符参数
     */
    public BusinessException(IResultError error, Object... args) {
        this(error, ArrayUtil.isEmpty(args) ? error.getMsg() : StrUtil.format(error.getMsg(), args));
    }

    private BusinessException(IResultError error, String message) {
        super(message);
        this.error = error;
    }
}
