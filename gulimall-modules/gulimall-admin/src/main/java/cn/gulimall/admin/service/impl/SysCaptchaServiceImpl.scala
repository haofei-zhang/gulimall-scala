package cn.gulimall.admin.service.impl

import cn.gulimall.admin.mapper.SysCaptchaMapper
import cn.gulimall.admin.service.SysCaptchaService
import cn.gulimall.core.service.impl.ServiceImpl
import cn.gulimall.demo.model.po.SysCaptcha
import cn.gulimall.demo.model.vo.VerifyCodeResultVo
import cn.hutool.core.codec.Base64
import cn.hutool.core.util.IdUtil
import com.google.code.kaptcha.impl.DefaultKaptcha
import org.springframework.stereotype.Service

import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

/**
 *
 * @author Z
 * @since 2024/5/19 下午3:35
 */
@Service
class SysCaptchaServiceImpl(sysCaptchaMapper: SysCaptchaMapper,
                            defaultKaptcha: DefaultKaptcha) extends ServiceImpl with SysCaptchaService{

  override def getCaptcha(): VerifyCodeResultVo = {
    val resultVo = new VerifyCodeResultVo()
    resultVo.setEnable(true)
    val uuid = IdUtil.simpleUUID()
    val code = defaultKaptcha.createText()

    val bufferedImage = defaultKaptcha.createImage(code)
    val outputStream = new ByteArrayOutputStream()
    ImageIO.write(bufferedImage, "jpg", outputStream)
    val img = Base64.encode(outputStream.toByteArray)

    saveCode(uuid, code)

    resultVo.setImg(img)
    resultVo.setUuid(uuid)
    resultVo
  }

  def saveCode(uuid: String, code: String): Unit = {
    val captcha = new SysCaptcha()
    captcha.setUuid(uuid)
    captcha.setCode(code)
    sysCaptchaMapper.insert(captcha)
  }
}
