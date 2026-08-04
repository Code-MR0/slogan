package com.ccb.slogan.aspect;

import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.entity.OperationLog;
import com.ccb.slogan.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper logMapper;

    @Around("@annotation(com.ccb.slogan.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        Object result = pjp.proceed(); // 执行业务方法

        try {
            com.ccb.slogan.annotation.OperationLog opLog =
                    ((MethodSignature) pjp.getSignature())
                            .getMethod().getAnnotation(com.ccb.slogan.annotation.OperationLog.class);
            if (opLog == null) {
                return result;
            }

            OperationLog log = new OperationLog();
            log.setTargetType(opLog.targetType());
            log.setOperationType(opLog.operationType());
            log.setOperatorId(UserContextHolder.getUserId());
            log.setOperatedTime(LocalDateTime.now());

            // targetId 提取顺序:
            // 1. 方法第一个 Long 参数 (updateDesign(id, ...), submitForReview(id) 等)
            // 2. 返回值为实体且有 getId() 时取其 id (createDesign 无 Long 参数 → 从返回值提取)
            Long targetId = null;
            for (Object arg : pjp.getArgs()) {
                if (arg instanceof Long) {
                    targetId = (Long) arg;
                    break;
                }
            }
            if (targetId == null && result != null) {
                try {
                    java.lang.reflect.Method getId = result.getClass().getMethod("getId");
                    Object idVal = getId.invoke(result);
                    if (idVal instanceof Long) targetId = (Long) idVal;
                } catch (Exception ignored) { }
            }
            log.setTargetId(targetId);
            log.setOperationDesc(opLog.targetType() + " " + opLog.operationType());

            logMapper.insert(log);
        } catch (Exception e) {
            log.warn("操作日志记录失败: {}", e.getMessage());
        }

        return result;
    }
}
