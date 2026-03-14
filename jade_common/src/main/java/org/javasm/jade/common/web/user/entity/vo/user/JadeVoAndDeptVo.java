package org.javasm.jade.common.web.user.entity.vo.user;

import lombok.Data;
import org.javasm.jade.common.web.user.entity.JadeDepartment;
import org.javasm.jade.common.web.user.entity.JadeRole;
import org.javasm.jade.common.web.user.entity.vo.user.entity.Dept;

import java.util.List;

/**
 * 用户部门 和 用户权限 的合并返回VO
 */
@Data
public class JadeVoAndDeptVo {
    private List<Dept> jadeDepartmentList;
    private List<JadeRole> jadeRoleList;
}
