# 多阶段构建 - 支持ARM64和AMD64架构
# 基础镜像均为官方多架构镜像，支持 linux/amd64, linux/arm64

# 构建阶段 - node:20-alpine 官方镜像支持多架构
FROM node:20-alpine AS builder

WORKDIR /app

# 复制package.json并安装依赖
COPY package*.json ./
RUN npm install

# 复制源代码并构建
COPY . .
RUN npm run build

# 运行阶段 - nginx:alpine 官方镜像支持多架构
FROM nginx:alpine

# 复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制nginx配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 暴露端口
EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
