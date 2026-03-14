package org.javasm.jade.common.web.user.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会议室实体类
 * 对应数据库表：jp_croom
 */
@Data
@TableName("jp_croom")
public class JadeCroom {
    /**
     * 会议室主键ID（自增）
     */
    @TableId(value = "id", type=IdType.ASSIGN_ID)
    private Long id;

    /**
     * 部门id
     */
    @TableField("deid")
    private Long deId;

    /**
     * 会议室名
     */
    @TableField("c_room_name")
    private String roomName;

    /**
     * 会议室预约状态
     * 0：空闲
     * 1：预约
     * 2：维护
     */
    @TableField("reservation_status")
    private Integer reservationStatus;



    /**
     * 最后一次预约时间
     */
    @TableField("last_time")
    private LocalDateTime lastTime;

    /**
     * 预约过期时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 会议室备注信息
     */
    @TableField("info")
    private String info;


    /**
     * 是否删除 1删除 0正常
     */
    @TableField("is_delete")
    @TableLogic
    private Integer isDelete;
}