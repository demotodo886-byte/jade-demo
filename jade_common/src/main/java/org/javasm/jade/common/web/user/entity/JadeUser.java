package org.javasm.jade.common.web.user.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;


/**
 * @Description 用户实体类
 * @Author chen.yu
 * @Version 1.0
 */
@Data
@TableName("jp_user")
public class JadeUser {
    @TableId(value = "uid", type = IdType.ASSIGN_ID)
    private Long uid;
    @TableField("user_name")
    private String userName;
    @TableField("user_password")
    private String passWord;
    @TableField("is_vaild")
    private Integer isVaild;
    @TableField("reg_time")
    private LocalDateTime reg_time;
    @TableField("login_time")
    private LocalDateTime loginTime;
    @TableField("role_id")
    private Long roleId;
    @TableField("department_id")
    private Long departmentId;
    @TableField("email")
    private String email;
    @TableField("phone")
    private String phone;
    @TableField("head_pic")
    private String headPic;
}
