package org.javasm.jade.common.web.user.entity.dto.reservation.admin;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息查询传入查询参数类
 */
@Data
public class JadeTimeLikeSampleInfo {
    /**
     * 会议室id
     */
    @TableField("cid")
    private Long cid;
    /**
     * 部门id
     */
    private Long did;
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
