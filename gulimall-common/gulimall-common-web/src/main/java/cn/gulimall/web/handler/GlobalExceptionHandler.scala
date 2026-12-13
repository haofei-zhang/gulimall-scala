package cn.gulimall.web.handler

import cn.gulimall.core.domain.{ResultErrorEnum, ResultVo}
import cn.gulimall.core.exception.BusinessException
import jakarta.validation.ConstraintViolationException
import org.slf4j.{Logger, LoggerFactory}
import org.springframework.beans.TypeMismatchException
import org.springframework.context.MessageSourceResolvable
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.{HttpHeaders, HttpStatusCode, ResponseEntity}
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.validation.{BindException, FieldError}
import org.springframework.web.bind.annotation.{ExceptionHandler, RestControllerAdvice}
import org.springframework.web.bind.{MissingServletRequestParameterException, ServletRequestBindingException}
import org.springframework.web.context.request.{ServletWebRequest, WebRequest}
import org.springframework.web.context.request.async.AsyncRequestTimeoutException
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.multipart.MaxUploadSizeExceededException
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import org.springframework.web.servlet.resource.NoResourceFoundException
import org.springframework.web.{HttpMediaTypeNotAcceptableException, HttpMediaTypeNotSupportedException, HttpRequestMethodNotSupportedException}

import java.util
import scala.jdk.CollectionConverters._

