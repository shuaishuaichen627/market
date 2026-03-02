# 项目结构说明

## 目录树

```
distributed-marketing-platform/
│
├── pom.xml                           # 父工程POM，统一管理依赖版本
│
├── platform-common/                  # 公共模块 ✅
│   ├── pom.xml
│   └── src/main/java/com/enterprise/common/
│       ├── base/
│       │   └── BaseEntity.java       # 基础实体类（ID、时间戳、逻辑删除）
│       ├── constant/
│       │   ├── MQConstants.java      # MQ常量（交换机、队列、路由键）
│       │   └── RedisKeyConstants.java # Redis Key常量
│       ├── exception/
│       │   ├── BusinessException.java # 业务异常
│       │   └── GlobalExceptionHandler.java # 全局异常处理
│       ├── result/
│       │   ├── Result.java           # 统一响应结果
│       │   └── ResultCode.java       # 响应状态码枚举
│       └── util/
│           ├── DistributedLockUtil.java # 分布式锁工具（Redisson）
│           └── RateLimiterUtil.java  # 限流工具（Guava + Redis）
│
├── platform-gateway/                 # 网关服务 ✅
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/enterprise/gateway/
│       │   ├── GatewayApplication.java # 启动类
│       │   ├── config/
│       │   │   └── RateLimiterConfig.java # 限流配置
│       │   └── filter/
│       │       └── AuthFilter.java    # JWT认证过滤器
│       └── resources/
│           └── application.yml        # 配置文件（路由、限流、Sentinel）
│
├── platform-marketing/               # 营销服务 ✅
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/enterprise/marketing/
│       │   ├── MarketingApplication.java # 启动类
│       │   ├── entity/               # 实体类
│       │   │   ├── GroupBuyActivity.java # 拼团活动
│       │   │   ├── GroupBuyRecord.java   # 拼团记录
│       │   │   └── GroupBuyUser.java     # 拼团用户
│       │   ├── mapper/               # MyBatis Mapper
│       │   │   ├── GroupBuyActivityMapper.java
│       │   │   ├── GroupBuyRecordMapper.java
│       │   │   └── GroupBuyUserMapper.java
│       │   ├── service/              # 业务逻辑层
│       │   │   ├── GroupBuyService.java
│       │   │   └── impl/
│       │   │       └── GroupBuyServiceImpl.java # 拼团核心逻辑
│       │   ├── controller/           # 控制器
│       │   │   └── GroupBuyController.java
│       │   ├── dto/                  # 数据传输对象
│       │   │   ├── GroupBuyStartDTO.java
│       │   │   └── GroupBuyJoinDTO.java
│       │   ├── vo/                   # 视图对象
│       │   │   ├── GroupBuyRecordVO.java
│       │   │   └── GroupBuyDetailVO.java
│       │   ├── mq/                   # 消息队列
│       │   │   ├── GroupBuyMessageProducer.java # 生产者
│       │   │   └── GroupBuyMessageConsumer.java # 消费者
│       │   └── config/
│       │       └── RabbitMQConfig.java # RabbitMQ配置
│       └── resources/
│           ├── application.yml        # 配置文件
│           └── sharding-config.yaml   # 分库分表配置
│
├── platform-user/                    # 用户服务（预留）
│   └── pom.xml
│
├── platform-product/                 # 商品服务（预留）
│   └── pom.xml
│
├── platform-order/                   # 订单服务（预留）
│   └── pom.xml
│
├── platform-payment/                 # 支付服务（预留）
│   └── pom.xml
│
├── docs/                             # 文档目录 ✅
│   ├── architecture.md               # 架构设计文档
│   ├── quick-start.md                # 快速开始指南
│   ├── tech-stack.md                 # 技术栈清单
│   ├── database/
│   │   └── init.sql                  # 数据库初始化脚本
│   ├── middleware/
│   │   └── redis-config.md           # Redis集群配置
│   └── monitoring/
│       ├── prometheus.yml            # Prometheus配置
│       └── logstash.conf             # Logstash配置
│
├── k8s/                              # Kubernetes部署文件 ✅
│   └── deployment.yaml               # 服务部署配置（Deployment、Service、HPA）
│
├── docker-compose.yml                # Docker编排文件 ✅
├── build.sh                          # Linux/Mac构建脚本 ✅
├── build.ps1                         # Windows构建脚本 ✅
└── README.md                         # 项目说明文档 ✅
```

## 核心模块说明

### 1. platform-common（公共模块）
**作用**: 提供所有服务共用的基础组件

**核心类**:
- `BaseEntity`: 所有实体类的父类，包含ID、创建时间、更新时间、逻辑删除等字段
- `Result`: 统一响应结果封装
- `BusinessException`: 业务异常类
- `DistributedLockUtil`: 分布式锁工具，基于Redisson实现
- `RateLimiterUtil`: 限流工具，支持本地限流（Guava）和分布式限流（Redis）

### 2. platform-gateway（网关服务）
**端口**: 8080  
**作用**: 系统统一入口

