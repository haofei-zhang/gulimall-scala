package cn.gulimall.admin.service

import cn.gulimall.demo.model.vo.VerifyCodeResultVo

/**
 *
 * @author Z
 * @since 2024/5/19 下午3:34
 */
trait SysCaptchaService {

  def getCaptcha(): VerifyCodeResultVo

}
