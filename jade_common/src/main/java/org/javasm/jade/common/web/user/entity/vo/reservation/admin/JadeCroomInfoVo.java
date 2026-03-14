package org.javasm.jade.common.web.user.entity.vo.reservation.admin;


import lombok.Data;

/**
 * 用于返回部门下的会议室VO实体
 */
@Data
public class JadeCroomInfoVo {

    /**
     * 会议室id
     */
    private String id;

    /**
     * 会议室名
     */
    private String roomName;


}
