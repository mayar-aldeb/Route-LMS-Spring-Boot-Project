package org.test1.route_lms.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Component
@Aspect
@Slf4j
public class ExecutionLog {
    @Around("execution(* org.test1.route_lms.service..*(..))")
    public Object executeLog(ProceedingJoinPoint jp) throws Throwable {
        String op = jp.getSignature().toShortString();
        long start = System.currentTimeMillis();
        try {
            return jp.proceed();
        }finally {
            long time = System.currentTimeMillis() - start;
            if(time > 500){
                log.warn("{} took longer than 500 ms, execution time: {} ms", op, time);
            }
        }

    }
}
