package org.javasm.jade.common.config;


import org.javasm.jade.common.exception.JadeException;
import org.javasm.jade.common.util.R;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;

@RestControllerAdvice
public class JadeExceptionAdvice {
    @ExceptionHandler(JadeException.class)
    public R adviceExcetpion(JadeException e){
        return R.error(e);
    }
//数据库异常
    @ExceptionHandler(SQLException.class)
    public R adviceExcetpion2(SQLException e){
        return R.error(new JadeException(e.getMessage(),"E-0000-0000"));
    }
}
