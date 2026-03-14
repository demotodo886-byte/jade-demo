package org.javasm.jade.common.web.user.entity.dto.repository;

import lombok.Data;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.UserTimeReserve;

import java.util.List;

/**
 * 预约时间管理DTO
 */
@Data
public class JadeUserDBReserveDto {
    private String departmentName;
    //会议室id
    private String cId;
    //会议室名
    private String roomName;
    //会议室预约时间段
    private List<UserTimeReserve> times;
}
