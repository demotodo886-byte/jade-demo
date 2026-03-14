package org.javasm.jade.common.web.user.entity.vo.reservation.admin;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 *返回预约信息前端实体Vo
 *
 */
@Data
@ToString
public class JadeReserveInfoVo {

    /**
     * 预约记录id
     */
    private Long id;
    /**
     * 用户名
     */
    private String userName;

    /**
     * 部门名
     */
    private String organization_name;

    /**
     * 预约时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 预约信息
     */
    private String info;


    //预约状态 过期为0  使用中 为 2 已预约 为 1
    // 判定为当前时间 偏移量 +1
    private Integer status;


    //是否可以操作审批
    private Boolean isEnable;

    //审批状态 0审批中 1审批通过 2审批未通过
    private Integer approveStatus;

}
