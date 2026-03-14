package org.javasm.jade.common.web.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("jp_croom_time")
public class JadeCroomTime {

    /**
     * 预约表id
     */
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
     * 会议室id
     */
    @TableField("cid")
    private Long cid;

    /**
     * 用户id
     */
    @TableField("uid")
    private Long uid;

    /**
     * 预约时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 备注信息
     */
    @TableField("info")
    private String info;


    /**
     * 预约状态 0审批中 1审批通过 2审批未通过
     */
    @TableField("status")
    private Integer status;
}
