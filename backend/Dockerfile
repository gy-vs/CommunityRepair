# 多阶段构建 - 支持ARM64和AMD64架构
# 基础镜像均为官方多架构镜像，支持 linux/amd64, linux/arm64

# 构建阶段
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# 复制Maven配置（使用阿里云镜像加速）
COPY settings.xml /root/.m2/settings.xml

# 复制pom.xml并下载依赖
COPY pom.xml .
RUN mvn dependency:resolve -B

# 复制源代码并构建
COPY src ./src
RUN mvn clean package -DskipTests -B

# 运行阶段 - eclipse-temurin 官方镜像支持多架构
FROM eclipse-temurin:17-jre

WORKDIR /app

# 创建上传目录
RUN mkdir -p /app/uploads

# 从构建阶段复制jar包
COPY --from=builder /app/target/*.jar app.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 暴露端口
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
