package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.List;

@Aspect
@Component
@Slf4j
public class AutoFillAspect {
    /**
     * 切入点：匹配mapper包下所有带@AutoFill注解的方法
     */
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void autoFillPointCut() {
    }

    /**
     * 前置通知：方法执行前自动填充字段
     */
    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint) {
        log.info("开始进行自动字段填充...");
        try {
            // 1. 获取操作类型（INSERT/UPDATE）
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
            OperationType operationType = autoFill.value();

            // 2. 获取方法参数（第一个参数为实体/实体列表）
            Object[] args = joinPoint.getArgs();
            if (args == null || args.length == 0) {
                log.warn("自动填充失败：目标方法无参数");
                return;
            }
            Object entity = args[0];

            // 3. 准备填充数据
            LocalDateTime now = LocalDateTime.now();
            Long currentId = BaseContext.getCurrentId();
            if (currentId == null) {
                log.warn("自动填充失败：当前登录用户ID为空");
                return; // 或根据业务抛自定义异常
            }

            // 4. 处理单个实体/集合实体
            if (entity instanceof List) {
                List<?> entityList = (List<?>) entity;
                for (Object item : entityList) {
                    fillEntity(item, operationType, now, currentId);
                }
                log.info("批量填充完成，共处理{}条数据", entityList.size());
            } else {
                fillEntity(entity, operationType, now, currentId);
                log.info("单条数据填充完成：{}", entity.getClass().getSimpleName());
            }
        } catch (Exception e) {
            log.error("自动字段填充异常", e); // 日志记录异常（含堆栈）
            throw new RuntimeException("自动填充字段失败", e); // 抛自定义业务异常（可选）
        }
    }

    /**
     * 核心填充逻辑：通过反射为实体赋值
     */
    // AutoFillAspect.java 中的 fillEntity 方法
    private void fillEntity(Object entity, OperationType operationType, LocalDateTime now, Long currentId) {
        if (entity == null) return;

        try {
            if (operationType == OperationType.INSERT) {
                // 新增：只填充实体类中真正存在的字段
                invokeSetterIfExists(entity, AutoFillConstant.SET_CREATE_TIME, now);
                invokeSetterIfExists(entity, AutoFillConstant.SET_CREATE_USER, currentId);
                invokeSetterIfExists(entity, AutoFillConstant.SET_UPDATE_TIME, now);
                invokeSetterIfExists(entity, AutoFillConstant.SET_UPDATE_USER, currentId);
            } else if (operationType == OperationType.UPDATE) {
                // 更新：只填充实体类中真正存在的字段
                invokeSetterIfExists(entity, AutoFillConstant.SET_UPDATE_TIME, now);
                invokeSetterIfExists(entity, AutoFillConstant.SET_UPDATE_USER, currentId);
            }
        } catch (Exception e) {
            log.error("填充实体失败，但不中断业务", e); // 仅记录日志，不抛异常阻断流程
        }
    }

    // 保留 invokeSetterIfExists 方法（核心：不存在方法不报错）
    private void invokeSetterIfExists(Object entity, String methodName, Object value) {
        try {
            Method method = entity.getClass().getDeclaredMethod(methodName, value.getClass());
            method.setAccessible(true);
            method.invoke(entity, value);
        } catch (NoSuchMethodException e) {
            // 实体没有这个setter，直接跳过，不报错
            log.debug("实体[{}]缺少方法[{}]，跳过填充", entity.getClass().getSimpleName(), methodName);
        } catch (Exception e) {
            log.error("反射赋值失败", e);
        }
    }

    /**
     * 通用反射赋值方法（简化重复代码）
     */
    private void setFieldValue(Object entity, String methodName, Object value) throws NoSuchMethodException, ReflectiveOperationException {
        Method method = entity.getClass().getDeclaredMethod(methodName, value.getClass());
        method.setAccessible(true); // 兼容私有方法（若有）
        method.invoke(entity, value);
    }
}