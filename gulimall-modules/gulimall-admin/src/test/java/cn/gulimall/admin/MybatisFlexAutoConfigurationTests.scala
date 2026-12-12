package cn.gulimall.admin

import com.mybatisflex.core.FlexGlobalConfig
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

/**
 * common-mybatis 自动装配验证（配置层）：MyBatis-Flex 的全局配置已按公共模块的约定生效。
 * <p>
 * 删除行为（逻辑删除是否真的执行 UPDATE）需要在带 del 字段的实体上验证，见 product 模块的测试。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@SpringBootTest
class MybatisFlexAutoConfigurationTests {

  @Test
  @DisplayName("逻辑删除列已配置为 del")
  def logicDeleteColumnIsDel(): Unit = {
    assertThat(FlexGlobalConfig.getDefaultConfig.getLogicDeleteColumn).isEqualTo("del")
  }

}
