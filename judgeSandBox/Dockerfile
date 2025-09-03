# 使用轻量级的Linux镜像
FROM ubuntu:22.04

# 添加镜像标签信息
LABEL maintainer="doj-judge-sandbox"
LABEL description="DOJ Judge Sandbox"
LABEL version="1.8.0"

# 设置工作目录
WORKDIR /app

# 安装必要的运行时依赖
RUN apt-get update && \
    apt-get install -y \
    gcc \
    g++ \
    golang-go \
    python3 \
    python3-pip \
    openjdk-11-jdk \
    libc6-dev \
    libstdc++6 \
    && rm -rf /var/lib/apt/lists/*

# 复制沙箱可执行文件
COPY Sandbox-amd64-v1.8.0 /app/sandbox
# 创建挂载点目录
RUN mkdir -p /home/thackerayenoch/oj && \
    chown -R 1000:1000 /home/thackerayenoch/oj && \
    chmod +x /app/sandbox
EXPOSE 5050 5051 5052

# 运行沙箱服务
ENTRYPOINT ["/app/sandbox"]
