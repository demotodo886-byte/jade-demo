package org.javasm.jade.common.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoder;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.javasm.jade.common.exception.JadeExceptionEnum;

import javax.annotation.Resource;
import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtUtils {
    private static final String jwtKey = "1ozT8BnkD2i/qDBwTylKOYZhtEuK6o13ImHEV98A3eQ=";
    private static final Integer expDay = 7;
    private static final String mapKey = "UID";
    public static final  String SERVER_TOKEN = "key";

    //加密token
    public static String generate(String uid){
        Map<String,Object> stringObjectMap = new HashMap<>();
        stringObjectMap.put(mapKey,uid);
        //现在时间
        Date time = new Date();
        //过期时间
        Date exp = new Date(time.getTime()+ Duration.ofDays(expDay).toMillis());

        SecretKey secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtKey));
        String token = Jwts.builder().addClaims(stringObjectMap)
                .setIssuedAt(time)
                .setExpiration(exp)
                .signWith(secretKey)
                .compact();
        //存入redis 传入过期时间
        RedisUtil.addTokenToRedis(token,uid,exp.getTime());
        return token;
    }
    //重载参数
    public static String generate(Integer uid){
        return generate(uid.toString());
    }
    //解密token
   public static String parseKey(String token){
        //解密的字符串
        String s = null;
        try{
            Jws<Claims> claimsJws = Jwts.parserBuilder().setSigningKey(jwtKey).build().parseClaimsJws(token);
            Claims body = claimsJws.getBody();
            s = body.get(mapKey, String.class);
            //在判断redis中是否存在
            boolean idToRedis = RedisUtil.getIdToRedis(token);
            if(!idToRedis){
                //自动抛出一个异常
                throw new Exception();
            }
        }catch (Exception e){
            throw JadeExceptionEnum.TOKEN_ERROR.getJadeException();
        }

       return s;
   }
    public static String generateKey(){
        //使用加密算法
        SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        String encode = Encoders.BASE64.encode(secretKey.getEncoded());
        return encode;
    }


}
