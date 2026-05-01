# ============================================
# SRM 后端 Dockerfile
# Spring Boot 3.2.5 + Java 17
# ============================================

FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="SRM Team <srm@hjxh.com>"
LABEL description="皇家小虎SRM供应商关系管理系统后端"
LABEL version="1.0.0"

WORKDIR /app

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 安装 wget 用于健康检查
RUN apk add --no-cache wget

# 复制本地已编译的jar包
COPY target/srm-backend-1.0.0.jar app.jar

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
  CMD wget -qO- http://localhost:8080/api/actuator/health || exit 1

EXPOSE 8080

ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:docker}", \
  "-Dspring.redis.host=srm-redis", \
  "-jar", "app.jar"]
