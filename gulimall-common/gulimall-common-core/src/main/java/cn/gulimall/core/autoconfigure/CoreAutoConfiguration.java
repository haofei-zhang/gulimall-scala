package cn.gulimall.core.autoconfigure;

import cn.gulimall.core.aop.MethodLogAspect;
import cn.gulimall.core.aop.MethodRetryAspect;
import cn.gulimall.core.utils.SpringUtils;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * common-core 的自动配置。
 * <p>
 * 把本模块里需要注册为 Bean 的组件通过 {@link Import} 导入，
 * 这样服务只要依赖 common-core 即可生效，不依赖启动类的包扫描范围。
 * <p>
 * 注意：这里不要使用 @ComponentScan，被导入的类上也不要再标 @Component，
 * 避免与组件扫描重复注册（参见 Spring Boot 文档「Locating Auto-configuration Candidates」）。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@AutoConfiguration
@Import({MethodLogAspect.class, MethodRetryAspect.class, SpringUtils.class})
public class CoreAutoConfiguration {

}
