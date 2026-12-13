package cn.gulimall.web.handler

import cn.dev33.satoken.exception.{NotLoginException, SaTokenException}
import cn.gulimall.core.domain.{ResultErrorEnum, ResultVo}
import org.slf4j.{Logger, LoggerFactory}
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.web.bind.annotation.{ExceptionHandler, RestControllerAdvice}

/**
 * Sa-Token 鉴权异常处理：未登录返回 20000（前端据此弹「重新登录」），其余鉴权失败返回 20001。
 * <p>
 * 与 GlobalExceptionHandler 分成两个 advice，因为本类依赖 sa-token-core，只在类路径里
 * 有 Sa-Token 时才装配。顺序必须排在 GlobalExceptionHandler 之前：多个 advice 之间
 * 先匹配到的生效，排在后面的 advice 即使有更精确的匹配也不会再被看到。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class SaTokenExceptionHandler {

  private val log: Logger = LoggerFactory.getLogger(classOf[SaTokenExceptionHandler])

  /** 未登录场景值 → 提示；场景值常量与含义见 Sa-Token 官方文档「未登录场景值」 */
  private val notLoginMessages: Map[String, String] = Map(
    NotLoginException.NOT_TOKEN -> "未登录，请先登录",
    NotLoginException.INVALID_TOKEN -> "登录凭证无效，请重新登录",
    NotLoginException.TOKEN_TIMEOUT -> "登录已过期，请重新登录",
    NotLoginException.BE_REPLACED -> "账号已在其他设备登录",
    NotLoginException.KICK_OUT -> "账号已被踢下线",
    NotLoginException.TOKEN_FREEZE -> "账号已被冻结",
    NotLoginException.NO_PREFIX -> "登录凭证格式错误"
  )

  /**
   * 未登录。按场景值区分提示。
   */
  @ExceptionHandler(Array(classOf[NotLoginException]))
  def handleNotLoginException(ex: NotLoginException): ResultVo = {
    val msg = notLoginMessages.getOrElse(ex.getType, ResultErrorEnum.UNAUTHORIZED.getMsg)
    log.info("未登录，场景值 {}: {}", ex.getType, msg)
    ResultVo.error(ResultErrorEnum.UNAUTHORIZED, msg)
  }

  /**
   * 其余鉴权失败：无权限、缺角色、账号被封禁等。提示用固定文案，不回传 Sa-Token 的内部信息。
   */
  @ExceptionHandler(Array(classOf[SaTokenException]))
  def handleSaTokenException(ex: SaTokenException): ResultVo = {
    log.warn("Sa-Token 鉴权失败: {}", ex.getMessage)
    ResultVo.error(ResultErrorEnum.FORBIDDEN)
  }

}
