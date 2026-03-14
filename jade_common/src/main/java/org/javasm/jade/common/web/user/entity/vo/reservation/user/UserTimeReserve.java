package org.javasm.jade.common.web.user.entity.vo.reservation.user;

import lombok.Data;

import java.time.LocalDateTime;

//用户预约VO、
@Data
public class UserTimeReserve {
    //预约记录id
    private String id;
    //会议室名
    private String roomName;
    //预约状态 过期为0  使用中 为 2 已预约 为 1
    // 判定为当前时间 偏移量 +1
    private Integer status;
    //时间
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    //预约信息
    private String info;

    /**
     * 审批状态
     */
    private Integer approveStatus;
}
