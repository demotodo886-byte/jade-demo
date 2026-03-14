package org.javasm.jade.common.web.user.entity.dto.repository;

import lombok.Data;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeCroomInfoVo;

import java.util.List;

/**
 * 数据库会议室类Dto
 */
@Data
public class JadeDeptMeetingRoomDto {
    /**
     * 部门id
     */
    private String did;
    /**
     * 部门名
     */
    private String dName;
    /**
     * 部门拥有的会议室列表
     */
    private List<JadeCroomInfoVo> jadeCroomList;
}
