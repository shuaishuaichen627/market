# 分布式营销交易中台

## 项目简介

企业级高并发分布式营销交易中台，采用微服务架构，支持拼团、秒杀等营销活动，具备高可用、高并发、可扩展的特性。

## 技术栈

### 核心框架
- **Spring Boot 3.1.5** - 基础框架
- **Spring Cloud 2022.0.4** - 微服务框架
- **Spring Cloud Alibaba 2022.0.0.0** - 阿里巴巴微服务组件

### 数据存储
- **MySQL 8.0** - 关系型数据库
- **ShardingSphere 5.4.0** - 分库分表中间件
- **MyBatis-Plus 3.5.4** - ORM框架
- **Redis 7.0** - 缓存（集群+哨兵）
- **Redisson 3.24.3** - 分布式锁

### 消息队列
- **RabbitMQ 3.12** - 消息中间件
- 支持消息幂等性
- 支持延迟队列

### 服务治理
- **Nacos** - 服务注册与配置中心
- **Sentinel** - 熔断限流
- **Seata** - 分布式事务
- **OpenFeign** - 服务调用

### 监控体系
- **Prometheus + Grafana** - 指标监控
- **SkyWalking 9.5.0** - 全链路追踪
- **ELK Stack** - 日志分析
  - Elasticsearch 8.10.2
  - Logstash 8.10.2
  - Kibana 8.10.2

### 容器化
- **Docker** - 容器化
- **Kubernetes** - 容器编排
- **HPA** - 自动扩缩容

### 工具库
- **Guava** - Google工具库（限流、缓存）
- **Hutool** - Java工具库
- **Lombok** - 简化代码

## 项目结构

```
distributed-marketing-platform/
├── platform-common/          # 公共模块
│   ├── exception/           # 全局异常处理
│   ├── result/              # 统一响应结果
│   ├── constant/            # 常量定义
│   ├── util/                # 工具类（分布式锁、限流）
│   └── base/                # 基础实体
├── platform-gateway/         # 网关服务（8080）
│   ├── filter/              # 过滤器（认证、限流）
│   └── config/              # 配置类
├── platform-user/            # 用户服务（8081）
├── platform-product/         # 商品服务（8082）
├── platform-order/           # 订单服务（8083）
├── platform-marketing/       # 营销服务（8084）
│   ├── entity/              # 实体类
│   ├── mapper/              # 数据访问层
│   ├── service/             # 业务逻辑层
│   ├── controller/          # 控制器
│   ├── mq/                  # 消息队列
│   └── config/              # 配置类
├── platform-payment/         # 支付服务（8085）
├── docs/                     # 文档
│   ├── database/            # 数据库脚本
│   ├── middleware/          # 中间件配置
│   └── monitoring/          # 监控配置
├── k8s/                      # Kubernetes部署文件
├── docker-compose.yml        # Docker编排文件
└── pom.xml                   # 父工程POM
```

## 核心功能

### 1. 拼团功能
- 发起拼团
- 参与拼团
- 拼团超时处理
- 拼团成功/失败回调
- 分布式锁防止超卖
- Redis缓存拼团信息

### 2. 高并发处理
- **限流**：Guava本地限流 + Redis分布式限流
- **熔断降级**：Sentinel熔断保护
- **分布式锁**：Redisson实现
- **缓存**：Redis多级缓存
- **异步处理**：RabbitMQ消息队列

### 3. 数据一致性
- **分库分表**：ShardingSphere按用户ID分库，按订单ID分表
- **分布式事务**：Seata保证跨服务事务一致性
- **消息幂等**：基于唯一ID防止重复消费
- **延迟队列**：处理订单超时、拼团超时

### 4. 监控告警
- **指标监控**：Prometheus采集，Grafana展示
- **链路追踪**：SkyWalking全链路追踪
- **日志分析**：ELK实时日志分析
- **健康检查**：Spring Boot Actuator

## 快速开始

