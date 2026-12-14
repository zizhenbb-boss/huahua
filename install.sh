# 1. 在 Ubuntu Server 上拉取最新代码
git clone https://github.com/zizhenbb-boss/huahua.git
cd huahua

# 2. 用 Maven 镜像直接编译打包（Ubuntu 上连 JDK/Maven 都不用装）
docker run --rm -v "$PWD":/usr/src/mymaven -v ~/.m2:/root/.m2 -w /usr/src/mymaven maven:3.9-eclipse-temurin-17 mvn clean package -DskipTests

# 3. 批量构建 5 个微服务的 Docker 镜像
for svc in huahua-gateway huahua-auth huahua-product huahua-order huahua-marketing; do
  docker build --build-arg MODULE_NAME=$svc -t $svc:1.0 .
done

# 4. 启动全套集群（先起中间件等 15 秒，再起微服务）
docker compose -f docker-compose-prod.yml up -d mysql redis nacos sentinel rmqnamesrv rmqbroker
sleep 15
docker compose -f docker-compose-prod.yml up -d
