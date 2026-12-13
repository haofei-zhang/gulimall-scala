package cn.gulimall.product

import cn.gulimall.core.domain.ResultVo
import cn.gulimall.web.handler.GlobalExceptionHandler
import com.fasterxml.jackson.databind.{JsonNode, ObjectMapper}
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.{DisplayName, Test}
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.{Bean, Import}
import org.springframework.test.web.servlet.{MockMvc, RequestBuilder}
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.web.bind.annotation.ExceptionHandler

import java.nio.charset.StandardCharsets

/**
 * 服务扩展全局异常处理的验证：服务里继承 GlobalExceptionHandler 并注册为 Bean 之后，
 * 自动配置让位（容器里只有服务自己的那一个），继承来的处理和补充的处理都生效。
 * <p>
 * 被测的服务侧扩展是同文件里的顶层类 ProbeHandlerConfig 和 ProbeGlobalExceptionHandler（只存在于测试代码）。
 * ProbeHandlerConfig 标的是 @TestConfiguration，不参与组件扫描，只被本测试类显式导入，
 * 所以不影响其他测试的容器。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(Array(classOf[ProbeHandlerConfig]))
class GlobalExceptionHandlerOverrideTests @Autowired()(mockMvc: MockMvc,
                                                       objectMapper: ObjectMapper,
                                                       context: ApplicationContext) {

  @Test
  @DisplayName("自动配置让位：容器里只有服务自己注册的那一个处理器")
  def autoConfigurationYieldsToServiceHandler(): Unit = {
    val handlers = context.getBeansOfType(classOf[GlobalExceptionHandler])

    assertThat(handlers.size).isEqualTo(1)
    assertThat(context.getBean(classOf[GlobalExceptionHandler])).isInstanceOf(classOf[ProbeGlobalExceptionHandler])
  }

  @Test
  @DisplayName("服务补充的处理方法生效")
  def serviceAddedHandlerWorks(): Unit = {
    val (status, body) = perform(get("/probe/exception/unknown"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("msg").asText()).isEqualTo("探针自定义处理")
  }

  @Test
  @DisplayName("继承来的处理仍然生效（业务异常、参数校验）")
  def inheritedHandlersStillWork(): Unit = {
    val (_, business) = perform(get("/probe/exception/business"))
    assertThat(business.get("code").asInt()).isEqualTo(10000)
    assertThat(business.get("msg").asText()).isEqualTo("业务异常测试提示")

    val (_, invalid) = perform(get("/probe/exception/validated-param").param("id", "0"))
    assertThat(invalid.get("code").asInt()).isEqualTo(10001)
  }

  /** 执行请求，返回 HTTP 状态码和 JSON 响应体 */
  private def perform(request: RequestBuilder): (Int, JsonNode) = {
    val response = mockMvc.perform(request).andReturn.getResponse
    (response.getStatus, objectMapper.readTree(response.getContentAsString(StandardCharsets.UTF_8)))
  }

}

/** 服务侧扩展的模拟：只被 GlobalExceptionHandlerOverrideTests 显式导入，不参与组件扫描 */
@TestConfiguration
class ProbeHandlerConfig {

  // 方法名故意与自动配置里的 globalExceptionHandler 不同：这样一旦自动配置没有让位，容器里会同时有两个处理器，
  // 「只有一个处理器」的断言才会变红；如果同名，容器会因同名 Bean 冲突直接起不来，测不到让位逻辑
  @Bean
  def probeGlobalExceptionHandler(): ProbeGlobalExceptionHandler = new ProbeGlobalExceptionHandler

}

/** 服务侧扩展的模拟：继承公共处理器，补充一个自己的处理方法 */
class ProbeGlobalExceptionHandler extends GlobalExceptionHandler {

  @ExceptionHandler(Array(classOf[IllegalStateException]))
  def handleIllegalState(ex: IllegalStateException): ResultVo = {
    ResultVo.error("探针自定义处理")
  }

}
