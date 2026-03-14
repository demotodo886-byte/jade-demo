package org.javasm.jade.common.web.user.service.department.imp;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javasm.jade.common.web.user.dao.department.JadeDepartmentDao;
import org.javasm.jade.common.web.user.entity.JadeDepartment;
import org.javasm.jade.common.web.user.entity.vo.user.entity.Dept;
import org.javasm.jade.common.web.user.service.department.JadeDepartmentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JadeDepartmentServiceImp extends ServiceImpl<JadeDepartmentDao,JadeDepartment> implements JadeDepartmentService {

    @Override
    public List<Dept> getDepts() {
        return this.baseMapper.getDepts();
    }
}
