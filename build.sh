#!/bin/bash

# 构建脚本（Linux/Mac）

PROJECT_NAME="distributed-marketing-platform"
VERSION="1.0.0"

echo -e "\033[32m开始构建项目: $PROJECT_NAME\033[0m"

# 清理并编译
echo -e "\033[33m1. 清理并编译项目...\033[0m"
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo -e "\033[31m编译失败!\033[0m"
    exit 1
fi

# 构建Docker镜像
echo -e "\033[33m2. 构建Docker镜像...\033[0m"

services=("gateway" "user" "product" "order" "marketing" "payment")

for i in "${!services[@]}"; do
    service="${services[$i]}"
    port=$((8080 + i))
    
    echo -e "\033[36m构建 platform-$service 镜像...\033[0m"
    
    cat > Dockerfile.$service <<EOF
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY platform-$service/target/platform-$service-$VERSION.jar app.jar
ENV JAVA_OPTS="-Xms512m -Xmx1024m"
EXPOSE $port
ENTRYPOINT ["sh", "-c", "java \$JAVA_OPTS -jar app.jar"]
EOF
    
    docker build -f Dockerfile.$service -t platform-$service:$VERSION .
    
    if [ $? -ne 0 ]; then
        echo -e "\033[31m构建 platform-$service 镜像失败!\033[0m"
        exit 1
    fi
    
    rm Dockerfile.$service
done

echo -e "\033[32m3. 构建完成!\033[0m"
echo -e "\033[33m镜像列表:\033[0m"
docker images | grep platform-

echo -e "\n\033[36m下一步操作:\033[0m"
echo "1. 启动中间件: docker-compose up -d"
echo "2. 部署到K8s: kubectl apply -f k8s/deployment.yaml"

