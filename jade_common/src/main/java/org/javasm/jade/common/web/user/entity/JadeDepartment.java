package org.javasm.jade.common.web.user.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

/**
 * 部门实体类
 * 对应数据库表：jp_department
 */
@Data
@TableName("jp_department")
public class JadeDepartment {
    /**
     * 部门id 自我设置
     */
    @TableId(value = "id",type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 部门名·
     */
    @TableField("organization_name")
    private String organizationName;

    /**
     * 父部门
     */
    @TableField("pid")
    private Integer pid;


    /**
     * 是否删除 1删除 0正常
     */
    @TableField("is_delete")
    @TableLogic
    private Integer isDelete;
}