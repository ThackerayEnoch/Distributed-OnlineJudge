# 使用轻量级的JRE镜像
FROM eclipse-temurin:21-jre AS build

# 添加镜像标签信息
LABEL maintainer="doj-gateway-server"
LABEL description="DOJ Gateway Server"
LABEL version="1.0"

# 设置工作目录
WORKDIR /app

# 复制已经构建好的JAR文件
COPY target/gateway-server-1.0-SNAPSHOT.jar gateway-server.jar

# 暴露端口
EXPOSE 8080

# 运行应用
ENTRYPOINT ["java", "-jar", "gateway-server.jar"]
