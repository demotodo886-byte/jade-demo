package org.javasm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
public class JadeWebAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(JadeWebAdminApplication.class, args);
    }

}
