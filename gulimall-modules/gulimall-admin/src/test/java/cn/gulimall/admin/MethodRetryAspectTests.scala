package cn.gulimall.admin

import cn.gulimall.core.aop.annotation.MethodRetry
import org.assertj.core.api.Assertions.{assertThat, catchThrowable}
import org.junit.jupiter.api.{DisplayName, Test}
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.stereotype.Component

import java.util.concurrent.atomic.AtomicInteger

/**
 * @MethodRetry 行为验证：切面真的拦截了方法，并在失败时按配置重试。
 * <p>
 * 被测对象是同文件里的顶层类 RetryProbe（只存在于测试代码）。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@SpringBootTest
class MethodRetryAspectTests @Autowired()(retryProbe: RetryProbe) {

  @Test
  @DisplayName("始终失败且 maxRetry=3 时，方法共执行 4 次（1 次 + 3 次重试）后抛出异常")
  def retriesThreeTimesThenThrows(): Unit = {
    retryProbe.invocations.set(0)

    // 说明：Scala 调用 AssertJ 的链式泛型方法时类型推断会断链（isInstanceOf 之后找不到 hasMessage），
    // 所以先捕获异常，再分别断言，不做长链式调用。
    val thrown = catchThrowable(() => retryProbe.alwaysFail())

    assertThat(thrown).isInstanceOf(classOf[RuntimeException])
    assertThat(thrown.getMessage).isEqualTo("try max")
    assertThat(retryProbe.invocations.get).isEqualTo(4)
  }

  @Test
  @DisplayName("重试过程中成功时，返回成功那次的值，不再继续重试")
  def returnsValueOnceSucceeds(): Unit = {
    retryProbe.invocations.set(0)

    val result = retryProbe.failTwiceThenSucceed(2)

    assertThat(result).isEqualTo("第 3 次成功")
    assertThat(retryProbe.invocations.get).isEqualTo(3)
  }

  @Test
  @DisplayName("maxRetry=0 时只执行 1 次，不重试")
  def doesNotRetryWhenMaxIsZero(): Unit = {
    retryProbe.invocations.set(0)

    val thrown = catchThrowable(() => retryProbe.failWithoutRetry())

    assertThat(thrown).isInstanceOf(classOf[RuntimeException])
    assertThat(retryProbe.invocations.get).isEqualTo(1)
  }

}

/**
 * 被切面拦截的测试 Bean。必须是顶层类（不能是测试类的内部类），
 * 否则会隐式持有外部测试类的引用，Spring 无法实例化。
 */
@Component
class RetryProbe {

  /** 记录方法实际被调用的次数 */
  val invocations = new AtomicInteger()

  /** 始终失败，maxRetry 用默认值 3 */
  @MethodRetry
  def alwaysFail(): String = {
    invocations.incrementAndGet()
    throw new IllegalStateException("故意失败")
  }

  /** 前 failuresBeforeSuccess 次失败，之后成功；maxRetry = 2 */
  @MethodRetry(maxRetry = 2)
  def failTwiceThenSucceed(failuresBeforeSuccess: Int): String = {
    val n = invocations.incrementAndGet()
    if (n <= failuresBeforeSuccess) throw new IllegalStateException(s"第 $n 次失败")
    s"第 $n 次成功"
  }

  /** 始终失败，maxRetry = 0（不重试） */
  @MethodRetry(maxRetry = 0)
  def failWithoutRetry(): String = {
    invocations.incrementAndGet()
    throw new IllegalStateException("故意失败")
  }

}
