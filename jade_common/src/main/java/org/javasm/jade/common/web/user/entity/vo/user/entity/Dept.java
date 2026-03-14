package org.javasm.jade.common.web.user.entity.vo.user.entity;

import lombok.Data;

import java.util.List;

/**
 * 部门返回类实体 用于VO模型
 */
@Data
public class Dept {
    /**
     * 部门id
     */
    private String id;
    /**
     * 父部门id
     */
   private String pid;
    /**
     * 部门名
     */
    private String organizationName;
    /**
     * 子部门的列表
     */
    private List<Dept> childrenDeptList;
}
