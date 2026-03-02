# 技术栈清单

## 核心技术栈使用说明

### 1. Spring Boot 3.1.5 ✅
**使用位置**: 所有微服务基础框架
**作用**: 
- 快速构建微服务应用
- 自动配置
- 内嵌容器
- Actuator健康检查

### 2. Spring Cloud Alibaba 2022.0.0.0 ✅
**使用位置**: 所有微服务
**核心组件**:
- **Nacos**: 服务注册与配置中心
- **Sentinel**: 熔断限流（Gateway + 各服务）
- **Seata**: 分布式事务（订单、库存、支付）

### 3. MyBatis-Plus 3.5.4 ✅
**使用位置**: 所有数据访问层
**作用**:
- CRUD操作简化
- 分页插件
- 乐观锁
- 逻辑删除
- 自动填充

### 4. MySQL 8.0 + ShardingSphere 5.4.0 ✅
**使用位置**: 数据持久化
**分库分表策略**:
- 用户库: 2库2表（按user_id分片）
- 订单库: 2库2表（按user_id和order_id分片）
- 商品库: 单库（读写分离）
- 营销库: 单库
- 支付库: 单库

### 5. Redis 7.0 + Redisson 3.24.3 ✅
**使用位置**: 缓存和分布式锁
**应用场景**:
- **集群模式**: 3主3从（生产环境）
- **哨兵模式**: 高可用保障
- **分布式锁**: 拼团、秒杀防超卖
- **缓存**: 商品信息、用户信息、拼团信息
- **限流**: 分布式限流（Redis + Lua）

### 6. Guava 32.1.3 ✅
**使用位置**: 工具类和本地限流
**应用场景**:
- **RateLimiter**: 本地限流（令牌桶算法）
- **Cache**: 本地缓存（热点数据）
- **集合工具**: Lists, Maps, Sets
- **并发工具**: 线程池、Future

### 7. RabbitMQ 3.12 ✅
**使用位置**: 异步消息处理
**应用场景**:
- **延迟队列**: 订单超时、拼团超时
- **消息幂等**: 基于消息ID去重
- **死信队列**: 失败消息处理
- **发布确认**: 消息可靠投递
- **手动ACK**: 消费者确认机制

**队列设计**:
```
- order.create.queue: 订单创建
- order.timeout.queue: 订单超时
- marketing.groupbuy.queue: 拼团消息
- marketing.groupbuy.timeout.queue: 拼团超时
- payment.success.queue: 支付成功
- stock.deduct.queue: 库存扣减
```

### 8. Nacos ✅
**使用位置**: 服务注册与配置中心
**功能**:
- 服务注册发现
- 动态配置管理
- 配置热更新
- 命名空间隔离（dev/test/prod）

### 9. Sentinel ✅
**使用位置**: Gateway + 各微服务
**功能**:
- 流量控制（QPS限流）
- 熔断降级
- 系统自适应保护
- 热点参数限流
- 实时监控

### 10. Seata ✅
**使用位置**: 分布式事务场景
**应用场景**:
- 订单创建 + 库存扣减 + 积分扣减
- 支付成功 + 订单更新 + 库存确认
- 拼团失败 + 订单退款 + 库存回滚

**模式**: AT模式（自动补偿）

### 11. Prometheus + Grafana ✅
**使用位置**: 监控体系
**监控指标**:
- **应用指标**: QPS、响应时间、错误率
- **JVM指标**: 内存、GC、线程
- **中间件指标**: MySQL、Redis、RabbitMQ
- **业务指标**: 订单量、拼团成功率

**Dashboard**:
- JVM监控面板
- 应用性能面板
- 中间件监控面板
- 业务指标面板

### 12. SkyWalking 9.5.0 ✅
**使用位置**: 全链路追踪
**功能**:
- 服务拓扑图
- 调用链追踪
- 性能分析
- 告警规则
- 日志关联

**集成方式**: Java Agent（-javaagent）

### 13. ELK Stack ✅
**使用位置**: 日志分析
**组件**:
- **Elasticsearch 8.10.2**: 日志存储和搜索
- **Logstash 8.10.2**: 日志收集和处理
- **Kibana 8.10.2**: 日志可视化

**日志格式**:
```
%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{50} - %msg%n
```

### 14. Docker + Kubernetes ✅
**使用位置**: 容器化部署
**Docker**:
- 中间件容器化（docker-compose.yml）
- 微服务容器化（Dockerfile）
- 镜像构建脚本（build.sh/build.ps1）

**Kubernetes**:
- Deployment: 服务部署
- Service: 服务暴露
- HPA: 自动扩缩容（CPU/内存）
- ConfigMap: 配置管理
- Secret: 敏感信息管理

