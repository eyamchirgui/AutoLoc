package tn.esprit.autoloc.aop;

import java.util.Arrays;
import java.util.Collection;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class ServiceLoggingAspect {

    @Pointcut("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void serviceMethods() {
    }

    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("[AOP @Before] Entrée dans {}.{}() | arguments={}",
                className(joinPoint),
                methodName(joinPoint),
                Arrays.toString(joinPoint.getArgs()));
    }

    @Around("serviceMethods()")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {
        long startNs = System.nanoTime();
        try {
            Object result = pjp.proceed();
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
            log.info("[AOP @Around] {}.{}() exécutée en {} ms",
                    className(pjp),
                    methodName(pjp),
                    elapsedMs);
            return result;
        } catch (Throwable ex) {
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
            log.warn("[AOP @Around] {}.{}() interrompue après {} ms ({})",
                    className(pjp),
                    methodName(pjp),
                    elapsedMs,
                    ex.getClass().getSimpleName());
            throw ex;
        }
    }

    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("[AOP @AfterReturning] {}.{}() a retourné : {}",
                className(joinPoint),
                methodName(joinPoint),
                formatResult(result));
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        log.error("[AOP @AfterThrowing] Exception dans {}.{}() -> {} : {}",
                className(joinPoint),
                methodName(joinPoint),
                ex.getClass().getSimpleName(),
                ex.getMessage());
    }

    @After("serviceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        log.info("[AOP @After] Sortie de {}.{}()",
                className(joinPoint),
                methodName(joinPoint));
    }

    private String className(JoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringType().getSimpleName();
    }

    private String methodName(JoinPoint joinPoint) {
        return joinPoint.getSignature().getName();
    }

    private String formatResult(Object result) {
        if (result == null) {
            return "void/null";
        }
        if (result instanceof Collection<?> collection) {
            return collection.getClass().getSimpleName() + "(size=" + collection.size() + ")";
        }
        return String.valueOf(result);
    }
}
