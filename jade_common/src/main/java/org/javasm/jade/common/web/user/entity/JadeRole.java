package org.javasm.jade.common.web.user.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("jp_role")
public class JadeRole {
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    @TableField(value = "role_name")
    private String roleName;
}
