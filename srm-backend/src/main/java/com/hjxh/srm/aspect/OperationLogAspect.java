package com.hjxh.srm.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hjxh.srm.entity.SysOperLog;
import com.hjxh.srm.service.SysOperLogService;
import com.hjxh.srm.utils.IpUtils;
import com.hjxh.srm.utils.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志切面
 *
 * @author hjxh
 * @date 2024
 */
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private SysOperLogService logService;

    @Autowired
    private ObjectMapper objectMapper;

    // 模块名称映射
    private static final Map<String, String> MODULE_NAMES = new HashMap<>();
    static {
        MODULE_NAMES.put("user", "用户管理");
        MODULE_NAMES.put("role", "角色管理");
        MODULE_NAMES.put("permission", "权限管理");
        MODULE_NAMES.put("dept", "部门管理");
        MODULE_NAMES.put("supplier", "供应商管理");
        MODULE_NAMES.put("purchase", "采购管理");
        MODULE_NAMES.put("contract", "合同管理");
        MODULE_NAMES.put("quality", "质量管理");
        MODULE_NAMES.put("finance", "财务管理");
        MODULE_NAMES.put("system", "系统设置");
        MODULE_NAMES.put("monitor", "系统监控");
        MODULE_NAMES.put("log", "操作日志");
        MODULE_NAMES.put("auth", "认证登录");
        MODULE_NAMES.put("login", "登录登出");
        MODULE_NAMES.put("risk", "风险管理");
        MODULE_NAMES.put("performance", "绩效考核");
        MODULE_NAMES.put("blacklist", "黑名单管理");
        MODULE_NAMES.put("category", "分类管理");
    }

    // 操作类型映射
    private static final Map<String, String> OPERATION_TYPES = new HashMap<>();
    static {
        OPERATION_TYPES.put("add", "新增");
        OPERATION_TYPES.put("create", "新增");
        OPERATION_TYPES.put("save", "新增");
        OPERATION_TYPES.put("update", "修改");
        OPERATION_TYPES.put("edit", "修改");
        OPERATION_TYPES.put("modify", "修改");
        OPERATION_TYPES.put("delete", "删除");
        OPERATION_TYPES.put("remove", "删除");
        OPERATION_TYPES.put("query", "查询");
        OPERATION_TYPES.put("list", "查询");
        OPERATION_TYPES.put("get", "查询");
        OPERATION_TYPES.put("export", "导出");
        OPERATION_TYPES.put("import", "导入");
        OPERATION_TYPES.put("login", "登录");
        OPERATION_TYPES.put("logout", "登出");
        OPERATION_TYPES.put("submit", "提交");
        OPERATION_TYPES.put("approve", "审批");
        OPERATION_TYPES.put("reject", "拒绝");
    }

    /**
     * 切点：所有Controller
     */
    @Pointcut("execution(* com.hjxh.srm.controller.*.*(..))")
    public void controllerPointcut() {}

    /**
     * 环绕通知
     */
    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取方法签名
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        // 获取类名和方法名
        String className = point.getTarget().getClass().getSimpleName();
        String methodName = method.getName();

        // 跳过不需要记录的方法
        if (shouldSkip(className, methodName)) {
            return point.proceed();
        }

        // 获取请求信息
        HttpServletRequest request = getRequest();
        String ip = request != null ? IpUtils.getIpAddr(request) : "未知";

        // 获取当前用户
        Long userId = null;
        String username = "匿名";
        String realName = "匿名";
        try {
            userId = SecurityUtils.getCurrentUserId();
            username = SecurityUtils.getCurrentUsername();
            realName = username; // 简化处理
        } catch (Exception e) {
            // 未登录用户
        }

        // 解析模块和操作
        String[] moduleAndOp = parseModuleAndOperation(className, methodName);
        String module = moduleAndOp[0];
        String operation = moduleAndOp[1];

        // 获取请求参数
        String params = getParams(point);

        // 执行方法
        Object result = null;
        Integer status = 1;
        String errorMsg = null;

        try {
            result = point.proceed();
        } catch (Throwable e) {
            status = 0;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            // 记录日志（异步）
            try {
                SysOperLog log = new SysOperLog();
                log.setModule(module);
                log.setModuleText(getModuleText(module));
                log.setOperationType(operation);
                log.setOperationTypeText(getOperationText(operation));
                log.setTitle(getModuleText(module) + getOperationText(operation));
                log.setMethod(className + "." + methodName);
                log.setRequestMethod(request != null ? request.getMethod() : "未知");
                log.setRequestUrl(request != null ? request.getRequestURI() : "未知");
                log.setRequestParams(params);
                log.setOperatorId(userId);
                log.setOperatorName(realName);
                log.setOperatorUsername(username);
                log.setIpAddress(ip);
                log.setLocation("未知");
                log.setBrowser("未知");
                log.setOs("未知");
                log.setStatus(status);
                log.setStatusText(status == 1 ? "成功" : "失败");
                log.setErrorMsg(errorMsg);
                log.setDuration(duration);
                log.setCreateTime(LocalDateTime.now());
                logService.recordLogAsync(log);
            } catch (Exception e) {
                // 日志记录失败不影响主流程
            }
        }

        return result;
    }

    private boolean shouldSkip(String className, String methodName) {
        // 跳过获取信息类方法
        return methodName.startsWith("get") ||
               methodName.startsWith("list") ||
               methodName.startsWith("page") ||
               methodName.startsWith("check") ||
               methodName.startsWith("export") ||
               methodName.equals("getUserInfo") ||
               methodName.equals("getMenus") ||
               methodName.equals("getPermissions") ||
               methodName.equals("getRoutes") ||
               methodName.equals("getStatistics") ||
               className.equals("SysOnlineController") || // 在线用户控制器不记录日志
               className.equals("SysOperLogController"); // 操作日志控制器不记录日志
    }

    private String[] parseModuleAndOperation(String className, String methodName) {
        String module = "system";
        String operation = "query";

        // 根据类名解析模块
        if (className.contains("Auth")) {
            module = "auth";
        } else if (className.contains("User")) {
            module = "user";
        } else if (className.contains("Role")) {
            module = "role";
        } else if (className.contains("Permission")) {
            module = "permission";
        } else if (className.contains("Dept")) {
            module = "dept";
        } else if (className.contains("Supplier")) {
            module = "supplier";
        } else if (className.contains("Purchase")) {
            module = "purchase";
        } else if (className.contains("Contract")) {
            module = "contract";
        } else if (className.contains("Quality")) {
            module = "quality";
        } else if (className.contains("Finance")) {
            module = "finance";
        } else if (className.contains("Risk")) {
            module = "risk";
        } else if (className.contains("Performance")) {
            module = "performance";
        } else if (className.contains("Blacklist")) {
            module = "blacklist";
        } else if (className.contains("Category")) {
            module = "category";
        } else if (className.contains("Analysis")) {
            module = "system";
        } else if (className.contains("DataFix")) {
            module = "system";
        }

        // 根据方法名解析操作
        if (methodName.startsWith("login")) {
            operation = "login";
        } else if (methodName.startsWith("logout")) {
            operation = "logout";
        } else if (methodName.startsWith("add") || methodName.startsWith("create") || methodName.startsWith("save")) {
            operation = "add";
        } else if (methodName.startsWith("update") || methodName.startsWith("edit") || methodName.startsWith("modify")) {
            operation = "update";
        } else if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            operation = "delete";
        } else if (methodName.startsWith("export")) {
            operation = "export";
        } else if (methodName.startsWith("import")) {
            operation = "import";
        } else if (methodName.startsWith("submit")) {
            operation = "submit";
        } else if (methodName.startsWith("approve")) {
            operation = "approve";
        } else if (methodName.startsWith("reject")) {
            operation = "reject";
        } else if (methodName.startsWith("reset")) {
            operation = "update";
        }

        return new String[]{module, operation};
    }

    private String getParams(ProceedingJoinPoint point) {
        try {
            MethodSignature signature = (MethodSignature) point.getSignature();
            String[] paramNames = signature.getParameterNames();
            Object[] args = point.getArgs();

            if (paramNames == null || args == null) {
                return null;
            }

            Map<String, Object> params = new HashMap<>();
            for (int i = 0; i < paramNames.length; i++) {
                Object arg = args[i];
                // 跳过不需要记录的参数
                if (arg instanceof HttpServletRequest ||
                    arg instanceof HttpServletResponse ||
                    arg instanceof MultipartFile) {
                    continue;
                }
                params.put(paramNames[i], arg);
            }

            if (params.isEmpty()) {
                return null;
            }

            String json = objectMapper.writeValueAsString(params);
            // 限制长度
            if (json.length() > 500) {
                json = json.substring(0, 500) + "...";
            }
            return json;
        } catch (Exception e) {
            return null;
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getRequest() : null;
    }

    private String getModuleText(String module) {
        if (module == null) return "其他";
        return MODULE_NAMES.getOrDefault(module.toLowerCase(), module);
    }

    private String getOperationText(String operation) {
        if (operation == null) return "操作";
        return OPERATION_TYPES.getOrDefault(operation.toLowerCase(), operation);
    }
}
