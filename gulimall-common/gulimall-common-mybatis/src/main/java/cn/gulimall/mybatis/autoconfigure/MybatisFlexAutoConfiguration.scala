package cn.gulimall.mybatis.autoconfigure

import com.mybatisflex.core.FlexGlobalConfig
import com.mybatisflex.spring.boot.MyBatisFlexCustomizer
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.context.annotation.Bean

/**
 * common-mybatis 的自动配置：通过 MyBatis-Flex 官方提供的 MyBatisFlexCustomizer 扩展点做全局配置。
 * <p>
 * 逻辑删除列统一为 del：实体类中名为 del 的字段自动视为逻辑删除字段，
 * 无需在每个实体上标注 @Column(isLogicDelete = true)。
 * <p>
 * 通过自动装配生效，服务只要依赖 common-mybatis 即可，不依赖启动类的包扫描范围。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@AutoConfiguration
class MybatisFlexAutoConfiguration {

  /**
   * MyBatis-Flex 初始化配置。
   * customize 由 MyBatis-Flex 在启动时调用，时机由框架保证，无需关心执行顺序。
   */
  @Bean
  def logicDeleteCustomizer(): MyBatisFlexCustomizer = (globalConfig: FlexGlobalConfig) => globalConfig.setLogicDeleteColumn("del")

}