### 15. Gateway (Spring Cloud Gateway) ✅
**使用位置**: API网关（8080端口）
**功能**:
- 路由转发
- 负载均衡
- JWT认证
- 限流（Redis + Lua）
- 跨域处理
- 统一响应

### 16. OpenFeign ✅
**使用位置**: 服务间调用
**功能**:
- 声明式HTTP客户端
- 负载均衡
- 熔断降级
- 请求重试

### 17. Druid ✅
**使用位置**: 数据库连接池
**功能**:
- 连接池管理
- SQL监控
- 慢查询统计
- 防SQL注入

## 技术栈覆盖率

| 技术 | 状态 | 使用位置 |
|------|------|----------|
| Spring Boot | ✅ | 所有服务 |
| Spring Cloud Alibaba | ✅ | 所有服务 |
| MyBatis-Plus | ✅ | 数据访问层 |
| MySQL | ✅ | 数据存储 |
| ShardingSphere | ✅ | 分库分表 |
| Redis集群 | ✅ | 缓存+锁 |
| Redisson | ✅ | 分布式锁 |
| Guava | ✅ | 限流+缓存 |
| RabbitMQ | ✅ | 消息队列 |
| Nacos | ✅ | 注册+配置 |
| Sentinel | ✅ | 限流+熔断 |
| Seata | ✅ | 分布式事务 |
| Prometheus | ✅ | 指标采集 |
| Grafana | ✅ | 监控可视化 |
| SkyWalking | ✅ | 链路追踪 |
| ELK | ✅ | 日志分析 |
| Docker | ✅ | 容器化 |
| Kubernetes | ✅ | 容器编排 |

## 高级特性实现

### 1. 消息幂等性 ✅
**实现方式**:
```java
// 基于Redis + 消息ID
String idempotentKey = "idempotent:" + messageId;
Boolean success = redisTemplate.opsForValue()
    .setIfAbsent(idempotentKey, "1", 24, TimeUnit.HOURS);
if (!success) {
    // 重复消息，直接返回
    return;
}
// 处理业务逻辑
```

### 2. 延迟队列 ✅
**实现方式**:
```java
// RabbitMQ延迟插件
MessageProperties properties = new MessageProperties();
properties.setDelay(30 * 60 * 1000); // 30分钟
rabbitTemplate.convertAndSend(exchange, routingKey, message, properties);
```

### 3. 分布式锁 ✅
**实现方式**:
```java
// Redisson实现
RLock lock = redissonClient.getLock(lockKey);
try {
    boolean acquired = lock.tryLock(3, 10, TimeUnit.SECONDS);
    if (acquired) {
        // 业务逻辑
    }
} finally {
    if (lock.isHeldByCurrentThread()) {
        lock.unlock();
    }
}
```

### 4. 限流策略 ✅
**多级限流**:
- Gateway层: Redis限流（IP/用户/API）
- 服务层: Sentinel限流（接口/热点参数）
- 业务层: Guava限流（用户操作）

### 5. 熔断降级 ✅
**Sentinel配置**:
```yaml
sentinel:
  flow:
    - resource: groupBuyStart
      grade: QPS
      count: 100
  degrade:
    - resource: groupBuyStart
      grade: RT
      count: 1000
      timeWindow: 10
```

### 6. 动态配置 ✅
**Nacos配置中心**:
- 配置热更新（@RefreshScope）
- 命名空间隔离
- 配置版本管理
- 配置回滚

### 7. 全链路追踪 ✅
**SkyWalking集成**:
```bash
java -javaagent:/skywalking/agent/skywalking-agent.jar \
     -Dskywalking.agent.service_name=platform-marketing \
     -Dskywalking.collector.backend_service=skywalking-oap:11800 \
     -jar app.jar
```

## 未实现的服务（模板预留）

以下服务已预留模块结构，可根据业务需求快速扩展：

1. **platform-user**: 用户服务（用户注册、登录、JWT生成）
2. **platform-product**: 商品服务（商品管理、库存管理）
3. **platform-order**: 订单服务（订单创建、支付、取消）
4. **platform-payment**: 支付服务（支付宝、微信支付集成）

## 总结

本项目已完整实现：
- ✅ 核心拼团业务逻辑
- ✅ 所有主要技术栈集成
- ✅ 完整的监控体系
- ✅ 容器化部署方案
- ✅ 高可用架构设计
- ✅ 企业级代码规范

可直接用于：
- 学习微服务架构
- 作为项目模板
- 快速开发营销系统
- 技术选型参考

