package cn.gulimall.admin.controller

import cn.gulimall.admin.service.{SysCaptchaService, SysLoginService}
import cn.gulimall.core.domain.ResultVo
import cn.gulimall.demo.model.dto.LoginDto
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.{GetMapping, PostMapping, RequestBody, RestController}

/**
 * @author Z
 */
@RestController
class SysLoginController(sysLoginService: SysLoginService,
                         sysCaptchaService: SysCaptchaService) {

  @GetMapping(Array("/code"))
  def captcha(): ResultVo = {
    val resultVo = sysCaptchaService.getCaptcha()
    ResultVo.ok(resultVo)
  }

  @PostMapping(Array("/login"))
  def login(@Validated @RequestBody loginDto: LoginDto): ResultVo = {
    ResultVo.ok(sysLoginService.login(loginDto))
  }

  @PostMapping(Array("/logout"))
  def logout(): ResultVo = {
    ResultVo.ok()
  }


}
