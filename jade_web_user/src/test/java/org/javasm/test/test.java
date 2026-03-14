package org.javasm.test;

import org.javasm.jade.common.util.FileNameUtil;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.JadeUserReserveVo;
import org.javasm.jade.common.web.user.entity.vo.user.JadeUserRoleNavVo;
import org.javasm.jade.common.web.user.service.department.JadeDepartmentService;
import org.javasm.jade.common.web.user.service.reserve.JadeCroomService;
import org.javasm.jade.common.web.user.service.user.service.JadeUserService;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;
import java.util.List;

@SpringBootTest
class test {
    @Resource
    JadeUserService jadeUserService;
    @Resource
    JadeDepartmentService jadeDepartmentService;
    @Resource
    JadeCroomService jadeCroomService;
    @Test
    void contextLoads() {
        List<JadeUserRoleNavVo> userPermissions = jadeUserService.getUserPermissions(3l);
        System.out.println(userPermissions);

    }

    @Test
    void addData(){
//        JadeDepartment department = new JadeDepartment();
//        department.setOrganizationName("业务测试部门1");
//
//        department.setPid(1000);
//        JadeDepartment department1 = new JadeDepartment();
//        department1.setOrganizationName("开发测试部门1");
//
//        department1.setPid(2000);
//        JadeDepartment department2 = new JadeDepartment();
//
//        department2.setOrganizationName("接待测试部门1");
//
//        department2.setPid(3000);
//        JadeDepartment department3 = new JadeDepartment();
//
//        department3.setOrganizationName("商用测试部门1");
//        department3.setPid(4000);
//        List<JadeDepartment> department4 = Arrays.asList(department, department1, department2, department3);
//        jadeDepartmentService.saveBatch(department4);


//        List<JadeDepartment> list = jadeDepartmentService.list();
//        List<JadeDepartment> newList = new ArrayList<>();
//        List<JadeDepartment> collect = list.stream().map((de) -> {
//           if(de.getPid() != 0){
//               newList.add(de);
//           }
//            return de;
//        }).collect(Collectors.toList());
//
//        List<JadeCroom> jadeCrooms = new ArrayList<>();
//        newList.stream().map((de)->{
//            JadeCroom jadeCroom = new JadeCroom();
//            jadeCroom.setDeId(de.getId());
//            jadeCroom.setRoomName("多媒体会议室0"+newList.size());
//            jadeCroom.setReservationStatus(0);
//            jadeCroom.setScale(20);
//            jadeCroom.setInfo("初始化");
//            jadeCrooms.add(jadeCroom);
//            return de;
//        }).collect(Collectors.toList());
//        JadeCroom jadeCroom = new JadeCroom();
//        jadeCroom.setDeId(2010239481129807874l);
//        jadeCroom.setRoomName("多媒体会议室0"+"3-1");
//        jadeCroom.setReservationStatus(0);
//        jadeCroom.setScale(20);
//        jadeCroom.setInfo("初始化");
//        jadeCroomService.save(jadeCroom);
    }





}