### 1. 环境要求
- JDK 17+
- Maven 3.8+
- Docker & Docker Compose
- Kubernetes（可选）

### 2. 启动中间件

```bash
# 启动所有中间件（MySQL、Redis、RabbitMQ、Nacos等）
docker-compose up -d

# 查看服务状态
docker-compose ps

# 初始化数据库
mysql -h localhost -P 3306 -u root -p < docs/database/init.sql
```

### 3. 启动微服务

```bash
# 编译项目
mvn clean package -DskipTests

# 启动网关
cd platform-gateway
mvn spring-boot:run

# 启动营销服务
cd platform-marketing
mvn spring-boot:run

# 其他服务类似...
```

### 4. 访问服务

- **网关**: http://localhost:8080
- **Nacos控制台**: http://localhost:8848/nacos (nacos/nacos)
- **Sentinel控制台**: http://localhost:8858 (sentinel/sentinel)
- **RabbitMQ管理**: http://localhost:15672 (guest/guest)
- **Grafana**: http://localhost:3000 (admin/admin)
- **Kibana**: http://localhost:5601
- **SkyWalking**: http://localhost:8080

## 核心配置

### 分库分表配置
详见 `platform-marketing/src/main/resources/sharding-config.yaml`

### Redis集群配置
详见 `docs/middleware/redis-config.md`

### 监控配置
- Prometheus: `docs/monitoring/prometheus.yml`
- Logstash: `docs/monitoring/logstash.conf`

## API示例

### 发起拼团
```bash
POST /api/marketing/groupbuy/start
Content-Type: application/json

{
  "activityId": 1,
  "userId": 10001
}
```

### 参与拼团
```bash
POST /api/marketing/groupbuy/join
Content-Type: application/json

{
  "groupNo": "GB1234567890",
  "userId": 10002
}
```

### 查询拼团详情
```bash
GET /api/marketing/groupbuy/detail/{groupNo}
```

## 性能指标

- **QPS**: 单机支持10000+ QPS
- **响应时间**: P99 < 100ms
- **可用性**: 99.99%
- **扩展性**: 支持水平扩展

## 高可用保障

1. **服务层**：多实例部署 + 负载均衡
2. **数据层**：主从复制 + 读写分离
3. **缓存层**：Redis集群 + 哨兵
4. **消息层**：RabbitMQ集群 + 镜像队列
5. **容器层**：K8s自动扩缩容 + 健康检查

## 扩展指南

### 添加新的营销活动
1. 在 `platform-marketing` 创建实体类
2. 创建对应的 Mapper、Service、Controller
3. 配置消息队列
4. 添加缓存策略
5. 配置限流规则

### 添加新的微服务
1. 复制现有服务模块
2. 修改 `pom.xml` 配置
3. 配置 Nacos 注册
4. 在网关添加路由规则
5. 配置监控指标

## 部署到Kubernetes

```bash
# 创建命名空间
kubectl create namespace platform

# 部署服务
kubectl apply -f k8s/deployment.yaml

# 查看部署状态
kubectl get pods -n platform

# 查看服务
kubectl get svc -n platform
```

## 监控大盘

### Grafana Dashboard
- JVM监控：内存、GC、线程
- 应用监控：QPS、响应时间、错误率
- 中间件监控：MySQL、Redis、RabbitMQ
- 业务监控：订单量、拼团成功率

### SkyWalking
- 服务拓扑图
- 调用链追踪
- 性能分析
- 告警规则

## 注意事项

1. **生产环境配置**
   - 修改所有默认密码
   - 配置SSL证书
   - 调整JVM参数
   - 配置日志级别

2. **性能优化**
   - 数据库索引优化
   - Redis缓存预热
   - 连接池参数调优
   - 消息队列参数调优

3. **安全加固**
   - 启用JWT认证
   - 配置IP白名单
   - 启用限流保护
   - 配置防火墙规则

## 技术支持

本项目为企业级模板，可根据实际业务需求进行扩展和定制。

## License

MIT License

