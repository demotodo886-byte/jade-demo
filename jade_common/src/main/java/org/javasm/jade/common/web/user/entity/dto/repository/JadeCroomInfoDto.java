package org.javasm.jade.common.web.user.entity.dto.repository;

import lombok.Data;

/**
 * 用于返回数据库部门的会议室Dto实体
 */
@Data
public class JadeCroomInfoDto {

    /**
     * 会议室id
     */
    private String id;

    /**
     * 会议室名
     */
    private String roomName;

}