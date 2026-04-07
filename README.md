# 社区报修管理系统

## How to Run

```bash
# 构建并启动所有服务
docker-compose up --build -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| MySQL | 3306 | 数据库 |
| Backend | 8080 | 后端API服务 |
| Frontend-User | 8081 | 居民端前端 |
| Frontend-Admin | 8082 | 管理端前端 |

## 短信验证码

系统支持短信验证码功能（用于注册、找回密码等场景）。

| 环境变量 | 默认值 | 说明 |
|----------|--------|------|
| SMS_MOCK_ENABLED | true | 是否启用模拟模式 |

- **模拟模式（开发/测试）**：验证码固定为 `123456`，不发送真实短信
- **生产模式**：需对接真实短信服务商（阿里云/腾讯云等），验证码随机生成

## 测试账号

### 居民端 http://localhost:8081
| 用户名 | 密码 | 手机号 | 姓名 |
|--------|------|--------|------|
| wangwei | user123 | 13800001001 | 王伟 |
| lina | user123 | 13800001002 | 李娜 |


### 管理端 http://localhost:8082

**管理员**
| 用户名 | 密码 | 手机号 |
|--------|------|--------|
| admin | admin123 | 13800000001 |

**维修人员**
| 用户名 | 密码 | 手机号 | 姓名 |
|--------|------|--------|------|
| zhangshifu | tech123 | 13900001001 | 张建国 |
| lishifu | tech123 | 13900001002 | 李明华 |
| wangshifu | tech123 | 13900001003 | 王大力 |
| zhaoshifu | tech123 | 13900001004 | 赵志强 |
| liushifu | tech123 | 13900001005 | 刘德明 |

## 项目介绍

社区报修管理系统是一个全栈Web应用，采用前后端分离架构。

### 技术栈
- **后端**: Java 17 + Spring Boot 3.x + MyBatis-Plus + JWT
- **前端**: Vue 3 + Element Plus + Pinia
- **数据库**: MySQL 8.0
- **容器化**: Docker + Docker Compose

### 项目结构
```
├── backend/                 # 后端 Spring Boot 项目
├── frontend-user/           # 居民端 Vue 项目
├── frontend-admin/          # 管理端 Vue 项目
├── docs/                    # 项目文档
├── docker-compose.yml       # Docker 编排文件
└── README.md
```