/**
 * 全局异常处理。
 * <p>
 * 把异常统一转成 `{code, msg, data}`：HTTP 状态一律 200，语义都在 code 里，
 * 前端只需要三条规则：0 成功、20000 重新登录、其余一律提示 msg。
 * <p>
 * 继承 Spring 的 ResponseEntityExceptionHandler：它默认接管 Spring MVC 抛出的 20 种框架异常，
 * 各个处理方法最后都委托到 {@link #handleExceptionInternal}，本类只覆盖这一个出口。
 * <p>
 * 通过 common-web 的自动装配生效。服务里需要补充自己的异常处理时，不要另起 advice，
 * 而是继承本类再加方法并注册为 Bean，自动配置会让位。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  private val log: Logger = LoggerFactory.getLogger(classOf[GlobalExceptionHandler])

  /**
   * 业务异常：提示原样返回前端。这是业务代码预期内的拒绝，只记 WARN，不打堆栈。
   */
  @ExceptionHandler(Array(classOf[BusinessException]))
  def handleBusinessException(ex: BusinessException): ResultVo = {
    log.warn("业务异常: {}", ex.getMessage)
    ResultVo.error(ex.getError, ex.getMessage)
  }

  /**
   * 手动校验（如 ValidatorUtils）或类级别 @Validated 触发的校验失败。
   */
  @ExceptionHandler(Array(classOf[ConstraintViolationException]))
  def handleConstraintViolationException(ex: ConstraintViolationException): ResultVo = {
    invalidResult(violationErrors(ex))
  }

  /**
   * 兜底：其余一切异常。内部信息只进日志，不返回前端。
   */
  @ExceptionHandler(Array(classOf[Exception]))
  def handleUnexpectedException(ex: Exception): ResultVo = {
    log.error("全局异常处理：未预期的异常", ex)
    ResultVo.error(ResultErrorEnum.ERROR)
  }

  /**
   * Spring MVC 框架异常的统一出口。统一成 HTTP 200 + `{code, msg}`，只给固定文案，
   * 不回传框架的内部细节。
   */
  override protected def handleExceptionInternal(ex: Exception, body: AnyRef, headers: HttpHeaders, statusCode: HttpStatusCode, request: WebRequest): ResponseEntity[AnyRef] = {
    val result: AnyRef = ex match {
      // MethodArgumentNotValidException 是 BindException 的子类，所以 Bean 校验两种都落在这里
      case e: BindException                    => invalidResult(beanErrors(e))
      case e: HandlerMethodValidationException => invalidResult(paramErrors(e))
      case _                                   => frameworkResult(ex)
    }
    request match {
      // 与父类默认行为一致：响应已提交（如客户端断开、异步超时）时不再写响应体
      case servletWebRequest: ServletWebRequest if servletWebRequest.getResponse.isCommitted => null
      case _ => ResponseEntity.ok().headers(headers).body(result)
    }
  }

  /**
   * 框架异常 → 返回体。请求格式问题归 10002，其余归 10000，都是固定文案。
   */
  private def frameworkResult(ex: Exception): ResultVo = {
    log.warn("框架异常 {}: {}", ex.getClass.getSimpleName, ex.getMessage)
    ex match {
      case e: MissingServletRequestParameterException => ResultVo.error(ResultErrorEnum.BAD_REQUEST, s"缺少请求参数：${e.getParameterName}")
      case _: HttpMessageNotReadableException         => ResultVo.error(ResultErrorEnum.BAD_REQUEST, "请求体无法解析")
      case _: TypeMismatchException                   => ResultVo.error(ResultErrorEnum.BAD_REQUEST, "请求参数类型错误")
      case _: ServletRequestBindingException          => ResultVo.error(ResultErrorEnum.BAD_REQUEST, "缺少请求参数")
      case _: HttpRequestMethodNotSupportedException  => ResultVo.error("请求方法不支持")
      case _: HttpMediaTypeNotSupportedException      => ResultVo.error("请求的 Content-Type 不支持")
      case _: HttpMediaTypeNotAcceptableException     => ResultVo.error("请求的 Accept 不支持")
      case _: NoResourceFoundException | _: NoHandlerFoundException => ResultVo.error("请求地址不存在")
      case _: MaxUploadSizeExceededException          => ResultVo.error("上传文件大小超出限制")
      case _: AsyncRequestTimeoutException            => ResultVo.error("请求处理超时")
      case _                                          => ResultVo.error("请求处理失败")
    }
  }

  /**
   * 校验失败 → 返回体：code 10001，msg 是全部提示拼接，data 是逐字段明细 [{field, message}]。
   * 这是调用方的输入问题，只记 INFO。
   */
  private def invalidResult(errors: Seq[(String, String)]): ResultVo = {
    val details = new util.ArrayList[util.Map[String, String]]()
    errors.foreach(error => {
      val detail = new util.LinkedHashMap[String, String]()
      detail.put("field", error._1)
      detail.put("message", error._2)
      details.add(detail)
    })
    val messages = errors.map(error => error._1 + error._2)
    log.info("参数校验失败: {}", messages.mkString("；"))
    if (errors.isEmpty) ResultVo.error(ResultErrorEnum.PARAM_INVALID)
    else ResultVo.error(ResultErrorEnum.PARAM_INVALID, messages.mkString("；"), details)
  }

  /** Bean 校验的明细：字段名 + 提示 */
  private def beanErrors(ex: BindException): Seq[(String, String)] = {
    val errors = new util.ArrayList[(String, String)]()
    ex.getAllErrors.forEach(error => errors.add(error match {
      case fieldError: FieldError => (fieldError.getField, messageOf(fieldError))
      case _                      => (error.getObjectName, messageOf(error))
    }))
    errors.asScala.toSeq
  }

  /** 方法参数校验的明细：参数名 + 提示；对象参数里嵌套的字段错误写成 参数名.字段名 */
  private def paramErrors(ex: HandlerMethodValidationException): Seq[(String, String)] = {
    val errors = new util.ArrayList[(String, String)]()
    ex.getAllValidationResults.forEach(result => {
      val name = result.getMethodParameter.getParameterName
      result.getResolvableErrors.forEach(error => errors.add(error match {
        case fieldError: FieldError => (s"$name.${fieldError.getField}", messageOf(fieldError))
        case _                      => (name, messageOf(error))
      }))
    })
    errors.asScala.toSeq
  }

  /** Bean Validation 违规的明细：属性路径 + 提示 */
  private def violationErrors(ex: ConstraintViolationException): Seq[(String, String)] = {
    val errors = new util.ArrayList[(String, String)]()
    ex.getConstraintViolations.forEach(violation => errors.add((violation.getPropertyPath.toString, violation.getMessage)))
    errors.asScala.toSeq
  }

  /** 校验错误的提示：用校验器给出的默认提示；约束没写提示文案时兜底为「不合法」 */
  private def messageOf(error: MessageSourceResolvable): String = {
    Option(error.getDefaultMessage).getOrElse("不合法")
  }

}
