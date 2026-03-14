package org.javasm.jade.common.web.user.entity.dto.reservation.admin;

import lombok.Data;

/**
 * 添加会议室dto
 */
@Data
public class JadeCroomSampleInfo {
    /**
     * 部门id
     */
    private Long deId;
    /**
     * 会议室名
     */
    private String roomName;
    /**
     * 会议室备注信息
     */
    private String info;

}
