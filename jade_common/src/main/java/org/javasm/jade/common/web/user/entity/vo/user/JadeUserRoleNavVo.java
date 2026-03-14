package org.javasm.jade.common.web.user.entity.vo.user;

import lombok.Data;
import org.javasm.jade.common.web.user.entity.JadePermission;

import java.util.List;

/**
 * 根据返回的权限封装导航
 */
@Data
public class JadeUserRoleNavVo {
    private Integer id;
    // 权限名 - 标注数据库表对应的字段名（若属性名与字段名一致）
    private String permissionName;
    private String icon;
    private List<JadePermission> children;
}