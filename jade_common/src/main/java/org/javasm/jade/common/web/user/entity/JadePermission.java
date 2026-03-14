package org.javasm.jade.common.web.user.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("jp_permission")
public class JadePermission {
    // 权限id（主键）
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    // 权限名 - 标注数据库表对应的字段名
    @TableField("permission_name")
    private String permissionName;

    // 权限导航页面
    @TableField("url")
    private String url;

    // 导航图标
    @TableField("icon")
    private String icon;

    @TableField("pid")
    private Long pid;
}
