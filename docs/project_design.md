# 社区报修管理系统 - 项目设计文档

## 系统架构

```mermaid
flowchart TD
    subgraph 客户端
        A[居民端 Vue3 + Element Plus]
        B[管理端 Vue3 + Element Plus]
    end
    
    subgraph Nginx反向代理
        C[frontend-user :8081]
        D[frontend-admin :8082]
    end
    
    subgraph 后端服务
        E[Spring Boot API :8080]
        F[Spring Security + JWT]
        G[MyBatis-Plus ORM]
    end
    
    subgraph 数据层
        H[(MySQL 8.0 :3306)]
        I[文件存储 /uploads]
    end
    
    A --> C --> E
    B --> D --> E
    E --> F --> G --> H
    E --> I
```

## ER 图

```mermaid
erDiagram
    USER ||--o{ WORK_ORDER : creates
    USER ||--o{ EVALUATION : writes
    USER ||--o{ WORK_ORDER : handles
    WORK_ORDER ||--o| EVALUATION : has
    WORK_ORDER ||--o{ ORDER_IMAGE : contains
    WORK_ORDER ||--o{ ORDER_LOG : tracks
    USER ||--o{ OPERATION_LOG : generates
    
    USER {
        bigint id PK
        varchar username UK
        varchar password
        varchar name
        varchar phone
        varchar address
        enum role "ADMIN,TECHNICIAN,USER"
        varchar skills
        boolean enabled
        datetime create_time
    }
    
    WORK_ORDER {
        bigint id PK
        varchar order_no UK
        bigint user_id FK
        bigint technician_id FK
        varchar fault_type
        text description
        enum status "PENDING,ASSIGNED,IN_PROGRESS,COMPLETED"
        datetime create_time
        datetime assign_time
        datetime complete_time
    }
    
    ORDER_IMAGE {
        bigint id PK
        bigint order_id FK
        varchar image_url
        enum image_type "FAULT,COMPLETE"
        datetime create_time
    }
    
    EVALUATION {
        bigint id PK
        bigint order_id FK
        bigint user_id FK
        bigint technician_id FK
        int rating
        text content
        datetime create_time
    }
    
    ORDER_LOG {
        bigint id PK
        bigint order_id FK
        varchar action
        varchar operator
        text remark
        datetime create_time
    }
    
    ANNOUNCEMENT {
        bigint id PK
        varchar title
        text content
        bigint creator_id FK
        boolean published
        datetime create_time
    }
    
    OPERATION_LOG {
        bigint id PK
        bigint user_id FK
        varchar username
        varchar module
        varchar action
        varchar method
        varchar params
        varchar ip
        datetime create_time
    }
    
    VERIFICATION_CODE {
        bigint id PK
        varchar phone
        varchar code
        datetime expire_time
        boolean used
    }
```

## 接口清单

### AuthController - 认证接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/register | 居民注册 |
| POST | /api/auth/send-code | 发送验证码 |
| GET | /api/auth/current | 获取当前用户 |

### UserController - 用户管理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/users | 用户列表(分页) |
| GET | /api/users/{id} | 用户详情 |
| POST | /api/users/technician | 创建维修人员 |
| POST | /api/users/admin | 创建管理员 |
| PUT | /api/users/{id}/role | 更新角色 |
| PUT | /api/users/{id}/status | 启用/禁用 |
| PUT | /api/users/profile | 更新个人信息 |
| GET | /api/users/technicians | 维修人员列表 |

### WorkOrderController - 工单管理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/orders | 工单列表(分页) |
| GET | /api/orders/{id} | 工单详情 |
| POST | /api/orders | 创建工单 |
| PUT | /api/orders/{id}/assign | 派单 |
| POST | /api/orders/batch-assign | 批量派单 |
| PUT | /api/orders/{id}/accept | 接单 |
| PUT | /api/orders/{id}/reject | 拒单 |
| PUT | /api/orders/{id}/complete | 完成工单 |
| PUT | /api/orders/{id}/status | 更新状态 |
| GET | /api/orders/my | 我的工单 |
| GET | /api/orders/statistics | 工单统计 |

### EvaluationController - 评价管理
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/evaluations | 提交评价 |
| GET | /api/evaluations/order/{orderId} | 工单评价 |
| GET | /api/evaluations/technician/{id} | 维修人员评价 |
| GET | /api/evaluations/statistics | 评价统计 |

### AnnouncementController - 公告管理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/announcements | 公告列表 |
| GET | /api/announcements/{id} | 公告详情 |
| POST | /api/announcements | 创建公告 |
| PUT | /api/announcements/{id} | 更新公告 |
| DELETE | /api/announcements/{id} | 删除公告 |

### FileController - 文件管理
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/files/upload | 上传文件 |
| GET | /api/files/{filename} | 获取文件 |
| GET | /api/files/sample/{filename} | 获取示例图片 |

### LogController - 日志管理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/logs/operation | 操作日志列表 |

## UI/UX 规范

### 主色调
| 颜色 | 色值 | 用途 |
|------|------|------|
| 主色 | #3B82F6 | 品牌色、链接、选中状态 |
| 主色浅 | #60A5FA | 悬停状态、次要元素 |
| 主色深 | #2563EB | 点击状态 |
| 成功色 | #22C55E | 确认按钮、成功提示 |
| 警告色 | #F59E0B | 警告提示 |
| 危险色 | #EF4444 | 删除、错误提示 |
| 信息色 | #64748B | 辅助文字 |

### 背景色
| 颜色 | 色值 | 用途 |
|------|------|------|
| 页面背景 | #F8FAFC | 整体页面背景 |
| 卡片背景 | #FFFFFF | 卡片、弹窗背景 |
| 悬停背景 | #F1F5F9 | 列表悬停 |

### 文字色
| 颜色 | 色值 | 用途 |
|------|------|------|
| 主要文字 | #1E293B | 标题、正文 |
| 次要文字 | #64748B | 描述、辅助信息 |
| 占位符 | #94A3B8 | 输入框占位符 |

### 圆角规范
| 尺寸 | 数值 | 用途 |
|------|------|------|
| 小圆角 | 4px/8px | 按钮、输入框 |
| 中圆角 | 8px/12px | 卡片 |
| 大圆角 | 12px/16px | 弹窗、大卡片 |

### 字体规范
- 主字体: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC', 'Microsoft YaHei', sans-serif
- 基础字号: 14px
- 标题字号: 18px-24px
- 辅助字号: 12px

### 间距规范
| 尺寸 | 数值 | 用途 |
|------|------|------|
| xs | 4px | 紧凑间距 |
| sm | 8px | 小间距 |
| md | 16px | 标准间距 |
| lg | 24px | 大间距 |
| xl | 32px | 区块间距 |