**核心功能**:
- 路由转发（基于Nacos服务发现）
- JWT认证（AuthFilter）
- 限流保护（Redis + Lua脚本）
- 跨域处理
- Sentinel熔断

**路由配置**:
```yaml
/api/user/**     -> platform-user
/api/product/**  -> platform-product
/api/order/**    -> platform-order
/api/marketing/** -> platform-marketing
/api/payment/**  -> platform-payment
```

### 3. platform-marketing（营销服务）
**端口**: 8084  
**作用**: 拼团、秒杀等营销活动

**核心功能**:
- 发起拼团（分布式锁防止重复开团）
- 参与拼团（分布式锁防止超卖）
- 拼团超时处理（延迟队列）
- 拼团成功/失败回调
- Redis缓存拼团信息

**数据库表**:
- `group_buy_activity`: 拼团活动表
- `group_buy_record`: 拼团记录表
- `group_buy_user`: 拼团用户表
- `seckill_activity`: 秒杀活动表

**消息队列**:
- 生产者: 发送拼团超时消息
- 消费者: 处理拼团超时逻辑

### 4. 预留服务模块

#### platform-user（用户服务）
- 用户注册、登录
- JWT Token生成
- 用户信息管理
- 权限管理

#### platform-product（商品服务）
- 商品CRUD
- 库存管理（乐观锁）
- 商品分类
- 商品搜索

#### platform-order（订单服务）
- 订单创建
- 订单支付
- 订单取消
- 订单查询
- 分布式事务（Seata）

#### platform-payment（支付服务）
- 支付宝支付
- 微信支付
- 支付回调
- 退款处理

## 配置文件说明

### application.yml（各服务通用配置）
```yaml
server:
  port: 808x                    # 服务端口

spring:
  application:
    name: platform-xxx          # 服务名称
  
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848  # Nacos地址
      config:
        server-addr: localhost:8848  # 配置中心
    
    sentinel:
      transport:
        dashboard: localhost:8858    # Sentinel控制台
  
  datasource:                   # 数据源配置
  redis:                        # Redis配置
  rabbitmq:                     # RabbitMQ配置

mybatis-plus:                   # MyBatis-Plus配置
seata:                          # Seata配置
management:                     # Actuator监控配置
```

### sharding-config.yaml（分库分表配置）
```yaml
dataSources:                    # 数据源定义
  user_db_0, user_db_1         # 用户库
  order_db_0, order_db_1       # 订单库
  product_db                    # 商品库
  marketing_db                  # 营销库
  payment_db                    # 支付库

rules:
  - !SHARDING
    tables:                     # 分片规则
      user_info:               # 用户表分片
      order_info:              # 订单表分片
```

## 部署文件说明

### docker-compose.yml
**作用**: 一键启动所有中间件

**包含服务**:
- MySQL（主库）
- Redis（3节点集群）
- RabbitMQ
- Nacos
- Sentinel
- Seata
- Prometheus
- Grafana
- Elasticsearch
- Kibana
- Logstash
- SkyWalking OAP
- SkyWalking UI

### k8s/deployment.yaml
**作用**: Kubernetes部署配置

**包含资源**:
- Namespace: platform
- Deployment: 服务部署（3副本）
- Service: 服务暴露
- HPA: 自动扩缩容（3-10个Pod）

## 文档说明

### README.md
项目总览、技术栈、快速开始、API示例

### docs/architecture.md
详细的架构设计文档，包含：
- 系统架构图
- 核心流程设计
- 数据库设计
- 缓存设计
- 限流设计
- 监控体系
- 高可用设计

### docs/quick-start.md
快速开始指南，包含：
- 环境准备
- 启动步骤
- 测试示例
- 常见问题

### docs/tech-stack.md
技术栈详细说明，包含：
- 每个技术的使用位置
- 核心功能说明
- 配置示例

## 构建脚本说明

### build.sh / build.ps1
**作用**: 自动化构建脚本

**功能**:
1. Maven编译打包
2. 构建Docker镜像
3. 推送到镜像仓库（可选）

**使用**:
```bash
# Linux/Mac
chmod +x build.sh
./build.sh

# Windows
.\build.ps1
```

## 代码规范

### 包结构规范
```
com.enterprise.[service]/
├── entity/          # 实体类（对应数据库表）
├── mapper/          # MyBatis Mapper接口
├── service/         # 业务逻辑接口
│   └── impl/        # 业务逻辑实现
├── controller/      # 控制器（REST API）
├── dto/             # 数据传输对象（请求参数）
├── vo/              # 视图对象（响应结果）
├── config/          # 配置类
├── mq/              # 消息队列
└── util/            # 工具类
```

### 命名规范
- 实体类: `XxxEntity` 或直接 `Xxx`
- Mapper: `XxxMapper`
- Service: `XxxService` / `XxxServiceImpl`
- Controller: `XxxController`
- DTO: `XxxDTO`
- VO: `XxxVO`

## 总结

本项目采用标准的微服务架构，模块划分清晰，代码结构规范，易于扩展和维护。核心营销服务已完整实现，其他服务模块已预留，可根据业务需求快速开发。

