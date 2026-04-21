# 礼升礼品卡信用管理系统

## 项目简介

礼升礼品卡信用管理系统是一个基于Spring Boot 3.2.4开发的企业级礼品卡管理平台，提供礼品卡的创建、激活、管理等功能，同时集成了完善的用户认证与授权体系。系统采用模块化设计，便于维护和扩展。

## 技术栈

- **后端框架**: Spring Boot 3.2.4
- **持久层**: MyBatis-Plus 3.5.5
- **数据库**: MySQL (utf8mb4)
- **安全认证**: JWT (jjwt 0.9.1) + BCrypt密码加密
- **工具库**: 
  - Lombok 1.18.30
  - FastJSON2 2.0.59
  - Spring Security Crypto
- **构建工具**: Maven
- **JDK版本**: 17+

## 模块说明

项目采用多模块架构，包含以下核心模块：

```
business-credit/
├── business-credit-server/    # 服务启动模块
├── business-credit-manage/    # 业务管理模块
├── business-credit-auth/      # 认证授权模块
├── business-credit-common/    # 公共模块
├── initSql/                   # 数据库初始化脚本
├── compile.bat                # Windows编译脚本
└── make.bat                   # Windows打包脚本
```

### 模块依赖关系

```
business-credit-server
    ├── business-credit-manage
    │       └── business-credit-common
    ├── business-credit-auth
    │       └── business-credit-common
    └── business-credit-common
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7+

### 数据库初始化

1. 创建数据库并执行初始化脚本：

```sql
-- 执行 initSql/ddl.sql 文件
```

2. 系统会自动创建以下数据表：
   - `credit_info` - 礼品卡主表
   - `sys_user` - 系统用户表
   - `sys_role` - 系统角色表
   - `sys_user_role` - 用户角色关联表
   - `token_blacklist` - 令牌黑名单表
   - `sys_api_key` - API Key表

### 配置修改

修改 `business-credit-server/src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/le_sheng_business
    username: root
    password: your_password
```

### 编译运行

#### Windows环境

```bash
# 编译项目
compile.bat

# 打包项目
make.bat
```

#### Linux/Mac环境

```bash
# 编译项目
mvn clean package -DskipTests

# 打包项目
mvn clean package -Dmaven.build.skipAssembly=false -DskipTests
```

### 启动服务

```bash
# 开发环境
mvn spring-boot:run -pl business-credit-server

# 生产环境
java -jar business-credit-server/target/business-credit.jar
```

服务默认运行在 `8899` 端口。

## 功能特性

### 礼品卡管理

- 礼品卡创建与激活
- 礼品卡状态管理
- 礼品卡信息查询

### 用户认证与授权

- 用户登录/注册
- JWT Token认证
- 基于角色的权限控制(RBAC)
- Token刷新机制
- Token黑名单管理
- API Key管理

### 系统安全

- BCrypt密码加密
- JWT签名验证
- 请求白名单配置
- 令牌过期管理

## 配置说明

### JWT配置

```yaml
jwt:
  secret: bGVzaGVuZ0J1c2luZXNzQ3JlZGl0U2VjcmV0S2V5MjAyNg==  # 签名密钥
  access-token-expiry: 3600        # Access Token过期时间(秒)
  refresh-token-expiry: 2592000    # Refresh Token过期时间(秒)
  white-list: /auth/login,/auth/register,/auth/refresh  # 白名单路径
```

### MyBatis-Plus配置

```yaml
mybatis-plus:
  mapper-locations: classpath*:/mapper/*.xml
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

## 数据库表结构

### 核心业务表

#### credit_info (礼品卡主表)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| credit_no | VARCHAR(64) | 礼品卡编号 |
| type_code | VARCHAR(32) | 礼品卡类型编码 |
| card_name | VARCHAR(128) | 礼品卡名称 |
| status | INT | 状态：0-未激活 1-已激活 |
| remark | VARCHAR(128) | 备注 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### 认证授权表

#### sys_user (系统用户表)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| username | VARCHAR(64) | 用户名 |
| password | VARCHAR(128) | 密码(BCrypt加密) |
| nickname | VARCHAR(64) | 昵称 |
| email | VARCHAR(128) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| status | INT | 状态：0正常 1禁用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### sys_role (系统角色表)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| role_code | VARCHAR(32) | 角色编码 |
| role_name | VARCHAR(64) | 角色名称 |
| description | VARCHAR(256) | 描述 |
| status | INT | 状态：0正常 1禁用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### sys_user_role (用户角色关联表)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| user_id | BIGINT | 用户ID |
| role_id | BIGINT | 角色ID |
| create_time | DATETIME | 创建时间 |

#### token_blacklist (令牌黑名单表)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| token_hash | VARCHAR(64) | Token的SHA-256哈希 |
| user_id | BIGINT | 用户ID |
| expire_time | DATETIME | Token原始过期时间 |
| create_time | DATETIME | 创建时间 |

#### sys_api_key (API Key表)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| api_key | VARCHAR(64) | API Key值 |
| key_name | VARCHAR(64) | 描述名称 |
| user_id | BIGINT | 关联用户ID |
| status | INT | 状态：0正常 1禁用 |
| expire_time | DATETIME | 过期时间(NULL=永不过期) |
| last_used_time | DATETIME | 最后使用时间 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

## 默认角色

系统初始化时会自动创建以下角色：

| 角色编码 | 角色名称 | 描述 |
|---------|---------|------|
| ADMIN | 管理员 | 系统管理员，拥有全部权限 |
| USER | 普通用户 | 普通用户，拥有基本权限 |
| OPERATOR | 操作员 | 操作员，拥有业务操作权限 |

## 项目打包

项目使用Maven Assembly插件进行打包，打包后会生成tar.gz格式的发布包，包含以下内容：

```
business-credit/
├── lib/                    # 依赖jar包
├── config/                 # 配置文件
├── bin/                    # 启动脚本
├── initSql/                # 数据库初始化脚本
└── business-credit.jar     # 主程序jar包
```

## 许可证

Copyright © 2024 礼升
