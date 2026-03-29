package com.farm.dto;
import lombok.Data;
@Data
public class UserUpdateDTO {
    private String realName;
    private String phone;
    private String email;
    private String avatar;
    private String address;
    private String description;
    private String oldPassword;
    private String newPassword;
}
