# 构建脚本

# 设置变量
$PROJECT_NAME="distributed-marketing-platform"
$VERSION="1.0.0"

Write-Host "开始构建项目: $PROJECT_NAME" -ForegroundColor Green

# 清理并编译
Write-Host "1. 清理并编译项目..." -ForegroundColor Yellow
mvn clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "编译失败!" -ForegroundColor Red
    exit 1
}

# 构建Docker镜像
Write-Host "2. 构建Docker镜像..." -ForegroundColor Yellow

$services = @("gateway", "user", "product", "order", "marketing", "payment")

foreach ($service in $services) {
    Write-Host "构建 platform-$service 镜像..." -ForegroundColor Cyan
    
    $dockerfile = @"
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY platform-$service/target/platform-$service-$VERSION.jar app.jar
COPY skywalking-agent /skywalking/agent
ENV JAVA_OPTS="-Xms512m -Xmx1024m"
EXPOSE 808$($services.IndexOf($service))
ENTRYPOINT ["sh", "-c", "java `$JAVA_OPTS -jar app.jar"]
"@
    
    $dockerfile | Out-File -FilePath "Dockerfile.$service" -Encoding UTF8
    
    docker build -f "Dockerfile.$service" -t "platform-$service`:$VERSION" .
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "构建 platform-$service 镜像失败!" -ForegroundColor Red
        exit 1
    }
    
    Remove-Item "Dockerfile.$service"
}

Write-Host "3. 构建完成!" -ForegroundColor Green
Write-Host "镜像列表:" -ForegroundColor Yellow
docker images | Select-String "platform-"

Write-Host "`n下一步操作:" -ForegroundColor Cyan
Write-Host "1. 启动中间件: docker-compose up -d"
Write-Host "2. 部署到K8s: kubectl apply -f k8s/deployment.yaml"

