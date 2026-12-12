package cn.gulimall.admin

import cn.gulimall.core.aop.MethodLogAspect
import cn.gulimall.core.aop.MethodRetryAspect
import cn.gulimall.core.autoconfigure.CoreAutoConfiguration
import cn.gulimall.core.utils.SpringUtils
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext

/**
 * admin 服务启动基线测试：验证 Spring 上下文能启动，以及公共模块的自动装配是否生效。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@SpringBootTest
class AdminApplicationTests @Autowired()(context: ApplicationContext) {

  @Test
  @DisplayName("上下文启动成功")
  def contextLoads(): Unit = {
    assertThat(context).isNotNull
  }

  @Test
  @DisplayName("common-core 自动配置类已注册")
  def coreAutoConfigurationIsRegistered(): Unit = {
    assertThat(context.getBeanNamesForType(classOf[CoreAutoConfiguration])).hasSize(1)
  }

  @Test
  @DisplayName("common-core 的 AOP 切面已注册为 Bean")
  def coreAspectsAreRegistered(): Unit = {
    assertThat(context.getBeanNamesForType(classOf[MethodLogAspect])).hasSize(1)
    assertThat(context.getBeanNamesForType(classOf[MethodRetryAspect])).hasSize(1)
  }

  @Test
  @DisplayName("common-core 的 SpringUtils 已注册为 Bean")
  def springUtilsIsRegistered(): Unit = {
    assertThat(context.getBeanNamesForType(classOf[SpringUtils])).hasSize(1)
  }

}
