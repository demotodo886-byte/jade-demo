package org.javasm.jade.web.user.controller;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.javasm.jade.common.annotation.Shield;
import org.javasm.jade.common.exception.JadeExceptionEnum;
import org.javasm.jade.common.util.JwtUtils;
import org.javasm.jade.common.util.ParmUtils;
import org.javasm.jade.common.util.R;
import org.javasm.jade.common.util.RedisUtil;
import org.javasm.jade.common.util.convent.UserDtoConvert;
import org.javasm.jade.common.util.convent.UserVoConvert;
import org.javasm.jade.common.util.convent.entity.repositoryDto;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeUserRoleNavDto;
import org.javasm.jade.common.web.user.entity.dto.user.JadeUserLoginDto;
import org.javasm.jade.common.web.user.entity.dto.user.JadeUserRegisterDto;
import org.javasm.jade.common.web.user.entity.vo.user.JadeUserInfoVo;
import org.javasm.jade.common.web.user.entity.vo.user.JadeUserRoleNavVo;
import org.javasm.jade.common.web.user.service.user.service.JadeUserRoleService;
import org.javasm.jade.common.web.user.service.user.service.JadeUserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description 注册 登录 登出控制层
 * @Author chen.yu
 * @Version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/UserFlow")
public class UserFlowController {

    @Resource
    AuthenticationManager authenticationManager;

    /**
     * 自动注入 User服务实现类
     */
    @Resource
    JadeUserService jadeUserService;

    /**
     * 自动注入User权限名获取服务实现类
     */
    @Resource
    JadeUserRoleService jadeUserRoleService;
    Logger logger = LogManager.getLogger(UserFlowController.class);

    /**
     * 获得请求体
     */
    @Resource
    HttpServletRequest request;

    /**
     * 用户注册
     *
     * @param jadeUserRegisterDto 用户注册dto
     * @return
     */
    @PutMapping("/register")
    @Transactional
    public R register(@RequestBody JadeUserRegisterDto jadeUserRegisterDto) {
        if (!ParmUtils.isVaildata(jadeUserRegisterDto)) {
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        } else if (jadeUserService.checkUserName(jadeUserRegisterDto.getUserName()) != null) {
            throw JadeExceptionEnum.EXCEPTION_BY_DUPLICATE_EXCEPTION.getJadeException();
        }
        JadeUser jadeUser = UserDtoConvert.toJadeUserConvertByRegister(jadeUserRegisterDto);
        boolean save = jadeUserService.save(jadeUser);
        if (save == false) {
            throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
        }
        return R.ok();
    }

    /**
     * 用户登录
     *
     * @param jadeUserLoginDto 用户登录dto
     * @return
     */
    @PostMapping("/login")
    public R login(@RequestBody JadeUserLoginDto jadeUserLoginDto) {
        if (!ParmUtils.isVaildata(jadeUserLoginDto.getUserName(), jadeUserLoginDto.getPassWord())) {
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }

        JadeUser jadeUser = new JadeUser();
        jadeUser.setUserName(jadeUserLoginDto.getUserName());
        jadeUser.setPassWord(jadeUserLoginDto.getPassWord());
        JadeUser jadeUserByObj = jadeUserService.getJadeUserByObj(jadeUser);
        JadeUserInfoVo convertJadeUserInfo = UserVoConvert.toConvertJadeUserInfo(jadeUserByObj);
        /**
         * 注入返回vo 身份名
         */
        String roleName = jadeUserRoleService.getById(jadeUserByObj.getRoleId()).getRoleName();
        convertJadeUserInfo.setRoleName(roleName);

        return R.ok(convertJadeUserInfo);
    }

    @PostMapping("/loginByToken")
    public ResponseEntity<JadeUserInfoVo> loginByToken(@RequestBody JadeUserLoginDto jadeUserLoginDto) {
//        logger.debug("开发阶段日志");
//        logger.info("开发");
//        logger.error("开发");
//        logger.warn("开发");
        String token = request.getHeader(JwtUtils.SERVER_TOKEN);
        //有token
        /**
         * token有效
         * token过期
         */
        //没有token
        /**
         * 重新登陆生成token返回
         */
        //token == "" 或者 token为null的判断
        JadeUserInfoVo jadeUserInfoVo = null;
        String responseToken = null;
        if (!ParmUtils.isVaildata(token)) {
            R loginUserResult = login(jadeUserLoginDto);
            if (!(loginUserResult.getData() == null)) {
                jadeUserInfoVo = (JadeUserInfoVo) loginUserResult.getData();
                responseToken = JwtUtils.generate(String.valueOf(jadeUserInfoVo.getUid()));
            } else {
                throw JadeExceptionEnum.EXCEPTION_BY_INVALID_CREDENTIALS.getJadeException();
            }
        } else {
            String s = JwtUtils.parseKey(token);
            JadeUser byId = jadeUserService.getById(s);
            jadeUserInfoVo = UserVoConvert.toConvertJadeUserInfo(byId);
            /**
             * 注入返回vo 身份名
             */
            String roleName = jadeUserRoleService.getById(jadeUserInfoVo.getRoleId()).getRoleName();
            jadeUserInfoVo.setRoleName(roleName);
        }
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(JwtUtils.SERVER_TOKEN, responseToken);
        httpHeaders.add("Access-Control-Expose-Headers", JwtUtils.SERVER_TOKEN);
        return new ResponseEntity<>(jadeUserInfoVo, httpHeaders, HttpStatus.OK);
    }

    /**
     * 用户登出
     *
     * @return
     */
    @GetMapping("/logout")
    public R logout() {
        //获取当前header中的token
        String token = request.getHeader(JwtUtils.SERVER_TOKEN);
        //主动失效Redis中token
        RedisUtil.deleteTokenToRedis(token);
        return R.ok();
    }

    /**
     * 根据用户权限 生成导航页面
     *
     * @param uid 用户id
     * @return
     */
    @GetMapping("/user-nav-list/{uid}")
    @Shield
    public R getJadeUserNavList(@PathVariable("uid") Long uid) {
        if (uid == null) {
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        JadeUser byId = jadeUserService.getById(uid);
        if (byId == null) {
            return R.ok();
        }
        Long roleId = byId.getRoleId();
        //数据库取值
        List<JadeUserRoleNavVo> userPermissions = jadeUserService.getUserPermissions(roleId);

        if (userPermissions == null || userPermissions.size() == 0) {
            throw JadeExceptionEnum.EXCEPTION_BY_NO_PERMISSIONS.getJadeException();
        } else {
            return R.ok(userPermissions);
        }
    }

}
