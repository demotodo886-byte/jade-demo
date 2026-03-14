package org.javasm.jade.common.web.user.entity.dto.user;

import lombok.Data;

import java.util.List;

//负责查询模糊属性或者传递查询数据使用
@Data
public class JadeUserSampleInfo {
    private Long uid;
    private String userName;
    private String email;
    private String phone;

}
