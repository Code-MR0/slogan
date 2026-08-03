package com.ccb.slogan.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.ccb.slogan.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.StringValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class MyBatisPlusConfig {

    private final JwtTokenProvider jwtTokenProvider;

    /** 需要租户隔离的表 */
    private static final String[] TENANT_TABLES = {"tbl_design", "api_design"};

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));

        // 多租户插件
        TenantLineInnerInterceptor tenantInterceptor = new TenantLineInnerInterceptor(new TenantLineHandler() {
            @Override
            public Expression getTenantId() {
                String systemId = getCurrentSystemId();
                if (systemId == null) return new StringValue("SYS_ADMIN");
                return new StringValue(systemId);
            }

            @Override
            public String getTenantIdColumn() {
                return "system_id";
            }

            @Override
            public boolean ignoreTable(String tableName) {
                // 标准数据项和码值全局可见，不需要隔离
                // tbl_field/tbl_index/tbl_design_version 通过 table_design_id 关联，不直接含 system_id
                if ("std_data_item".equalsIgnoreCase(tableName)
                        || "std_code_value".equalsIgnoreCase(tableName)
                        || "sys_user".equalsIgnoreCase(tableName)
                        || "review_record".equalsIgnoreCase(tableName)
                        || "operation_log".equalsIgnoreCase(tableName)
                        || "tbl_field".equalsIgnoreCase(tableName)
                        || "tbl_index".equalsIgnoreCase(tableName)
                        || "tbl_design_version".equalsIgnoreCase(tableName)
                        || "api_message_field".equalsIgnoreCase(tableName)
                        || "api_design_version".equalsIgnoreCase(tableName)) {
                    return true;
                }
                return false;
            }
        });
        interceptor.addInnerInterceptor(tenantInterceptor);

        return interceptor;
    }

    /** 从当前请求的 JWT Token 中获取用户的 systemId */
    private String getCurrentSystemId() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                if (request != null) {
                    String token = jwtTokenProvider.resolveToken(request);
                    if (token != null && jwtTokenProvider.validateToken(token)) {
                        return UserContextHolder.getSystemId();
                    }
                }
            }
        } catch (Exception e) {
            log.debug("获取租户ID失败: {}", e.getMessage());
        }
        // 回退到 ThreadLocal（测试/非 HTTP 场景）
        return UserContextHolder.getSystemId();
    }
}
