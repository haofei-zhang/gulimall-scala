package cn.gulimall.product

import cn.gulimall.core.domain.ResultVo
import cn.gulimall.core.exception.BusinessException
import jakarta.validation.constraints.Min
import org.springframework.web.bind.annotation.{GetMapping, RequestMapping, RequestParam, RestController}

/**
 * 全局异常处理的测试探针（只存在于测试代码）：故意抛出各类异常，供 MockMvc 请求。
 * <p>
 * 必须是顶层类，且包名在启动类的扫描范围内，才会被注册为 Bean。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@RestController
@RequestMapping(Array("/probe/exception"))
class ExceptionProbeController {

  @GetMapping(Array("/business"))
  def business(): ResultVo = {
    throw new BusinessException("业务异常测试提示")
  }

  @GetMapping(Array("/unknown"))
  def unknown(): ResultVo = {
    throw new IllegalStateException("内部状态异常，不应返回给前端")
  }

  /** 参数上直接标约束：校验失败时框架抛的是 HandlerMethodValidationException */
  @GetMapping(Array("/validated-param"))
  def validatedParam(@RequestParam @Min(1) id: Int): ResultVo = {
    ResultVo.ok()
  }

  @GetMapping(Array("/required-param"))
  def requiredParam(@RequestParam name: String): ResultVo = {
    ResultVo.ok()
  }

  @GetMapping(Array("/int-param"))
  def intParam(@RequestParam id: Int): ResultVo = {
    ResultVo.ok()
  }

}
