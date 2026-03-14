package org.javasm.jade.common.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 自定义异常类
 */
@AllArgsConstructor
@Data
public class JadeException extends RuntimeException{
    String msg;
    String errorCode;
}
