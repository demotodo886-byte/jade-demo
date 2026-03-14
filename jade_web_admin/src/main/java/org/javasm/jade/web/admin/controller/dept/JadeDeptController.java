package org.javasm.jade.web.admin.controller.dept;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.javasm.jade.common.annotation.Shield;
import org.javasm.jade.common.exception.JadeExceptionEnum;
import org.javasm.jade.common.util.ParmUtils;
import org.javasm.jade.common.util.R;
import org.javasm.jade.common.util.convent.UserVoConvert;
import org.javasm.jade.common.web.user.entity.JadeDepartment;
import org.javasm.jade.common.web.user.entity.JadeRole;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.entity.dto.user.JadeInfoAdminUpdateDto;
import org.javasm.jade.common.web.user.entity.dto.user.JadeUserByLikeSelectInfo;
import org.javasm.jade.common.web.user.entity.vo.user.JadeUserInfoVo;
import org.javasm.jade.common.web.user.entity.vo.user.JadeVoAndDeptVo;
import org.javasm.jade.common.web.user.entity.vo.user.entity.Dept;
import org.javasm.jade.common.web.user.service.department.JadeDepartmentService;
import org.javasm.jade.common.web.user.service.user.service.JadeUserRoleService;
import org.javasm.jade.common.web.user.service.user.service.JadeUserService;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门调度管理员 操作Controller
 */
@RestController
@RequestMapping("/dept_Admin")
public class JadeDeptController {
    @Resource
    JadeUserService jadeUserService;
    @Resource
    JadeUserRoleService jadeUserRoleService;
    @Resource
    JadeDepartmentService jadeDepartmentService;

    //查询所有用户
    @PostMapping("/allUser")
    @Shield
    @Secured({"ROLE_DepartmentOperator","ROLE_Approver"})
    public R getAllUser(@RequestBody JadeUserByLikeSelectInfo jadeUserByLikeSelectInfo) {
        JadeUser jadeUser = new JadeUser();
        //通过模糊条件 查询 没有模糊条件 全部查询
        List<JadeUserInfoVo> collect = jadeUserService.getLikeUsers(jadeUserByLikeSelectInfo);

        //总数
        long total = jadeUserService.count();
        //如果和总数不一样就是不是条件查询 也就返回条件查询条数 如果一样就是全部数 返回总数
        if (total != collect.size()) {
            total = collect.size();
        }
        //定义返回的list+总数map
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("userList", collect);
        resultMap.put("total", total);
        return R.ok(resultMap);
    }


    //查询所有部门和权限
    @GetMapping("/allDR")
    @Shield
    @Secured({"ROLE_DepartmentOperator","ROLE_Approver"})
    public R getAllDeptAndRole() {
        LambdaQueryWrapper<JadeRole> jadeRoleLambdaQueryWrapper = new LambdaQueryWrapper<>();
        //系统管理员无法获取
        jadeRoleLambdaQueryWrapper.ne(JadeRole::getId, 0);
        //同等级不能获取 该部门操作员只能对部门进行操作
        jadeRoleLambdaQueryWrapper.ne(JadeRole::getId, 2);

        LambdaQueryWrapper<JadeDepartment> jadeDepartmentLambdaQueryWrapper = new LambdaQueryWrapper<>();
        //父权限不查询
        jadeDepartmentLambdaQueryWrapper.ne(JadeDepartment::getPid, 0);
        //获取当前所有可获取的权限
        List<JadeRole> list = jadeUserRoleService.list(jadeRoleLambdaQueryWrapper);
        //获取所有部门
        List<Dept> depts = jadeDepartmentService.getDepts();
        JadeVoAndDeptVo deptVo = new JadeVoAndDeptVo();
        deptVo.setJadeRoleList(list);
        deptVo.setJadeDepartmentList(depts);
        return R.ok(deptVo);
    }


    //更新用户身份
    @PutMapping("/updateByRole")
    @Shield
    @Secured({"ROLE_DepartmentOperator"})
    public R updateByRole(@RequestBody JadeInfoAdminUpdateDto jadeInfoAdminUpdateDto) {
        if (!ParmUtils.isVaildata(jadeInfoAdminUpdateDto.getUid(), jadeInfoAdminUpdateDto.getRid())) {
            throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
        }

        if (jadeUserService.getById(jadeInfoAdminUpdateDto.getUid()) == null) {
            throw JadeExceptionEnum.EXCEPTION_BY_NO_USER.getJadeException();
        }
        JadeUser jadeUser = new JadeUser();
        //通过uid更新rid
        jadeUser.setUid(jadeInfoAdminUpdateDto.getUid());
        jadeUser.setRoleId(jadeInfoAdminUpdateDto.getRid());
        jadeUserService.updateById(jadeUser);
        return R.ok();
    }


    //更新用户所在部门
    @PutMapping("/updateByDept")
    @Shield
    @Secured("ROLE_DepartmentOperator")
    public R updateByDept(@RequestBody JadeInfoAdminUpdateDto jadeInfoAdminUpdateDto) {
        if (!ParmUtils.isVaildata(jadeInfoAdminUpdateDto.getUid(), jadeInfoAdminUpdateDto.getDid())) {
            throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
        }

        if (jadeUserService.getById(jadeInfoAdminUpdateDto.getUid()) == null) {
            throw JadeExceptionEnum.EXCEPTION_BY_NO_USER.getJadeException();
        }
        JadeUser jadeUser = new JadeUser();
        //通过uid更新
        jadeUser.setUid(jadeInfoAdminUpdateDto.getUid());
        jadeUser.setDepartmentId(jadeInfoAdminUpdateDto.getDid());
        jadeUserService.updateById(jadeUser);
        return R.ok();
    }


    //更新用户状态 0启动 1无效 禁用
    @PutMapping("/updateByValid")
    @Shield
    @Secured("ROLE_DepartmentOperator")
    public R updateByValid(@RequestBody JadeInfoAdminUpdateDto jadeInfoAdminUpdateDto) {
        if (!ParmUtils.isVaildata(jadeInfoAdminUpdateDto.getUid(), jadeInfoAdminUpdateDto.getIsValid())) {
            throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
        }

        if (jadeUserService.getById(jadeInfoAdminUpdateDto.getUid()) == null) {
            throw JadeExceptionEnum.EXCEPTION_BY_NO_USER.getJadeException();
        }
        JadeUser jadeUser = new JadeUser();
        jadeUser.setUid(jadeInfoAdminUpdateDto.getUid());
        jadeUser.setIsVaild(jadeInfoAdminUpdateDto.getIsValid());
        jadeUserService.updateById(jadeUser);
        return R.ok();
    }


}
