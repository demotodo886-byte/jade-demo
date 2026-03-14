package org.javasm.jade.common.web.user.entity.dto.user;

import lombok.Data;

import java.util.List;

//负责查询模糊属性或者传递查询数据使用
@Data
public class JadeUserByLikeSelectInfo {
    private Long uid;
    private String userName;
    private String email;
    private String phone;
    //用于传递模糊查询
    private List<Long> departmentIds;
    private List<Long> roleIds;
    //页数
    private Integer pageNum;
    //每页条目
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
