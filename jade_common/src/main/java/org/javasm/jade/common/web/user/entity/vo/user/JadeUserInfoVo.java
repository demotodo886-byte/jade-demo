package org.javasm.jade.common.web.user.entity.vo.user;


import lombok.Data;

import java.time.LocalDateTime;

/**
 * 负责给前端穿必要的用户信息用于渲染
 */
@Data
public class JadeUserInfoVo {
    private Long uid;
    private String userName;
    private LocalDateTime loginTime;
    private String departmentId;
    private String email;
    private String phone;
    private String headPic;
    private Long roleId;
    private String roleName;
    private Integer isVaild;
}
