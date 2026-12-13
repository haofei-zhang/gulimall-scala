package cn.gulimall.product

import cn.gulimall.core.exception.BusinessException
import com.fasterxml.jackson.databind.{JsonNode, ObjectMapper}
import jakarta.validation.constraints.Min
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.{DisplayName, Test}
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.system.{CapturedOutput, OutputCaptureExtension}
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.{MockMvc, RequestBuilder}
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.{get, post}

import java.nio.charset.StandardCharsets
import java.util.TreeSet

/**
 * common-web 全局异常处理验证（在 product 试点）。
 * <p>
 * 请求走 MockMvc，经过完整的 DispatcherServlet、拦截器、异常处理和 JSON 序列化，只是不起真实端口。
 * 「业务异常」「未知异常」「请求格式」几组用例请求的是同文件里的测试探针 ExceptionProbeController，
 * 「父分类不存在」用例请求真实接口，验证业务代码里抛出的 BusinessException。
 * <p>
 * 断言日志输出要用 Spring Boot 官方的 OutputCaptureExtension，由测试方法参数注入 CapturedOutput。
 * 响应体统一解析成 Jackson 的 JsonNode 再断言：项目的 ObjectMapper 注册了 Scala 模块，
 * 不指定类型地反序列化时，数组会变成 Scala 的 List，不能当成 java.util.List 来用。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@ExtendWith(Array(classOf[OutputCaptureExtension]))
@SpringBootTest
@AutoConfigureMockMvc
class GlobalExceptionHandlerTests @Autowired()(mockMvc: MockMvc, objectMapper: ObjectMapper) {

  @Test
  @DisplayName("业务异常：HTTP 200，code 为 10000，中文提示原样返回，不打堆栈")
  def businessExceptionReturnsMessage(output: CapturedOutput): Unit = {
    val (status, body) = perform(get("/probe/exception/business"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(body.get("msg").asText()).isEqualTo("业务异常测试提示")
    assertThat(body.has("data")).isFalse
    // 业务异常是预期内的拒绝：只记 WARN、不打堆栈
    // （Scala 调 AssertJ 不能链式，只能分步断言）
    val logLines = linesContaining(output, "业务异常: 业务异常测试提示")
    assertThat(logLines.size).isEqualTo(1)
    assertThat(logLines.head.contains("WARN")).isTrue
    assertThat(logLines.head.contains("ERROR")).isFalse
    assertThat(output.getAll).doesNotContain("cn.gulimall.core.exception.BusinessException")
  }

  @Test
  @DisplayName("未知异常：HTTP 200，返回固定文案，不泄露内部信息")
  def unexpectedExceptionHidesInternalDetails(): Unit = {
    val (status, body) = perform(get("/probe/exception/unknown"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(body.get("msg").asText()).isEqualTo("系统异常，请稍后重试")
    assertThat(body.has("data")).isFalse
  }

  @Test
  @DisplayName("未知异常：日志以 ERROR 级别记录，并带堆栈")
  def unexpectedExceptionIsLoggedWithStack(output: CapturedOutput): Unit = {
    perform(get("/probe/exception/unknown"))

    val logLines = linesContaining(output, "全局异常处理：未预期的异常")
    assertThat(logLines.size).isEqualTo(1)
    assertThat(logLines.head.contains("ERROR")).isTrue
    assertThat(logLines.head.contains("WARN")).isFalse
    assertThat(output.getAll).contains("IllegalStateException: 内部状态异常，不应返回给前端")
  }

  @Test
  @DisplayName("真实接口：新增分类时父分类不存在，返回业务提示「父分类不存在」")
  def categoryInsertWithMissingParentReturnsBusinessMessage(): Unit = {
    // parentCid 取一个不存在的 id：service 在查不到父分类时就抛出异常，不会写库
    val (status, body) = perform(post("/category/insert")
      .contentType(MediaType.APPLICATION_JSON)
      .content("""{"name":"异常处理试点","parentCid":2147483647}"""))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(body.get("msg").asText()).isEqualTo("父分类不存在")
  }

  @Test
  @DisplayName("参数上直接标的约束不满足：code 为 10001，msg 和 data 带参数名")
  def validatedParamReturnsParamErrors(): Unit = {
    val (status, body) = perform(get("/probe/exception/validated-param").param("id", "0"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10001)
    // 默认提示文案随运行环境的语言变化，只断言参数名
    assertThat(body.get("msg").asText()).contains("id")
    assertThat(fieldsOf(body)).containsExactly("id")
  }

  @Test
  @DisplayName("对照：参数满足约束时正常返回")
  def validParamStillPasses(): Unit = {
    val (status, body) = perform(get("/probe/exception/validated-param").param("id", "1"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(0)
  }

  @Test
  @DisplayName("缺少必填参数：code 为 10002，提示里带参数名")
  def missingParamReturnsBadRequest(): Unit = {
    val (status, body) = perform(get("/probe/exception/required-param"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10002)
    assertThat(body.get("msg").asText()).isEqualTo("缺少请求参数：name")
  }

  @Test
  @DisplayName("参数类型不匹配：code 为 10002 和固定文案")
  def typeMismatchReturnsBadRequest(): Unit = {
    val (status, body) = perform(get("/probe/exception/int-param").param("id", "abc"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10002)
    assertThat(body.get("msg").asText()).isEqualTo("请求参数类型错误")
  }

  @Test
  @DisplayName("请求的 Content-Type 不支持：code 为 10000 和固定文案")
  def unsupportedMediaTypeReturnsFixedMessage(): Unit = {
    val (status, body) = perform(post("/category/insert").contentType(MediaType.TEXT_PLAIN).content("x"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(body.get("msg").asText()).isEqualTo("请求的 Content-Type 不支持")
  }

  @Test
  @DisplayName("地址不存在：也是 HTTP 200，code 为 10000 和固定文案（不再是 HTTP 404）")
  def unknownPathReturnsNotFoundMessage(): Unit = {
    val (status, body) = perform(get("/not-exist"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(body.get("msg").asText()).isEqualTo("请求地址不存在")
  }

  /** 执行请求，返回 HTTP 状态码和 JSON 响应体 */
  private def perform(request: RequestBuilder): (Int, JsonNode) = {
    val response = mockMvc.perform(request).andReturn.getResponse
    val content = response.getContentAsString(StandardCharsets.UTF_8)
    (response.getStatus, objectMapper.readTree(content))
  }

  /** 取出 data 里逐字段明细的字段名，按字典序排好 */
  private def fieldsOf(body: JsonNode): TreeSet[String] = {
    val fields = new TreeSet[String]()
    body.get("data").forEach(detail => fields.add(detail.get("field").asText()))
    fields
  }

  /** 捞出包含指定文本的日志行，用来断言这一行的日志级别 */
  private def linesContaining(output: CapturedOutput, text: String): Seq[String] = {
    output.getAll.linesIterator.filter(_.contains(text)).toSeq
  }

}
