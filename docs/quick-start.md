# 快速开始指南

## 前置准备

### 1. 环境检查
```bash
# 检查 Java 版本（需要 17+）
java -version

# 检查 Maven 版本（需要 3.8+）
mvn -version

# 检查 Docker 版本
docker --version
docker-compose --version
```

### 2. 克隆项目
```bash
cd /path/to/your/workspace
# 项目已在本地
```

## 启动步骤

### 第一步：启动基础中间件

```bash
# 进入项目目录
cd "分布式可扩展拼团服务"

# 启动所有中间件（首次启动需要下载镜像，约5-10分钟）
docker-compose up -d

# 查看启动状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

**等待所有服务启动完成（约2-3分钟）**

### 第二步：初始化数据库

```bash
# 连接MySQL并执行初始化脚本
mysql -h 127.0.0.1 -P 3306 -u root -p < docs/database/init.sql
# 密码: root

# 或使用MySQL客户端工具（Navicat、DBeaver等）执行 docs/database/init.sql
```

### 第三步：配置Redis集群（可选，开发环境可跳过）

```bash
# 如果使用Redis集群模式，需要创建集群
docker exec -it redis-node-1 redis-cli --cluster create \
  127.0.0.1:7001 127.0.0.1:7002 127.0.0.1:7003 \
  --cluster-replicas 0

# 开发环境可以使用单机Redis（已在docker-compose中配置）
```

### 第四步：启动微服务

#### 方式一：使用IDE启动（推荐开发环境）

1. **导入项目到IDEA**
   - File -> Open -> 选择项目根目录
   - 等待Maven依赖下载完成

2. **启动Nacos**
   - 访问 http://localhost:8848/nacos
   - 用户名/密码: nacos/nacos

3. **依次启动服务**
   - 启动 `GatewayApplication` (platform-gateway)
   - 启动 `MarketingApplication` (platform-marketing)
   - 其他服务类似...

#### 方式二：使用Maven命令启动

```bash
# 编译项目
mvn clean package -DskipTests

# 启动网关服务（新开终端）
cd platform-gateway
mvn spring-boot:run

# 启动营销服务（新开终端）
cd platform-marketing
mvn spring-boot:run

# 其他服务类似...
```

#### 方式三：使用Docker启动（推荐生产环境）

```bash
# Windows
.\build.ps1

# Linux/Mac
chmod +x build.sh
./build.sh

# 启动服务
docker-compose -f docker-compose-services.yml up -d
```

### 第五步：验证服务

```bash
# 检查服务注册情况
# 访问 Nacos 控制台: http://localhost:8848/nacos
# 应该看到 platform-gateway, platform-marketing 等服务

# 测试网关
curl http://localhost:8080/actuator/health

# 测试营销服务（通过网关）
curl http://localhost:8080/api/marketing/actuator/health
```

## 访问控制台

| 服务 | 地址 | 用户名 | 密码 |
|------|------|--------|------|
| Nacos | http://localhost:8848/nacos | nacos | nacos |
| Sentinel | http://localhost:8858 | sentinel | sentinel |
| RabbitMQ | http://localhost:15672 | guest | guest |
| Grafana | http://localhost:3000 | admin | admin |
| Kibana | http://localhost:5601 | - | - |
| Prometheus | http://localhost:9090 | - | - |
| SkyWalking | http://localhost:8080 | - | - |

## 测试拼团功能

### 1. 创建拼团活动（直接插入数据库）

```sql
USE marketing_db;

INSERT INTO group_buy_activity (
    id, product_id, activity_name, activity_desc, 
    original_price, group_price, group_size, stock, 
    start_time, end_time, limit_per_user, status, timeout_hours
) VALUES (
    1, 1001, '测试拼团活动', '3人成团，24小时有效',
    99.00, 69.00, 3, 1000,
    NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 5, 1, 24
);
```

### 2. 发起拼团

```bash
curl -X POST http://localhost:8080/api/marketing/groupbuy/start \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "activityId": 1,
    "userId": 10001
  }'
```

### 3. 参与拼团

```bash
curl -X POST http://localhost:8080/api/marketing/groupbuy/join \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "groupNo": "GB1234567890",
    "userId": 10002
  }'
```

### 4. 查询拼团详情

```bash
curl http://localhost:8080/api/marketing/groupbuy/detail/GB1234567890 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## 监控查看

### 1. 查看服务指标（Grafana）

1. 访问 http://localhost:3000
2. 登录（admin/admin）
3. 添加Prometheus数据源：http://prometheus:9090
4. 导入Dashboard（可使用JVM、Spring Boot等模板）

### 2. 查看调用链（SkyWalking）

1. 访问 http://localhost:8080
2. 查看服务拓扑图
3. 查看Trace详情

### 3. 查看日志（Kibana）

1. 访问 http://localhost:5601
2. 创建索引模式：platform-logs-*
3. 查看实时日志

## 常见问题

### 1. 端口冲突

```bash
# 查看端口占用
netstat -ano | findstr "8080"  # Windows
lsof -i :8080                   # Linux/Mac

# 修改端口：编辑各服务的 application.yml
```

### 2. 内存不足

```bash
# 调整Docker内存限制（Docker Desktop -> Settings -> Resources）
# 建议至少分配 8GB 内存

# 调整JVM参数
# 编辑 application.yml 或启动参数
-Xms256m -Xmx512m
```

### 3. 服务启动失败

```bash
# 查看日志
docker-compose logs [service-name]

# 重启服务
docker-compose restart [service-name]

# 清理并重启
docker-compose down
docker-compose up -d
```

### 4. 数据库连接失败

```bash
# 检查MySQL是否启动
docker-compose ps mysql

# 检查数据库是否创建
docker exec -it mysql-master mysql -uroot -proot -e "SHOW DATABASES;"

# 重新执行初始化脚本
docker exec -i mysql-master mysql -uroot -proot < docs/database/init.sql
```

### 5. Redis连接失败

```bash
# 检查Redis是否启动
docker-compose ps | grep redis

# 测试连接
docker exec -it redis-node-1 redis-cli ping
```

## 性能测试

### 使用JMeter进行压测

```bash
# 安装JMeter
# 下载: https://jmeter.apache.org/download_jmeter.cgi

# 创建测试计划
# 1. 添加线程组（1000用户，10秒启动）
# 2. 添加HTTP请求（拼团接口）
# 3. 添加监听器（聚合报告）

# 运行测试
jmeter -n -t test-plan.jmx -l result.jtl -e -o report
```

### 使用wrk进行压测

```bash
# 安装wrk
# Linux: apt-get install wrk
# Mac: brew install wrk

# 压测拼团接口
wrk -t12 -c400 -d30s --latency \
  -s post.lua \
  http://localhost:8080/api/marketing/groupbuy/start
```

## 下一步

1. **开发新功能**：参考 `docs/architecture.md` 了解架构设计
2. **部署到K8s**：参考 `k8s/deployment.yaml`
3. **配置监控告警**：配置Grafana告警规则
4. **性能优化**：根据压测结果进行优化

## 技术支持

如有问题，请查看：
- 架构文档：`docs/architecture.md`
- 数据库脚本：`docs/database/init.sql`
- 中间件配置：`docs/middleware/`
- 监控配置：`docs/monitoring/`

