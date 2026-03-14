package org.javasm.jade.common.annotation;

import javax.annotation.security.RunAs;
import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Shield {
}
