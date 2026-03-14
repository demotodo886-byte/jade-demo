package org.javasm.jade.common.web.user.entity.dto.repository;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据库返回预约记录Dto信息实体
 */
@Data
public class JadeReserveInfoDto {

    /**
     * 预约记录id
     */
    private Long id;
    /**
     * 用户名
     */
    private String userName;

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

    /**
     * 部门名
     */
    private String organization_name;


    /**
     * 审批状态
     */
    private Integer approveStatus;

}