package cn.gulimall.admin

import cn.dev33.satoken.exception.NotPermissionException
import cn.gulimall.demo.model.dto.LoginDto
import cn.gulimall.web.handler.{GlobalExceptionHandler, SaTokenExceptionHandler}
import com.fasterxml.jackson.databind.{JsonNode, ObjectMapper}
import jakarta.validation.{ConstraintViolationException, Validation}
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.{DisplayName, Test}
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.{MockMvc, RequestBuilder}
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.{delete, get, post}

import java.nio.charset.StandardCharsets
import java.util.TreeSet

/**
 * common-web 全局异常处理验证（admin 侧）：Sa-Token 鉴权异常、Spring MVC 框架异常、参数校验，
 * 以及登录接口上抛出的业务异常。
 * <p>
 * admin 的拦截器对所有路径校验登录、只放行 /login 和 /code，所以请求都选在这两个免登录路径上，
 * 「未登录」用例验证的是「拦截器抛出的异常能被全局异常处理接住」这条真实链路。
 * <p>
 * 校验类用例只断言字段名、不断言提示文案：默认文案随运行环境的语言变化。
 * 响应体统一解析成 Jackson 的 JsonNode 再断言（原因见 product 侧的同名测试类）。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@SpringBootTest
@AutoConfigureMockMvc
class GlobalExceptionHandlerTests @Autowired()(mockMvc: MockMvc, objectMapper: ObjectMapper) {

  @Test
  @DisplayName("未登录：访问受保护接口返回 HTTP 200，code 为 20000")
  def notLoginReturnsUnauthorized(): Unit = {
    val (status, body) = perform(get("/sys/user/info"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(20000)
    assertThat(body.get("msg").asText()).isEqualTo("未登录，请先登录")
  }

  @Test
  @DisplayName("请求方法不支持：返回 HTTP 200，code 为 10000 和固定文案")
  def unsupportedMethodReturnsFixedMessage(): Unit = {
    val (status, body) = perform(delete("/login"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(body.get("msg").asText()).isEqualTo("请求方法不支持")
  }

  @Test
  @DisplayName("请求体无法解析：返回 HTTP 200，code 为 10002 和固定文案")
  def unreadableBodyReturnsBadRequest(): Unit = {
    val (status, body) = perform(post("/login").contentType(MediaType.APPLICATION_JSON).content("{not json"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10002)
    assertThat(body.get("msg").asText()).isEqualTo("请求体无法解析")
  }

  @Test
  @DisplayName("参数校验失败：HTTP 200，code 为 10001，msg 拼接字段提示，data 为逐字段明细")
  def invalidLoginParamsReturnFieldErrors(): Unit = {
    // 四个字段都留空或只填空白，@NotBlank 全部不满足
    val (status, body) = perform(post("/login").contentType(MediaType.APPLICATION_JSON)
      .content("""{"mobile":"","password":"   ","captcha":"","uuid":""}"""))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10001)
    assertThat(body.get("msg").asText()).contains("mobile")
    assertThat(body.get("msg").asText()).contains("password")
    assertThat(body.get("msg").asText()).contains("captcha")
    assertThat(body.get("msg").asText()).contains("uuid")
    assertThat(fieldsOf(body)).containsExactly("captcha", "mobile", "password", "uuid")
  }

  @Test
  @DisplayName("登录时用户不存在：返回业务提示「用户不存在」")
  def loginWithUnknownUserReturnsBusinessMessage(): Unit = {
    val (status, body) = perform(login("13000000000"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(body.get("msg").asText()).isEqualTo("用户不存在")
  }

  @Test
  @DisplayName("登录时密码错误：返回业务提示「密码错误」")
  def loginWithWrongPasswordReturnsBusinessMessage(): Unit = {
    // 依赖库里的种子用户 admin（手机号 13612345678）。密码比对失败发生在登录之前，不会产生登录会话
    val (status, body) = perform(login("13612345678"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(body.get("msg").asText()).isEqualTo("密码错误")
  }

  @Test
  @DisplayName("其余鉴权失败（如无权限）：code 为 20001，提示为固定文案")
  def otherSaTokenExceptionReturnsForbidden(): Unit = {
    // 拦截器只校验登录，服务里目前没有会抛这类异常的入口，所以直接调处理方法验证映射关系
    val result = new SaTokenExceptionHandler().handleSaTokenException(new NotPermissionException("probe:permission"))

    val body = toJson(result)
    assertThat(body.get("code").asInt()).isEqualTo(20001)
    assertThat(body.get("msg").asText()).isEqualTo("没有访问权限，请联系管理员授权")
  }

  @Test
  @DisplayName("手动校验抛出的 ConstraintViolationException：同样返回 code 10001 和字段明细")
  def constraintViolationReturnsFieldErrors(): Unit = {
    // 服务里目前没有会抛这类异常的入口，所以用校验器造出真实的违规结果，再直接调处理方法
    val violations = Validation.buildDefaultValidatorFactory().getValidator.validate(new LoginDto())
    val result = new GlobalExceptionHandler().handleConstraintViolationException(new ConstraintViolationException(violations))

    val body = toJson(result)
    assertThat(body.get("code").asInt()).isEqualTo(10001)
    assertThat(body.get("msg").asText()).contains("mobile")
    assertThat(fieldsOf(body)).containsExactly("captcha", "mobile", "password", "uuid")
  }

  /** 用错误密码请求登录接口；参数齐全，不会触发参数校验 */
  private def login(mobile: String): RequestBuilder = {
    post("/login").contentType(MediaType.APPLICATION_JSON)
      .content(s"""{"mobile":"$mobile","password":"wrong-password","captcha":"x","uuid":"x"}""")
  }

  /** 执行请求，返回 HTTP 状态码和 JSON 响应体 */
  private def perform(request: RequestBuilder): (Int, JsonNode) = {
    val response = mockMvc.perform(request).andReturn.getResponse
    val content = response.getContentAsString(StandardCharsets.UTF_8)
    (response.getStatus, objectMapper.readTree(content))
  }

  /** 把处理方法直接返回的 ResultVo 序列化成 JSON 树，和接口响应用同一种方式断言 */
  private def toJson(result: AnyRef): JsonNode = {
    objectMapper.readTree(objectMapper.writeValueAsString(result))
  }

  /** 取出 data 里逐字段明细的字段名，按字典序排好 */
  private def fieldsOf(body: JsonNode): TreeSet[String] = {
    val fields = new TreeSet[String]()
    body.get("data").forEach(detail => fields.add(detail.get("field").asText()))
    fields
  }

}
