package com.farm.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class LoginDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 前端选择的登录身份：0=买家 1=农户 2=管理员
     * 必填，用于校验账号与身份是否匹配
     */
    @NotNull(message = "请选择登录身份")
    private Integer role;
}
