#!/bin/bash

set -e

# 当前脚本目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# 项目根目录
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
# Vue 前端部署目录
WEB_ROOT="$PROJECT_DIR/dist"

IMAGE="thackerayenoch/doj:frontend"

echo "========== 检查前端镜像更新: $(date) =========="

# 1. 获取本地旧镜像 ID
OLD_IMAGE_ID=$(docker images -q "$IMAGE" | head -n 1)

# 2. 拉取最新镜像
echo "正在拉取最新镜像: $IMAGE..."
docker pull "$IMAGE" >/dev/null

# 3. 获取新镜像 ID
NEW_IMAGE_ID=$(docker images -q "$IMAGE" | head -n 1)

# 4. 对比逻辑
if [ -n "$OLD_IMAGE_ID" ] && [ "$OLD_IMAGE_ID" == "$NEW_IMAGE_ID" ]; then
    echo "镜像未变更，无需执行更新。"
    exit 0
fi

echo "检测到新镜像，开始部署流程..."

# 5. 更新前端文件
echo "[1/3] 清理旧目录..."
rm -rf "${WEB_ROOT:?}"/*
mkdir -p "$WEB_ROOT"

echo "[2/3] 同步最新文件..."
# 使用 tar 流传输来同步文件
docker run --rm "$IMAGE" tar -C /frontend -cf - . | tar -xf - -C "$WEB_ROOT"

echo "[3/3] 部署完成。"
echo "========== 前端更新已完成: $(date) =========="