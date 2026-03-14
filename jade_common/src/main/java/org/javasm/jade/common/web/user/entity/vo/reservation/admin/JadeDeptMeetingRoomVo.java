package org.javasm.jade.common.web.user.entity.vo.reservation.admin;


import lombok.Data;

import java.util.List;

/**
 * 前端会议室类VO
 */
@Data
public class JadeDeptMeetingRoomVo {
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
