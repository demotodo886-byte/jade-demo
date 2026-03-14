package org.javasm.jade.common.web.user.entity.dto.repository;

import lombok.Data;
import org.javasm.jade.common.web.user.entity.JadePermission;

import java.util.List;

/**
 * 数据库权限封装导航Dto
 */
@Data
public class JadeUserRoleNavDto {
    private Integer id;
    // 权限名 - 标注数据库表对应的字段名（若属性名与字段名一致）
    private String permissionName;
    private String icon;
    private List<JadePermission> children;
}