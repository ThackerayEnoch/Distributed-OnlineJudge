# 使用轻量级的JRE镜像
FROM eclipse-temurin:21-jre

# 添加镜像标签信息
LABEL maintainer="doj-user-service"
LABEL description="DOJ User Service"
LABEL version="1.0"

# 设置工作目录
WORKDIR /app

# 复制已经构建好的JAR文件
COPY target/user-service-1.0-SNAPSHOT.jar user-service.jar

# 暴露端口
EXPOSE 8087

# 运行应用
ENTRYPOINT ["java", "-jar", "user-service.jar"]
