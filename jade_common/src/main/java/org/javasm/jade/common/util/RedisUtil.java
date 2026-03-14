package org.javasm.jade.common.util;

import lombok.extern.slf4j.Slf4j;
import org.javasm.jade.common.exception.JadeExceptionEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RedisUtil {
    @Resource
    private StringRedisTemplate template;
    private static StringRedisTemplate stringRedisTemplate;


    public static boolean addTokenToRedis(String token, String userId, long expireSeconds) {
            stringRedisTemplate.opsForValue().set(token, userId, expireSeconds, TimeUnit.MILLISECONDS);

        return true;
    }

    public static boolean getIdToRedis(String token) {
        String s = null;
            s = stringRedisTemplate.opsForValue().get(token);

        if (s == null) {
            return false;
        }
        return true;
    }

    public static boolean deleteTokenToRedis(String token) {
            stringRedisTemplate.delete(token);
        return true;
    }

    @PostConstruct
    public void init() {
        stringRedisTemplate = this.template;
    }
}
