package org.javasm.jade.common.web.user.entity.dto.user;

import lombok.Data;

/**
 * 管理员更新信息传递类
 */
@Data
public class JadeInfoAdminUpdateDto {
    private Long uid;
    private Long did;
    private Integer isValid;
    private Long rid;
}