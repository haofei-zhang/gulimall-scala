package cn.gulimall.demo.model.vo;

import lombok.Data;

/**
 * @author zhanghaofei
 * Create at 2026/1/12
 */
@Data
public class VerifyCodeResultVo {

    /**
     * 启用状态
     */
    private Boolean enable;

    /**
     * 随机uuid
     */
    private String uuid;

    /**
     * 图片base64
     */
    private String img;

}
