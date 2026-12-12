package cn.gulimall.product

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext

/**
 * product 服务启动基线测试：验证 Spring 上下文能否正常启动。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@SpringBootTest
class ProductApplicationTests @Autowired()(context: ApplicationContext) {

  @Test
  @DisplayName("上下文启动成功")
  def contextLoads(): Unit = {
    assertThat(context).isNotNull
  }

}
