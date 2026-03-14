package org.javasm.jade.common.web.user.dao.department;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.javasm.jade.common.web.user.entity.JadeDepartment;
import org.javasm.jade.common.web.user.entity.vo.user.entity.Dept;

import java.util.List;

public interface JadeDepartmentDao extends BaseMapper<JadeDepartment> {
    List<Dept> getDepts();
}
