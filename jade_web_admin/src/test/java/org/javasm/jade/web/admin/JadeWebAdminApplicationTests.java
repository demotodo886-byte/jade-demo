package org.javasm.jade.web.admin;

import org.javasm.jade.common.util.JwtUtils;
import org.javasm.jade.common.web.user.entity.JadeCroomTime;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeReserveInfoDto;
import org.javasm.jade.common.web.user.entity.dto.reservation.admin.JadeTimeLikeSampleInfo;
import org.javasm.jade.common.web.user.entity.dto.user.JadeUserSampleInfo;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeReserveInfoVo;
import org.javasm.jade.common.web.user.entity.vo.user.entity.Dept;
import org.javasm.jade.common.web.user.service.department.JadeDepartmentService;
import org.javasm.jade.common.web.user.service.reserve.JadeCroomTimeService;
import org.javasm.jade.common.web.user.service.user.service.JadeUserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
class JadeWebAdminApplicationTests {
    @Resource
    JadeDepartmentService jadeDepartmentService;

    @Resource
    JadeUserService jadeUserService;
   @Resource
    PasswordEncoder passwordEncoder;
    @Resource
    JadeCroomTimeService jadeCroomTimeService;
    @Test
    void testGetDepts() {
        List<Dept> depts = jadeDepartmentService.getDepts();
        System.out.println(depts);

    }

    @Test
    void testGetAdminReserve(){
        JadeTimeLikeSampleInfo jadeReserveInfoDto = new JadeTimeLikeSampleInfo();
        jadeReserveInfoDto.setPageNum(1);
        jadeReserveInfoDto.setPageSize(5);
        List<JadeReserveInfoVo> reserveInfoList = jadeCroomTimeService.getReserveInfoList(jadeReserveInfoDto);
        System.out.println(reserveInfoList);
    }

    @Test
    void testJwt(){
        String hello = JwtUtils.generate("hello");
        System.out.println(hello);
        String hello2 = JwtUtils.parseKey(hello);
        System.out.println(hello2);

    }

    // 批量更新脚本（仅执行一次）
    @Test
    public void encryptAllPassword() {
        List<JadeUser> userList = jadeUserService.list();
        for (JadeUser user : userList) {
            // 对明文密码加密
            String encryptedPwd = passwordEncoder.encode(user.getPassWord());
            user.setPassWord(encryptedPwd);
            jadeUserService.updateById(user);
        }

    }
}

