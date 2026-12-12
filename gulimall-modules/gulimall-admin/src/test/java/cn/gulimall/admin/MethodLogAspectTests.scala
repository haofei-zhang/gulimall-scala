package cn.gulimall.admin

import cn.gulimall.core.aop.annotation.MethodLog
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.{DisplayName, Test}
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.system.{CapturedOutput, OutputCaptureExtension}
import org.springframework.stereotype.Component
import org.junit.jupiter.api.extension.ExtendWith

/**
 * @MethodLog 行为验证：切面真的拦截了方法，并打印了包含方法名、入参、返回值、耗时的日志。
 * <p>
 * 被测对象是同文件里的顶层类 LogProbe（只存在于测试代码）。
 * 日志输出通过 Spring Boot 官方的 OutputCaptureExtension 捕获（捕获 System.out / System.err，
 * 项目用的 Logback 无需额外配置即可被捕获）。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@SpringBootTest
@ExtendWith(Array(classOf[OutputCaptureExtension]))
class MethodLogAspectTests @Autowired()(logProbe: LogProbe) {

  @Test
  @DisplayName("方法执行后打印日志，包含方法名、入参和返回值")
  def logsMethodArgsAndReturn(output: CapturedOutput): Unit = {
    val result = logProbe.greet("gulimall")

    // 被拦截的方法正常返回，切面不改变方法本身的行为
    assertThat(result).isEqualTo("hello gulimall")

    // 日志包含切面写入的四个片段标记
    val logged = output.getOut
    assertThat(logged).contains("method:")
    assertThat(logged).contains("args:")
    assertThat(logged).contains("return:")
    assertThat(logged).contains("time:")
    // 方法名是「类全名.方法名」
    assertThat(logged).contains("cn.gulimall.admin.LogProbe.greet")
    // 入参和返回值被记录
    assertThat(logged).contains("gulimall")
    assertThat(logged).contains("hello gulimall")
  }

  @Test
  @DisplayName("关闭入参和返回值记录时，日志里不出现 args 和 return")
  def respectsSwitches(output: CapturedOutput): Unit = {
    logProbe.greetQuietly("secret")

    val logged = output.getOut
    assertThat(logged).contains("method:")
    assertThat(logged).contains("time:")
    assertThat(logged).doesNotContain("args:")
    assertThat(logged).doesNotContain("return:")
    assertThat(logged).doesNotContain("secret")
  }

}

/**
 * 被切面拦截的测试 Bean。必须是顶层类（不能是测试类的内部类），
 * 否则会隐式持有外部测试类的引用，Spring 无法实例化。
 */
@Component
class LogProbe {

  /** 三个开关都用默认值（true） */
  @MethodLog
  def greet(name: String): String = s"hello $name"

  /** 关闭入参和返回值记录，只保留耗时 */
  @MethodLog(logArgs = false, logReturn = false)
  def greetQuietly(name: String): String = s"hello $name"

}
