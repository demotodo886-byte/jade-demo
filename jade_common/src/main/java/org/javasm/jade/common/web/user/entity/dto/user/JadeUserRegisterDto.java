package org.javasm.jade.common.web.user.entity.dto.user;


import lombok.Data;


/**
 *@Description 注册类Dto
 *@Author chen.yu
 *@Version 1.0
 */
@Data
public class JadeUserRegisterDto {
   private String userName;
   private String passWord;
   private String email;
   private String phone;
}
