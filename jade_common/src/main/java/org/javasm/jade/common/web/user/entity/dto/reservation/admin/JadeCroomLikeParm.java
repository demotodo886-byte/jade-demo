package org.javasm.jade.common.web.user.entity.dto.reservation.admin;

import lombok.Data;

/**
 * 前端会议室查询参数
 */
@Data
public class JadeCroomLikeParm {
    /**
     * 会议室名
     */
    private String roomName;

    /**
     * 部门名·
     */
    private String organizationName;

    /**
     * 当前页数
     */
    private Integer pageNum;

    /**
     * 当前分页显示数量
     */
    private Integer pageSize;


    public Integer getPageNum() {
        if(this.pageNum == null){
            return null;
        }else{
            return (pageNum-1)*pageSize;
        }
    }

    public Integer getPageSize() {
        return pageSize;
    }
}
