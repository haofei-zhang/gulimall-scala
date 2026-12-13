package cn.gulimall.web.autoconfigure

import cn.dev33.satoken.exception.SaTokenException
import cn.gulimall.web.handler.SaTokenExceptionHandler
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.{ConditionalOnClass, ConditionalOnMissingBean}
import org.springframework.context.annotation.Bean

/**
 * common-web 的自动配置：类路径里有 Sa-Token 时，注册 Sa-Token 鉴权异常处理。
 * <p>
 * sa-token-core 是 common-web 的 optional 依赖，所以条件直接标在本类上：
 * 类路径里没有 Sa-Token 时，本配置整个不加载。
 * 服务里自己注册了 SaTokenExceptionHandler 时，这里让位。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@AutoConfiguration
@ConditionalOnClass(Array(classOf[SaTokenException]))
class SaTokenExceptionAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean(Array(classOf[SaTokenExceptionHandler]))
  def saTokenExceptionHandler(): SaTokenExceptionHandler = new SaTokenExceptionHandler

}
