package com.carrental.backend.dto;

import jakarta.validation.constraints.*;

public class ManagerAccountCreateRequest {

    @NotBlank(message = "登录账号不能为空")
    @Size(max = 30, message = "登录账号最多30个字符")
    private String loginAccount;

    @NotBlank(message = "登录密码不能为空")
    @Size(min = 6, max = 30, message = "密码长度必须在6-30个字符之间")
    private String loginPassword;

    @Min(value = 1, message = "权限值必须为1或2")
    @Max(value = 2, message = "权限值必须为1或2")
    private Integer privilege;

    public String getLoginAccount() {
        return loginAccount;
    }

    public void setLoginAccount(String loginAccount) {
        this.loginAccount = loginAccount;
    }

    public String getLoginPassword() {
        return loginPassword;
    }

    public void setLoginPassword(String loginPassword) {
        this.loginPassword = loginPassword;
    }

    public Integer getPrivilege() {
        return privilege;
    }

    public void setPrivilege(Integer privilege) {
        this.privilege = privilege;
    }
}