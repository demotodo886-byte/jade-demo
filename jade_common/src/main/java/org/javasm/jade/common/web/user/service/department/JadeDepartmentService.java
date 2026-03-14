package org.javasm.jade.common.web.user.service.department;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javasm.jade.common.web.user.entity.JadeDepartment;
import org.javasm.jade.common.web.user.entity.vo.user.entity.Dept;

import java.util.List;

public interface JadeDepartmentService extends IService<JadeDepartment> {
    List<Dept> getDepts();
}
