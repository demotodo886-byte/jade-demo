package org.javasm.jade.common.web.user.service.user.service.imp;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javasm.jade.common.web.user.dao.user.JadeRoleDao;
import org.javasm.jade.common.web.user.entity.JadeRole;
import org.javasm.jade.common.web.user.service.user.service.JadeUserRoleService;
import org.springframework.stereotype.Service;

@Service
public class JadeUserServiceRoleImp extends ServiceImpl<JadeRoleDao, JadeRole> implements JadeUserRoleService {
}
