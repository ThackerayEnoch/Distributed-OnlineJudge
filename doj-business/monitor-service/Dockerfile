# 使用轻量级的JRE镜像
FROM eclipse-temurin:21-jre

# 添加镜像标签信息
LABEL maintainer="doj-monitor-service"
LABEL description="DOJ Monitor Service"
LABEL version="1.0"

# 设置工作目录
WORKDIR /app

# 复制已经构建好的JAR文件
COPY target/monitor-service-1.0-SNAPSHOT.jar monitor.jar

# 暴露端口
EXPOSE 8085

# 运行应用
ENTRYPOINT ["java", "-jar", "monitor.jar"]
