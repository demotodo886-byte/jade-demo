package org.javasm.jade.common.web.user.service.details;

import org.javasm.jade.common.web.user.entity.JadeRole;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.service.user.service.JadeUserRoleService;
import org.javasm.jade.common.web.user.service.user.service.JadeUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class DetailsServiceByJade implements UserDetailsService {

    @Resource
    JadeUserService jadeUserService;
    private static final Logger log = LoggerFactory.getLogger(DetailsServiceByJade.class);
    @Resource
    JadeUserRoleService jadeUserRoleService;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        JadeUser jadeUser = new JadeUser();
        jadeUser.setUserName(username);
        JadeUser jadeUserByObj = jadeUserService.getJadeUserByObj(jadeUser);
        if(jadeUserByObj == null){
            throw new UsernameNotFoundException("用户找不到");
        }
        //创建权限列表
        List<GrantedAuthority> grantedAuthorityList = new ArrayList<>();
        //添加权限名
        grantedAuthorityList.add(new SimpleGrantedAuthority("ROLE_"+jadeUserRoleService.getById(jadeUserByObj.getRoleId()).getRoleName()));
        return new User(jadeUserByObj.getUserName(),jadeUserByObj.getPassWord(),grantedAuthorityList);
    }
}
