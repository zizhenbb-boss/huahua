# huahua 项目最新代码快照
更新时间: $(date -u '+%Y-%m-%d %H:%M:%S UTC')

## 1. 目录结构
```text
.
./Dockerfile
./README.md
./REPO_CONTEXT.md
./broker.conf
./docker-compose-local.yml
./docker-compose-prod.yml
./huahua-api
./huahua-api/pom.xml
./huahua-api/src
./huahua-api/src/main
./huahua-api/src/main/java
./huahua-api/src/main/java/com
./huahua-auth
./huahua-auth/pom.xml
./huahua-auth/src
./huahua-auth/src/main
./huahua-auth/src/main/java
./huahua-auth/src/main/java/com
./huahua-auth/src/main/resources
./huahua-auth/src/main/resources/application.yml
./huahua-common
./huahua-common/huahua-common-core
./huahua-common/huahua-common-core/pom.xml
./huahua-common/huahua-common-core/src
./huahua-common/huahua-common-core/src/main
./huahua-common/huahua-common-core/src/main/java
./huahua-common/huahua-common-core/src/main/resources
./huahua-common/huahua-common-mq
./huahua-common/huahua-common-mq/pom.xml
./huahua-common/huahua-common-mq/src
./huahua-common/huahua-common-mq/src/main
./huahua-common/huahua-common-mq/src/main/java
./huahua-common/huahua-common-mq/src/main/resources
./huahua-common/huahua-common-redis
./huahua-common/huahua-common-redis/pom.xml
./huahua-common/huahua-common-redis/src
./huahua-common/huahua-common-redis/src/main
./huahua-common/huahua-common-redis/src/main/java
./huahua-common/huahua-common-redis/src/main/resources
./huahua-common/pom.xml
./huahua-gateway
./huahua-gateway/pom.xml
./huahua-gateway/src
./huahua-gateway/src/main
./huahua-gateway/src/main/java
./huahua-gateway/src/main/java/com
./huahua-gateway/src/main/resources
./huahua-gateway/src/main/resources/application.yml
./huahua-marketing
./huahua-marketing/pom.xml
./huahua-marketing/src
./huahua-marketing/src/main
./huahua-marketing/src/main/java
./huahua-marketing/src/main/java/com
./huahua-marketing/src/main/resources
./huahua-marketing/src/main/resources/application.yml
./huahua-order
./huahua-order/pom.xml
./huahua-order/src
./huahua-order/src/main
./huahua-order/src/main/java
./huahua-order/src/main/java/com
./huahua-order/src/main/resources
./huahua-order/src/main/resources/application.yml
./huahua-product
./huahua-product/pom.xml
./huahua-product/src
./huahua-product/src/main
./huahua-product/src/main/java
./huahua-product/src/main/java/com
./huahua-product/src/main/resources
./huahua-product/src/main/resources/application.yml
./huahua-web
./huahua-web/index.html
./huahua-web/package-lock.json
./huahua-web/package.json
./huahua-web/src
./huahua-web/src/main.js
./huahua-web/src/style.css
./huahua-web/vite.config.js
./install.sh
./pom.xml
./sql
./sql/init.sql
```

## 2. 核心文件内容
### File: ./broker.conf
```conf
brokerClusterName = DefaultCluster
brokerName = broker-a
brokerId = 0
deleteWhen = 04
fileReservedTime = 48
brokerRole = ASYNC_MASTER
flushDiskType = ASYNC_FLUSH
brokerIP1 = 127.0.0.1
autoCreateTopicEnable = true

```

### File: ./docker-compose-local.yml
```yml
services:
  mysql:
    image: mysql:8.0
    container_name: huahua-mysql
    ports:
      - "3306:3306"
    environment:
      MYSQL_ROOT_PASSWORD: root
      TZ: Asia/Shanghai
    volumes:
      - ./sql/init.sql:/docker-entrypoint-initdb.d/init.sql
    command: --character-set-server=utf8mb4 --collation-server=utf8mb4_general_ci

  redis:
    image: redis:7.2-alpine
    container_name: huahua-redis
    ports:
      - "6379:6379"

  nacos:
    image: nacos/nacos-server:v2.3.2-slim
    container_name: huahua-nacos
    ports:
      - "8848:8848"
      - "9848:9848"
    environment:
      MODE: standalone
      JVM_XMS: 512m
      JVM_XMX: 512m

  rmqnamesrv:
    image: apache/rocketmq:5.1.4
    container_name: huahua-rmqnamesrv
    ports:
      - "9876:9876"
    environment:
      JAVA_OPT_EXT: "-Xms256m -Xmx256m"
    command: sh mqnamesrv

  rmqbroker:
    image: apache/rocketmq:5.1.4
    container_name: huahua-rmqbroker
    ports:
      - "10909:10909"
      - "10911:10911"
    depends_on:
      - rmqnamesrv
    volumes:
      - ./broker.conf:/home/rocketmq/rocketmq-5.1.4/conf/broker.conf
    environment:
      NAMESRV_ADDR: rmqnamesrv:9876
      JAVA_OPT_EXT: "-Xms512m -Xmx512m"
    command: sh mqbroker -n rmqnamesrv:9876 -c /home/rocketmq/rocketmq-5.1.4/conf/broker.conf

```

### File: ./docker-compose-prod.yml
```yml
services:
  # ================= 1. 基础中间件 =================
  mysql:
    image: mysql:8.0
    container_name: huahua-mysql
    restart: always
    ports:
      - "3306:3306"
    environment:
      MYSQL_ROOT_PASSWORD: root
      TZ: Asia/Shanghai
    volumes:
      - ./sql/init.sql:/docker-entrypoint-initdb.d/init.sql
      - mysql_data:/var/lib/mysql
    command: --character-set-server=utf8mb4 --collation-server=utf8mb4_general_ci --innodb_buffer_pool_size=2G --max_connections=1000
    deploy:
      resources:
        limits:
          memory: 4G

  redis:
    image: redis:7.2-alpine
    container_name: huahua-redis
    restart: always
    ports:
      - "6379:6379"
    command: redis-server --maxmemory 1536mb --maxmemory-policy allkeys-lru
    deploy:
      resources:
        limits:
          memory: 2G

  nacos:
    image: nacos/nacos-server:v2.3.2
    container_name: huahua-nacos
    restart: always
    ports:
      - "8848:8848"
      - "9848:9848"
    environment:
      MODE: standalone
      JVM_XMS: 1g
      JVM_XMX: 1g
    deploy:
      resources:
        limits:
          memory: 1.5G

  sentinel:
    image: bladex/sentinel-dashboard:1.8.6
    container_name: huahua-sentinel
    restart: always
    ports:
      - "8858:8858"
    environment:
      JAVA_OPTS: "-Dserver.port=8858 -Dcsp.sentinel.dashboard.server=localhost:8858 -Dproject.name=sentinel-dashboard -Xms256m -Xmx512m"
    deploy:
      resources:
        limits:
          memory: 1G

  rmqnamesrv:
    image: apache/rocketmq:5.1.4
    container_name: huahua-rmqnamesrv
    restart: always
    ports:
      - "9876:9876"
    environment:
      JAVA_OPT_EXT: "-Xms512m -Xmx512m"
    command: sh mqnamesrv
    deploy:
      resources:
        limits:
          memory: 1G

  rmqbroker:
    image: apache/rocketmq:5.1.4
    container_name: huahua-rmqbroker
    restart: always
    ports:
      - "10909:10909"
      - "10911:10911"
    depends_on:
      - rmqnamesrv
    volumes:
      - ./broker.conf:/home/rocketmq/rocketmq-5.1.4/conf/broker.conf
    environment:
      NAMESRV_ADDR: rmqnamesrv:9876
      JAVA_OPT_EXT: "-Xms1g -Xmx1g"
    command: sh mqbroker -n rmqnamesrv:9876 -c /home/rocketmq/rocketmq-5.1.4/conf/broker.conf
    deploy:
      resources:
        limits:
          memory: 2G

  # ================= 2. 业务微服务集群 =================
  huahua-gateway:
    image: huahua-gateway:1.0
    container_name: huahua-gateway
    network_mode: host  # 网关直接用 host 网络，消除 Docker 虚拟网桥在高并发下的丢包损耗
    environment:
      NACOS_ADDR: 127.0.0.1:8848
      SENTINEL_DASHBOARD: 127.0.0.1:8858
      JAVA_OPTS: "-Xms1g -Xmx1g"
    depends_on:
      - nacos

  huahua-auth:
    image: huahua-auth:1.0
    container_name: huahua-auth
    network_mode: host
    environment:
      NACOS_ADDR: 127.0.0.1:8848
      JAVA_OPTS: "-Xms512m -Xmx512m"
    depends_on:
      - nacos

  huahua-product-1:
    image: huahua-product:1.0
    container_name: huahua-product-1
    network_mode: host
    environment:
      SERVER_PORT: 8082
      WORKER_ID: 1
      SENTINEL_PORT: 8721
      MYSQL_HOST: 127.0.0.1
      REDIS_HOST: 127.0.0.1
      NACOS_ADDR: 127.0.0.1:8848
      SENTINEL_DASHBOARD: 127.0.0.1:8858
      JAVA_OPTS: "-Xms1g -Xmx1g"
    depends_on:
      - mysql
      - redis
      - nacos

  huahua-product-2:
    image: huahua-product:1.0
    container_name: huahua-product-2
    network_mode: host
    environment:
      SERVER_PORT: 8182
      WORKER_ID: 2
      SENTINEL_PORT: 8722
      MYSQL_HOST: 127.0.0.1
      REDIS_HOST: 127.0.0.1
      NACOS_ADDR: 127.0.0.1:8848
      SENTINEL_DASHBOARD: 127.0.0.1:8858
      JAVA_OPTS: "-Xms1g -Xmx1g"
    depends_on:
      - mysql
      - redis
      - nacos

  huahua-order-1:
    image: huahua-order:1.0
    container_name: huahua-order-1
    network_mode: host
    environment:
      SERVER_PORT: 8083
      WORKER_ID: 1
      SENTINEL_PORT: 8723
      MYSQL_HOST: 127.0.0.1
      REDIS_HOST: 127.0.0.1
      NACOS_ADDR: 127.0.0.1:8848
      ROCKETMQ_NAMESRV: 127.0.0.1:9876
      SENTINEL_DASHBOARD: 127.0.0.1:8858
      JAVA_OPTS: "-Xms1g -Xmx1g"
    depends_on:
      - mysql
      - redis
      - nacos
      - rmqbroker

  huahua-order-2:
    image: huahua-order:1.0
    container_name: huahua-order-2
    network_mode: host
    environment:
      SERVER_PORT: 8183
      WORKER_ID: 2
      SENTINEL_PORT: 8724
      MYSQL_HOST: 127.0.0.1
      REDIS_HOST: 127.0.0.1
      NACOS_ADDR: 127.0.0.1:8848
      ROCKETMQ_NAMESRV: 127.0.0.1:9876
      SENTINEL_DASHBOARD: 127.0.0.1:8858
      JAVA_OPTS: "-Xms1g -Xmx1g"
    depends_on:
      - mysql
      - redis
      - nacos
      - rmqbroker

  huahua-marketing:
    image: huahua-marketing:1.0
    container_name: huahua-marketing
    network_mode: host
    environment:
      MYSQL_HOST: 127.0.0.1
      NACOS_ADDR: 127.0.0.1:8848
      SENTINEL_DASHBOARD: 127.0.0.1:8858
      JAVA_OPTS: "-Xms512m -Xmx512m"
    depends_on:
      - mysql
      - nacos

volumes:
  mysql_data:

```

### File: ./huahua-api/pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.huahua</groupId>
        <artifactId>huahua</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>huahua-api</artifactId>
    <name>huahua-api</name>
    <description>服务间 Feign 接口与 DTO 契约</description>

    <dependencies>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-openfeign</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-loadbalancer</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
    </dependencies>
</project>

```

### File: ./huahua-api/src/main/java/com/huahua/api/dto/CouponPreviewRequest.java
```java
package com.huahua.api.dto;

import jakarta.validation.constraints.NotNull;

public record CouponPreviewRequest(
        @NotNull(message = "用户不能为空") Long userId,
        @NotNull(message = "商品不能为空") Long skuId,
        @NotNull(message = "金额不能为空") Long amount
) {
}

```

### File: ./huahua-api/src/main/java/com/huahua/api/dto/CouponPreviewResponse.java
```java
package com.huahua.api.dto;

public record CouponPreviewResponse(long discountAmount, String couponName, boolean degraded) {

    public static CouponPreviewResponse whenDegraded() {
        return new CouponPreviewResponse(0L, null, true);
    }

    public static CouponPreviewResponse none() {
        return new CouponPreviewResponse(0L, null, false);
    }
}

```

### File: ./huahua-api/src/main/java/com/huahua/api/dto/ProductResponse.java
```java
package com.huahua.api.dto;

public record ProductResponse(Long id, String name, Long price, Integer stock, Integer status) {
}

```

### File: ./huahua-api/src/main/java/com/huahua/api/dto/StockDeductRequest.java
```java
package com.huahua.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockDeductRequest(
        @NotNull(message = "商品不能为空") Long skuId,
        @NotNull(message = "数量不能为空") @Min(value = 1, message = "数量至少为 1") Integer quantity,
        String orderNo
) {
}

```

### File: ./huahua-api/src/main/java/com/huahua/api/dto/StockDeductResponse.java
```java
package com.huahua.api.dto;

public record StockDeductResponse(Long skuId, Integer remain) {
}

```

### File: ./huahua-api/src/main/java/com/huahua/api/feign/MarketingCouponClient.java
```java
package com.huahua.api.feign;

import com.huahua.api.dto.CouponPreviewRequest;
import com.huahua.api.dto.CouponPreviewResponse;
import com.huahua.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "huahua-marketing", contextId = "marketingCouponClient", path = "/marketing/coupon")
public interface MarketingCouponClient {

    @PostMapping("/preview")
    Result<CouponPreviewResponse> preview(@RequestBody CouponPreviewRequest request);
}

```

### File: ./huahua-api/src/main/java/com/huahua/api/feign/ProductQueryClient.java
```java
package com.huahua.api.feign;

import com.huahua.api.dto.ProductResponse;
import com.huahua.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "huahua-product", contextId = "productQueryClient", path = "/product")
public interface ProductQueryClient {

    @GetMapping("/{id}")
    Result<ProductResponse> detail(@PathVariable("id") Long id);
}

```

### File: ./huahua-api/src/main/java/com/huahua/api/feign/ProductStockClient.java
```java
package com.huahua.api.feign;

import com.huahua.api.dto.StockDeductRequest;
import com.huahua.api.dto.StockDeductResponse;
import com.huahua.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "huahua-product", contextId = "productStockClient", path = "/product/stock")
public interface ProductStockClient {

    @PostMapping("/deduct")
    Result<StockDeductResponse> deduct(@RequestBody StockDeductRequest request);

    @PostMapping("/restore")
    Result<StockDeductResponse> restore(@RequestBody StockDeductRequest request);
}

```

### File: ./huahua-auth/pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.huahua</groupId>
        <artifactId>huahua</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>huahua-auth</artifactId>
    <name>huahua-auth</name>
    <description>认证中心，端口 8081</description>

    <dependencies>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>

```

### File: ./huahua-auth/src/main/java/com/huahua/auth/AuthApplication.java
```java
package com.huahua.auth;

import com.huahua.auth.config.AuthProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AuthProperties.class)
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}

```

### File: ./huahua-auth/src/main/java/com/huahua/auth/config/AuthProperties.java
```java
package com.huahua.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "huahua.auth")
public class AuthProperties {

    /**
     * 压测令牌接口开关。正式环境应关闭。
     */
    private boolean stressEnabled = true;

    private String demoPassword = "123456";
}

```

### File: ./huahua-auth/src/main/java/com/huahua/auth/controller/AuthController.java
```java
package com.huahua.auth.controller;

import com.huahua.auth.dto.BatchTokenResponse;
import com.huahua.auth.dto.LoginRequest;
import com.huahua.auth.dto.LoginResponse;
import com.huahua.auth.dto.UserInfoResponse;
import com.huahua.auth.service.AuthService;
import com.huahua.common.core.result.Result;
import com.huahua.common.core.web.LoginUser;
import com.huahua.common.core.web.LoginUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;
    private final LoginUserResolver loginUserResolver;

    public AuthController(AuthService authService, LoginUserResolver loginUserResolver) {
        this.authService = authService;
        this.loginUserResolver = loginUserResolver;
    }

    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    @PostMapping("/auth/token/batch")
    public Result<BatchTokenResponse> batch(@RequestParam(defaultValue = "100") int count) {
        return Result.ok(authService.batchTokens(count));
    }

    @GetMapping("/auth/me")
    public Result<UserInfoResponse> me(HttpServletRequest request) {
        LoginUser user = loginUserResolver.resolve(request);
        return Result.ok(new UserInfoResponse(user.userId(), user.username()));
    }
}

```

### File: ./huahua-auth/src/main/java/com/huahua/auth/dto/BatchTokenResponse.java
```java
package com.huahua.auth.dto;

import java.util.List;

public record BatchTokenResponse(int count, List<String> tokens) {
}

```

### File: ./huahua-auth/src/main/java/com/huahua/auth/dto/LoginRequest.java
```java
package com.huahua.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "用户名不能为空") String username,
        @NotBlank(message = "密码不能为空") String password
) {
}

```

### File: ./huahua-auth/src/main/java/com/huahua/auth/dto/LoginResponse.java
```java
package com.huahua.auth.dto;

public record LoginResponse(String token, Long userId, String username, long expireAt) {
}

```

### File: ./huahua-auth/src/main/java/com/huahua/auth/dto/UserInfoResponse.java
```java
package com.huahua.auth.dto;

public record UserInfoResponse(Long userId, String username) {
}

```

### File: ./huahua-auth/src/main/java/com/huahua/auth/service/AuthService.java
```java
package com.huahua.auth.service;

import com.huahua.auth.config.AuthProperties;
import com.huahua.auth.dto.BatchTokenResponse;
import com.huahua.auth.dto.LoginRequest;
import com.huahua.auth.dto.LoginResponse;
import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.core.jwt.JwtProperties;
import com.huahua.common.core.jwt.JwtUtil;
import com.huahua.common.core.web.LoginUser;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern STRESS_USER = Pattern.compile("u(\\d+)");

    private final AuthProperties authProperties;
    private final JwtProperties jwtProperties;
    private final JwtUtil jwtUtil;

    public AuthService(AuthProperties authProperties, JwtProperties jwtProperties, JwtUtil jwtUtil) {
        this.authProperties = authProperties;
        this.jwtProperties = jwtProperties;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        if (!authProperties.getDemoPassword().equals(request.password())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        LoginUser user = resolve(request.username());
        String token = jwtUtil.create(user.userId(), user.username());
        long expireAt = System.currentTimeMillis() + jwtProperties.getTtl().toMillis();
        return new LoginResponse(token, user.userId(), user.username(), expireAt);
    }

    public BatchTokenResponse batchTokens(int count) {
        if (!authProperties.isStressEnabled()) {
            throw new BusinessException(403, "压测令牌接口未开启");
        }
        if (count < 1 || count > 10000) {
            throw new BusinessException(400, "数量范围是 1 到 10000");
        }
        List<String> tokens = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            tokens.add(jwtUtil.create((long) i, "u" + i, jwtUtil.stressTtl()));
        }
        return new BatchTokenResponse(tokens.size(), tokens);
    }

    private LoginUser resolve(String username) {
        if ("admin".equals(username)) {
            return new LoginUser(1L, "admin");
        }
        Matcher matcher = STRESS_USER.matcher(username);
        if (matcher.matches()) {
            return new LoginUser(Long.valueOf(matcher.group(1)), username);
        }
        throw new BusinessException(401, "用户名或密码错误");
    }
}

```

### File: ./huahua-auth/src/main/resources/application.yml
```yml
server:
  port: 8081
  shutdown: graceful

spring:
  application:
    name: huahua-auth
  lifecycle:
    timeout-per-shutdown-phase: 20s
  config:
    import: optional:nacos:huahua-auth.yaml
  cloud:
    nacos:
      username: ${NACOS_USERNAME:nacos}
      password: ${NACOS_PASSWORD:nacos}
      discovery:
        server-addr: ${NACOS_ADDR:127.0.0.1:8848}
        fail-fast: false
      config:
        server-addr: ${NACOS_ADDR:127.0.0.1:8848}
        file-extension: yaml
        timeout: 3000
        import-check:
          enabled: false

huahua:
  jwt:
    secret: ${JWT_SECRET:huahuadxcxcccxdwdwqdwqdwqdqwdsadsadsafscscvdsvcdscdscs}
    ttl: 2h
    stress-ttl: 24h
  auth:
    stress-enabled: true
    demo-password: "123456"
  snowflake:
    worker-id: ${WORKER_ID:1}
    datacenter-id: 4

management:
  endpoints:
    web:
      exposure:
        include: health,info

```

### File: ./huahua-common/huahua-common-core/pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.huahua</groupId>
        <artifactId>huahua-common</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>huahua-common-core</artifactId>
    <name>huahua-common-core</name>
    <description>统一响应体、全局异常、雪花算法与 JWT</description>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-autoconfigure</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-configuration-processor</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
        </dependency>
        <!-- 可选：只在编译 Servlet 异常处理时使用，不传递给 WebFlux 网关 -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-web</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-webmvc</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>jakarta.servlet</groupId>
            <artifactId>jakarta.servlet-api</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/config/HuahuaCoreAutoConfiguration.java
```java
package com.huahua.common.core.config;

import com.huahua.common.core.id.SnowflakeIdGenerator;
import com.huahua.common.core.id.SnowflakeProperties;
import com.huahua.common.core.jwt.JwtProperties;
import com.huahua.common.core.jwt.JwtUtil;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties({SnowflakeProperties.class, JwtProperties.class})
public class HuahuaCoreAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SnowflakeIdGenerator snowflakeIdGenerator(SnowflakeProperties properties) {
        return new SnowflakeIdGenerator(properties.getWorkerId(), properties.getDatacenterId());
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtUtil jwtUtil(JwtProperties properties) {
        return new JwtUtil(properties);
    }
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/config/WebMvcExceptionAutoConfiguration.java
```java
package com.huahua.common.core.config;

import com.huahua.common.core.exception.GlobalExceptionHandler;
import com.huahua.common.core.jwt.JwtUtil;
import com.huahua.common.core.web.LoginUserResolver;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.DispatcherServlet;

@AutoConfiguration(after = HuahuaCoreAutoConfiguration.class)
@ConditionalOnClass(DispatcherServlet.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class WebMvcExceptionAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    public LoginUserResolver loginUserResolver(JwtUtil jwtUtil) {
        return new LoginUserResolver(jwtUtil);
    }
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/exception/BusinessException.java
```java
package com.huahua.common.core.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(500, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/exception/GlobalExceptionHandler.java
```java
package com.huahua.common.core.exception;

import com.huahua.common.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException exception) {
        HttpStatus status = resolveStatus(exception.getCode());
        return ResponseEntity.status(status).body(Result.fail(exception.getCode(), exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        if (message.isBlank()) {
            message = "请求参数不合法";
        }
        return ResponseEntity.badRequest().body(Result.fail(400, message));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<Void>> handleNotFound(NoResourceFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.fail(404, "资源不存在"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleUnexpected(Exception exception) {
        log.error("未处理异常", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.fail(500, "系统繁忙，请稍后重试"));
    }

    private HttpStatus resolveStatus(int code) {
        HttpStatus status = HttpStatus.resolve(code);
        if (status == null) {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return status;
    }
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/id/SnowflakeIdGenerator.java
```java
package com.huahua.common.core.id;

/**
 * 雪花算法发号器。多实例部署时用 datacenterId + workerId 区分，避免主键冲突。
 */
public class SnowflakeIdGenerator {

    private static final long EPOCH = 1_704_067_200_000L;
    private static final long WORKER_ID_BITS = 5L;
    private static final long DATACENTER_ID_BITS = 5L;
    private static final long SEQUENCE_BITS = 12L;

    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);
    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;

    private final long workerId;
    private final long datacenterId;
    private long sequence = 0L;
    private long lastTimestamp = -1L;

    public SnowflakeIdGenerator(long workerId, long datacenterId) {
        if (workerId < 0 || workerId > MAX_WORKER_ID) {
            throw new IllegalArgumentException("workerId 超出范围 0-" + MAX_WORKER_ID);
        }
        if (datacenterId < 0 || datacenterId > MAX_DATACENTER_ID) {
            throw new IllegalArgumentException("datacenterId 超出范围 0-" + MAX_DATACENTER_ID);
        }
        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }

    public synchronized long nextId() {
        long timestamp = currentTime();
        if (timestamp < lastTimestamp) {
            long backward = lastTimestamp - timestamp;
            if (backward > 5) {
                throw new IllegalStateException("时钟回拨过大，拒绝发号: " + backward + "ms");
            }
            timestamp = lastTimestamp;
        }
        if (timestamp == lastTimestamp) {
            sequence = (sequence + 1) & SEQUENCE_MASK;
            if (sequence == 0) {
                timestamp = waitNextMillis(lastTimestamp);
            }
        } else {
            sequence = 0L;
        }
        lastTimestamp = timestamp;
        return ((timestamp - EPOCH) << TIMESTAMP_SHIFT)
                | (datacenterId << DATACENTER_ID_SHIFT)
                | (workerId << WORKER_ID_SHIFT)
                | sequence;
    }

    private long waitNextMillis(long last) {
        long timestamp = currentTime();
        while (timestamp <= last) {
            timestamp = currentTime();
        }
        return timestamp;
    }

    private long currentTime() {
        return System.currentTimeMillis();
    }
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/id/SnowflakeProperties.java
```java
package com.huahua.common.core.id;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "huahua.snowflake")
public class SnowflakeProperties {

    /**
     * 工作节点，范围 0-31。同一数据中心内的多个实例必须不同。
     */
    private long workerId = 1;

    /**
     * 数据中心，范围 0-31。商品、订单、营销默认使用不同数据中心。
     */
    private long datacenterId = 1;
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/jwt/JwtPayload.java
```java
package com.huahua.common.core.jwt;

public record JwtPayload(Long userId, String username) {
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/jwt/JwtProperties.java
```java
package com.huahua.common.core.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Data
@ConfigurationProperties(prefix = "huahua.jwt")
public class JwtProperties {

    /**
     * HS256 密钥，至少 32 字节。网关和认证中心必须一致。
     */
    private String secret = "huahua-demo-jwt-secret-key-32b!";

    private Duration ttl = Duration.ofHours(2);

    private Duration stressTtl = Duration.ofHours(24);
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/jwt/JwtUtil.java
```java
package com.huahua.common.core.jwt;

import com.huahua.common.core.exception.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

public class JwtUtil {

    private final JwtProperties properties;
    private final SecretKey key;

    public JwtUtil(JwtProperties properties) {
        if (properties.getSecret() == null || properties.getSecret().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("huahua.jwt.secret 至少需要 32 字节");
        }
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String create(Long userId, String username, Duration ttl) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + ttl.toMillis());
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(key)
                .compact();
    }

    public String create(Long userId, String username) {
        return create(userId, username, properties.getTtl());
    }

    public JwtPayload parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return new JwtPayload(Long.valueOf(claims.getSubject()), claims.get("username", String.class));
        } catch (JwtException | IllegalArgumentException exception) {
            throw new BusinessException(401, "访问令牌无效或已过期");
        }
    }

    public Duration stressTtl() {
        return properties.getStressTtl();
    }
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/result/Result.java
```java
package com.huahua.common.core.result;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class Result<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int code;
    private String message;
    private T data;
    private long timestamp;

    public static <T> Result<T> ok(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    public static Result<Void> ok() {
        return ok(null);
    }

    public static <T> Result<T> fail(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/web/LoginUser.java
```java
package com.huahua.common.core.web;

public record LoginUser(Long userId, String username) {
}

```

### File: ./huahua-common/huahua-common-core/src/main/java/com/huahua/common/core/web/LoginUserResolver.java
```java
package com.huahua.common.core.web;

import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.core.jwt.JwtPayload;
import com.huahua.common.core.jwt.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;

/**
 * 优先信任网关写入的用户头；直连服务调试时再解析 Authorization。
 */
public class LoginUserResolver {

    private final JwtUtil jwtUtil;

    public LoginUserResolver(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    public LoginUser resolve(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        if (StringUtils.hasText(userId)) {
            return new LoginUser(Long.valueOf(userId), request.getHeader("X-Username"));
        }
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            JwtPayload payload = jwtUtil.parse(authorization.substring(7).trim());
            return new LoginUser(payload.userId(), payload.username());
        }
        throw new BusinessException(401, "未登录");
    }
}

```

### File: ./huahua-common/huahua-common-mq/pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.huahua</groupId>
        <artifactId>huahua-common</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>huahua-common-mq</artifactId>
    <name>huahua-common-mq</name>
    <description>RocketMQ 消息体、生产者封装与消费幂等</description>

    <dependencies>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-core</artifactId>
        </dependency>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>org.apache.rocketmq</groupId>
            <artifactId>rocketmq-spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-json</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>

```

### File: ./huahua-common/huahua-common-mq/src/main/java/com/huahua/common/mq/codec/MqMessageCodec.java
```java
package com.huahua.common.mq.codec;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huahua.common.mq.model.MqMessage;

import java.io.IOException;

public class MqMessageCodec {

    private final ObjectMapper objectMapper;

    public MqMessageCodec(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String write(MqMessage<?> message) {
        try {
            return objectMapper.writeValueAsString(message);
        } catch (IOException exception) {
            throw new IllegalStateException("消息序列化失败", exception);
        }
    }

    public <T> MqMessage<T> parse(String json, Class<T> payloadType) {
        try {
            JsonNode node = objectMapper.readTree(json);
            MqMessage<T> message = new MqMessage<>();
            message.setMessageId(text(node, "messageId"));
            message.setTopic(text(node, "topic"));
            message.setTag(text(node, "tag"));
            message.setBornTimestamp(node.path("bornTimestamp").asLong());
            JsonNode payload = node.get("payload");
            if (payload != null && !payload.isNull()) {
                message.setPayload(objectMapper.treeToValue(payload, payloadType));
            }
            return message;
        } catch (IOException exception) {
            throw new IllegalStateException("消息反序列化失败", exception);
        }
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        return value.asText();
    }
}

```

### File: ./huahua-common/huahua-common-mq/src/main/java/com/huahua/common/mq/config/HuahuaMqAutoConfiguration.java
```java
package com.huahua.common.mq.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.huahua.common.core.id.SnowflakeIdGenerator;
import com.huahua.common.mq.codec.MqMessageCodec;
import com.huahua.common.mq.idempotent.MqIdempotentExecutor;
import com.huahua.common.mq.producer.MqProducer;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

@AutoConfiguration
@ConditionalOnClass(RocketMQTemplate.class)
public class HuahuaMqAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MqMessageCodec mqMessageCodec(ObjectMapper objectMapper) {
        return new MqMessageCodec(objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public MqProducer mqProducer(RocketMQTemplate rocketMQTemplate,
                                 SnowflakeIdGenerator idGenerator,
                                 MqMessageCodec mqMessageCodec) {
        return new MqProducer(rocketMQTemplate, idGenerator, mqMessageCodec);
    }

    @Bean
    @ConditionalOnMissingBean
    public MqIdempotentExecutor mqIdempotentExecutor(StringRedisTemplate stringRedisTemplate) {
        return new MqIdempotentExecutor(stringRedisTemplate);
    }
}

```

### File: ./huahua-common/huahua-common-mq/src/main/java/com/huahua/common/mq/idempotent/MqIdempotentExecutor.java
```java
package com.huahua.common.mq.idempotent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;

import java.time.Duration;

/**
 * 消费幂等。处理成功后写入 DONE；失败不写标记，交给 RocketMQ 重试。
 * 业务表唯一键仍然是最终防线。
 */
@Slf4j
public class MqIdempotentExecutor {

    private final StringRedisTemplate stringRedisTemplate;

    public MqIdempotentExecutor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void execute(String messageId, Runnable action) {
        if (!StringUtils.hasText(messageId)) {
            throw new IllegalArgumentException("messageId 不能为空");
        }
        String key = "mq:idem:" + messageId;
        String state = stringRedisTemplate.opsForValue().get(key);
        if ("DONE".equals(state)) {
            log.info("幂等命中，跳过重复消息 messageId={}", messageId);
            return;
        }
        action.run();
        stringRedisTemplate.opsForValue().set(key, "DONE", Duration.ofDays(1));
    }
}

```

### File: ./huahua-common/huahua-common-mq/src/main/java/com/huahua/common/mq/model/MqMessage.java
```java
package com.huahua.common.mq.model;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 统一消息信封。payload 由各业务定义，消费端按已知类型还原。
 */
@Data
public class MqMessage<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String messageId;
    private String topic;
    private String tag;
    private long bornTimestamp;
    private T payload;
}

```

### File: ./huahua-common/huahua-common-mq/src/main/java/com/huahua/common/mq/producer/MqProducer.java
```java
package com.huahua.common.mq.producer;

import com.huahua.common.core.id.SnowflakeIdGenerator;
import com.huahua.common.mq.codec.MqMessageCodec;
import com.huahua.common.mq.model.MqMessage;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.util.MimeTypeUtils;

public class MqProducer {

    private final RocketMQTemplate rocketMQTemplate;
    private final SnowflakeIdGenerator idGenerator;
    private final MqMessageCodec codec;

    public MqProducer(RocketMQTemplate rocketMQTemplate, SnowflakeIdGenerator idGenerator, MqMessageCodec codec) {
        this.rocketMQTemplate = rocketMQTemplate;
        this.idGenerator = idGenerator;
        this.codec = codec;
    }

    public String send(String topic, String tag, Object payload) {
        return doSend(topic, tag, payload, 0);
    }

    /**
     * @param delayLevel RocketMQ 固定延迟级别，4 约 30 秒，16 约 30 分钟
     */
    public String sendDelay(String topic, String tag, Object payload, int delayLevel) {
        return doSend(topic, tag, payload, delayLevel);
    }

    private String doSend(String topic, String tag, Object payload, int delayLevel) {
        MqMessage<Object> envelope = new MqMessage<>();
        envelope.setMessageId(String.valueOf(idGenerator.nextId()));
        envelope.setTopic(topic);
        envelope.setTag(tag);
        envelope.setBornTimestamp(System.currentTimeMillis());
        envelope.setPayload(payload);
        Message<String> message = MessageBuilder.withPayload(codec.write(envelope))
                .setHeader("KEYS", envelope.getMessageId())
                .setHeader("contentType", MimeTypeUtils.TEXT_PLAIN_VALUE)
                .build();
        String destination = topic + ":" + tag;
        SendResult result = delayLevel > 0
                ? rocketMQTemplate.syncSend(destination, message, 3000, delayLevel)
                : rocketMQTemplate.syncSend(destination, message, 3000);
        if (result == null || result.getSendStatus() != SendStatus.SEND_OK) {
            throw new IllegalStateException("消息发送失败: " + (result == null ? "null" : result.getSendStatus()));
        }
        return envelope.getMessageId();
    }
}

```

### File: ./huahua-common/huahua-common-redis/pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.huahua</groupId>
        <artifactId>huahua-common</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>huahua-common-redis</artifactId>
    <name>huahua-common-redis</name>
    <description>Redis 序列化、分布式锁注解与 Lua 脚本加载</description>

    <dependencies>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-json</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-aop</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>

```

### File: ./huahua-common/huahua-common-redis/src/main/java/com/huahua/common/redis/config/HuahuaRedisAutoConfiguration.java
```java
package com.huahua.common.redis.config;

import com.huahua.common.redis.lock.DistributedLockAspect;
import com.huahua.common.redis.script.LuaScriptLoader;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@AutoConfiguration
@AutoConfigureBefore(RedisAutoConfiguration.class)
@ConditionalOnClass(RedisConnectionFactory.class)
public class HuahuaRedisAutoConfiguration {

    /**
     * key 使用字符串，value 使用 JSON。先于 Spring Boot 默认模板注册，避免 JDK 序列化。
     */
    @Bean
    @ConditionalOnMissingBean(name = "redisTemplate")
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    @ConditionalOnMissingBean
    public LuaScriptLoader luaScriptLoader(StringRedisTemplate stringRedisTemplate, ApplicationContext applicationContext) {
        return new LuaScriptLoader(stringRedisTemplate, applicationContext);
    }

    @Bean
    @ConditionalOnMissingBean
    public DistributedLockAspect distributedLockAspect(StringRedisTemplate stringRedisTemplate,
                                                       LuaScriptLoader luaScriptLoader) {
        return new DistributedLockAspect(stringRedisTemplate, luaScriptLoader);
    }
}

```

### File: ./huahua-common/huahua-common-redis/src/main/java/com/huahua/common/redis/lock/DistributedLock.java
```java
package com.huahua.common.redis.lock;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 基于 Redis 的分布式锁。key 是 SpEL，字符串字面量需要加单引号，例如 {@code 'stock:' + #skuId}。
 * 只对 Spring 代理调用的 public 方法生效。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DistributedLock {

    String key();

    long waitSeconds() default 3;

    long leaseSeconds() default 10;
}

```

### File: ./huahua-common/huahua-common-redis/src/main/java/com/huahua/common/redis/lock/DistributedLockAspect.java
```java
package com.huahua.common.redis.lock;

import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.redis.script.LuaScriptLoader;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Slf4j
@Aspect
public class DistributedLockAspect {

    private static final ExpressionParser PARSER = new SpelExpressionParser();
    private static final DefaultParameterNameDiscoverer NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    private final StringRedisTemplate stringRedisTemplate;
    private final LuaScriptLoader luaScriptLoader;

    public DistributedLockAspect(StringRedisTemplate stringRedisTemplate, LuaScriptLoader luaScriptLoader) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.luaScriptLoader = luaScriptLoader;
    }

    @Around("@annotation(distributedLock)")
    public Object around(ProceedingJoinPoint joinPoint, DistributedLock distributedLock) throws Throwable {
        String redisKey = "lock:" + resolveKey(joinPoint, distributedLock.key());
        String token = UUID.randomUUID().toString();
        long deadline = System.nanoTime() + Duration.ofSeconds(distributedLock.waitSeconds()).toNanos();
        while (!tryLock(redisKey, token, distributedLock.leaseSeconds())) {
            if (System.nanoTime() >= deadline) {
                throw new BusinessException(429, "系统繁忙，请稍后重试");
            }
            if (!sleepBriefly()) {
                throw new BusinessException(429, "系统繁忙，请稍后重试");
            }
        }
        try {
            return joinPoint.proceed();
        } finally {
            unlock(redisKey, token);
        }
    }

    private boolean tryLock(String key, String token, long leaseSeconds) {
        Boolean locked = stringRedisTemplate.opsForValue()
                .setIfAbsent(key, token, Duration.ofSeconds(leaseSeconds));
        return Boolean.TRUE.equals(locked);
    }

    private void unlock(String key, String token) {
        try {
            luaScriptLoader.executeLong("unlock", List.of(key), token);
        } catch (RuntimeException exception) {
            log.warn("释放分布式锁失败 key={}", key, exception);
        }
    }

    private String resolveKey(ProceedingJoinPoint joinPoint, String expression) {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        StandardEvaluationContext context = new StandardEvaluationContext();
        String[] names = NAME_DISCOVERER.getParameterNames(method);
        Object[] args = joinPoint.getArgs();
        if (names != null) {
            for (int i = 0; i < names.length && i < args.length; i++) {
                context.setVariable(names[i], args[i]);
            }
        }
        String key = PARSER.parseExpression(expression).getValue(context, String.class);
        if (key == null || key.isBlank()) {
            throw new BusinessException("分布式锁 key 为空");
        }
        return key;
    }

    private boolean sleepBriefly() {
        try {
            Thread.sleep(50L);
            return true;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}

```

### File: ./huahua-common/huahua-common-redis/src/main/java/com/huahua/common/redis/script/LuaScriptLoader.java
```java
package com.huahua.common.redis.script;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 启动时加载 classpath 下全部 lua 脚本，业务侧按文件名调用。
 */
@Slf4j
public class LuaScriptLoader {

    private final StringRedisTemplate stringRedisTemplate;
    private final org.springframework.context.ApplicationContext applicationContext;
    private final Map<String, DefaultRedisScript<Long>> scripts = new ConcurrentHashMap<>();

    public LuaScriptLoader(StringRedisTemplate stringRedisTemplate,
                           org.springframework.context.ApplicationContext applicationContext) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.applicationContext = applicationContext;
    }

    @PostConstruct
    public void load() throws IOException {
        Resource[] resources = applicationContext.getResources("classpath*:lua/*.lua");
        for (Resource resource : resources) {
            String filename = resource.getFilename();
            if (filename == null || !filename.endsWith(".lua")) {
                continue;
            }
            String name = filename.substring(0, filename.length() - 4);
            try (InputStream inputStream = resource.getInputStream()) {
                String text = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
                DefaultRedisScript<Long> script = new DefaultRedisScript<>();
                script.setScriptText(text);
                script.setResultType(Long.class);
                scripts.put(name, script);
            }
        }
        log.info("已加载 Lua 脚本: {}", scripts.keySet());
    }

    public Long executeLong(String scriptName, List<String> keys, String... args) {
        DefaultRedisScript<Long> script = scripts.get(scriptName);
        if (script == null) {
            throw new IllegalStateException("未找到 Lua 脚本: " + scriptName);
        }
        return stringRedisTemplate.execute(script, keys, (Object[]) args);
    }
}

```

### File: ./huahua-common/huahua-common-redis/src/main/resources/lua/stock_deduct.lua
```lua
-- KEYS[1] 库存键
-- ARGV[1] 扣减数量
-- 返回值：剩余库存；-1 库存不足；-2 未预热
local stock = redis.call('get', KEYS[1])
if not stock then
    return -2
end
local current = tonumber(stock)
local quantity = tonumber(ARGV[1])
if current < quantity then
    return -1
end
return redis.call('decrby', KEYS[1], quantity)

```

### File: ./huahua-common/huahua-common-redis/src/main/resources/lua/stock_restore.lua
```lua
-- KEYS[1] 库存键
-- ARGV[1] 归还数量
-- 返回值：剩余库存；-2 未预热
if redis.call('exists', KEYS[1]) == 0 then
    return -2
end
return redis.call('incrby', KEYS[1], tonumber(ARGV[1]))

```

### File: ./huahua-common/huahua-common-redis/src/main/resources/lua/unlock.lua
```lua
if redis.call('get', KEYS[1]) == ARGV[1] then
    return redis.call('del', KEYS[1])
else
    return 0
end

```

### File: ./huahua-common/pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.huahua</groupId>
        <artifactId>huahua</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>huahua-common</artifactId>
    <packaging>pom</packaging>
    <name>huahua-common</name>
    <description>公共基础模块，不单独部署，打成 Jar 供业务引用</description>

    <modules>
        <module>huahua-common-core</module>
        <module>huahua-common-redis</module>
        <module>huahua-common-mq</module>
    </modules>
</project>

```

### File: ./huahua-gateway/pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.huahua</groupId>
        <artifactId>huahua</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>huahua-gateway</artifactId>
    <name>huahua-gateway</name>
    <description>统一接入网关，端口 8080</description>

    <dependencies>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-gateway</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-loadbalancer</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-sentinel</artifactId>
            <exclusions>
                <exclusion>
                    <groupId>com.alibaba.csp</groupId>
                    <artifactId>sentinel-spring-webmvc-v6x-adapter</artifactId>
                </exclusion>
                <exclusion>
                    <groupId>org.springframework.boot</groupId>
                    <artifactId>spring-boot-starter-web</artifactId>
                </exclusion>
            </exclusions>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-alibaba-sentinel-gateway</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>

```

### File: ./huahua-gateway/src/main/java/com/huahua/gateway/GatewayApplication.java
```java
package com.huahua.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}

```

### File: ./huahua-gateway/src/main/java/com/huahua/gateway/config/GatewaySentinelConfiguration.java
```java
package com.huahua.gateway.config;

import com.alibaba.csp.sentinel.adapter.gateway.common.SentinelGatewayConstants;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayFlowRule;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayRuleManager;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.BlockRequestHandler;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.GatewayCallbackManager;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.huahua.common.core.result.Result;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerResponse;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class GatewaySentinelConfiguration {

    @PostConstruct
    public void init() {
        Set<GatewayFlowRule> rules = new HashSet<>();
        rules.add(qps("huahua-auth", 100));
        rules.add(qps("huahua-product", 200));
        rules.add(qps("huahua-order", 100));
        rules.add(qps("huahua-marketing", 50));
        GatewayRuleManager.loadRules(rules);

        BlockRequestHandler handler = (exchange, throwable) -> ServerResponse.status(HttpStatus.TOO_MANY_REQUESTS)
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(Result.fail(429, "请求过于频繁，请稍后重试")));
        GatewayCallbackManager.setBlockHandler(handler);
    }

    private GatewayFlowRule qps(String routeId, double count) {
        return new GatewayFlowRule(routeId)
                .setResourceMode(SentinelGatewayConstants.RESOURCE_MODE_ROUTE_ID)
                .setGrade(RuleConstant.FLOW_GRADE_QPS)
                .setCount(count)
                .setIntervalSec(1);
    }
}

```

### File: ./huahua-gateway/src/main/java/com/huahua/gateway/filter/JwtAuthGlobalFilter.java
```java
package com.huahua.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huahua.common.core.jwt.JwtPayload;
import com.huahua.common.core.jwt.JwtUtil;
import com.huahua.common.core.result.Result;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    public JwtAuthGlobalFilter(JwtUtil jwtUtil, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (exchange.getRequest().getMethod() == HttpMethod.OPTIONS || isWhite(path)) {
            return chain.filter(exchange);
        }
        String authorization = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return unauthorized(exchange, "缺少访问令牌");
        }
        try {
            JwtPayload payload = jwtUtil.parse(authorization.substring(7).trim());
            ServerHttpRequest request = exchange.getRequest().mutate()
                    .headers(headers -> {
                        headers.remove("X-User-Id");
                        headers.remove("X-Username");
                        headers.set("X-User-Id", String.valueOf(payload.userId()));
                        headers.set("X-Username", payload.username() == null ? "" : payload.username());
                    })
                    .build();
            return chain.filter(exchange.mutate().request(request).build());
        } catch (RuntimeException exception) {
            return unauthorized(exchange, "访问令牌无效或已过期");
        }
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private boolean isWhite(String path) {
        return "/auth/login".equals(path)
                || "/auth/token/batch".equals(path)
                || path.startsWith("/actuator");
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        byte[] body;
        try {
            body = objectMapper.writeValueAsBytes(Result.fail(401, message));
        } catch (JsonProcessingException exception) {
            body = "{\"code\":401,\"message\":\"未登录\"}".getBytes();
        }
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(body);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}

```

### File: ./huahua-gateway/src/main/resources/application.yml
```yml
server:
  port: 8080
  shutdown: graceful

spring:
  application:
    name: huahua-gateway
  lifecycle:
    timeout-per-shutdown-phase: 20s
  config:
    import: optional:nacos:huahua-gateway.yaml
  cloud:
    nacos:
      username: ${NACOS_USERNAME:nacos}
      password: ${NACOS_PASSWORD:nacos}
      discovery:
        server-addr: ${NACOS_ADDR:127.0.0.1:8848}
        fail-fast: false
      config:
        server-addr: ${NACOS_ADDR:127.0.0.1:8848}
        file-extension: yaml
        timeout: 3000
        import-check:
          enabled: false
    sentinel:
      eager: true
      filter:
        enabled: false
      transport:
        dashboard: ${SENTINEL_DASHBOARD:127.0.0.1:8858}
        port: ${SENTINEL_PORT:8719}
    gateway:
      globalcors:
        add-to-simple-url-handler-mapping: true
        cors-configurations:
          '[/**]':
            allowedOriginPatterns: "*"
            allowedMethods:
              - GET
              - POST
              - PUT
              - OPTIONS
            allowedHeaders: "*"
            maxAge: 3600
      httpclient:
        connect-timeout: 1000
        response-timeout: 5s
      routes:
        - id: huahua-auth
          uri: lb://huahua-auth
          predicates:
            - Path=/auth/**
        - id: huahua-product
          uri: lb://huahua-product
          predicates:
            - Path=/product/**
        - id: huahua-order
          uri: lb://huahua-order
          predicates:
            - Path=/order/**
        - id: huahua-marketing
          uri: lb://huahua-marketing
          predicates:
            - Path=/marketing/**

huahua:
  jwt:
    secret: ${JWT_SECRET:huahuadxcxcccxdwdwqdwqdwqdqwdsadsadsafscscvdsvcdscdscs}

management:
  endpoints:
    web:
      exposure:
        include: health,info

```

### File: ./huahua-marketing/pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.huahua</groupId>
        <artifactId>huahua</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>huahua-marketing</artifactId>
    <name>huahua-marketing</name>
    <description>营销与优惠券服务，端口 8084，作为可故障注入的弱依赖</description>

    <dependencies>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-core</artifactId>
        </dependency>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-api</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-sentinel</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/MarketingApplication.java
```java
package com.huahua.marketing;

import com.huahua.marketing.config.MarketingProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(MarketingProperties.class)
@MapperScan("com.huahua.marketing.mapper")
public class MarketingApplication {

    public static void main(String[] args) {
        SpringApplication.run(MarketingApplication.class, args);
    }
}

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/config/MarketingProperties.java
```java
package com.huahua.marketing.config;

import com.huahua.marketing.fault.FaultMode;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "huahua.marketing")
public class MarketingProperties {

    private FaultMode faultMode = FaultMode.NONE;

    private long faultDelayMs = 3000;
}

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/controller/CouponController.java
```java
package com.huahua.marketing.controller;

import com.huahua.api.dto.CouponPreviewRequest;
import com.huahua.api.dto.CouponPreviewResponse;
import com.huahua.common.core.result.Result;
import com.huahua.common.core.web.LoginUser;
import com.huahua.common.core.web.LoginUserResolver;
import com.huahua.marketing.entity.CouponEntity;
import com.huahua.marketing.service.CouponService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/marketing/coupon")
public class CouponController {

    private final CouponService couponService;
    private final LoginUserResolver loginUserResolver;

    public CouponController(CouponService couponService, LoginUserResolver loginUserResolver) {
        this.couponService = couponService;
        this.loginUserResolver = loginUserResolver;
    }

    @PostMapping("/preview")
    public Result<CouponPreviewResponse> preview(@Valid @RequestBody CouponPreviewRequest request) {
        return Result.ok(couponService.preview(request));
    }

    @GetMapping("/available")
    public Result<List<CouponEntity>> available(HttpServletRequest request) {
        LoginUser user = loginUserResolver.resolve(request);
        return Result.ok(couponService.available(user.userId()));
    }
}

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/controller/FaultController.java
```java
package com.huahua.marketing.controller;

import com.huahua.common.core.result.Result;
import com.huahua.marketing.dto.FaultUpdateRequest;
import com.huahua.marketing.dto.FaultView;
import com.huahua.marketing.fault.FaultInjector;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/marketing/fault")
public class FaultController {

    private final FaultInjector faultInjector;

    public FaultController(FaultInjector faultInjector) {
        this.faultInjector = faultInjector;
    }

    @GetMapping
    public Result<FaultView> current() {
        return Result.ok(new FaultView(faultInjector.mode(), faultInjector.delayMs()));
    }

    @PutMapping
    public Result<FaultView> update(@Valid @RequestBody FaultUpdateRequest request) {
        faultInjector.update(request.mode(), request.delayMs());
        return Result.ok(new FaultView(faultInjector.mode(), faultInjector.delayMs()));
    }
}

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/dto/FaultUpdateRequest.java
```java
package com.huahua.marketing.dto;

import com.huahua.marketing.fault.FaultMode;
import jakarta.validation.constraints.NotNull;

public record FaultUpdateRequest(@NotNull(message = "故障模式不能为空") FaultMode mode, Long delayMs) {
}

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/dto/FaultView.java
```java
package com.huahua.marketing.dto;

import com.huahua.marketing.fault.FaultMode;

public record FaultView(FaultMode mode, long delayMs) {
}

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/entity/CouponEntity.java
```java
package com.huahua.marketing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_coupon")
public class CouponEntity {

    @TableId(type = IdType.INPUT)
    private Long id;
    private String name;
    private Long userId;
    private Long discountAmount;
    private Long thresholdAmount;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/fault/FaultInjector.java
```java
package com.huahua.marketing.fault;

import com.huahua.common.core.exception.BusinessException;
import com.huahua.marketing.config.MarketingProperties;
import org.springframework.stereotype.Component;

@Component
public class FaultInjector {

    private final MarketingProperties properties;

    public FaultInjector(MarketingProperties properties) {
        this.properties = properties;
    }

    public void inject() {
        FaultMode mode = properties.getFaultMode() == null ? FaultMode.NONE : properties.getFaultMode();
        switch (mode) {
            case DELAY -> delay();
            case ERROR -> throw new BusinessException(503, "营销服务故障注入");
            case NONE -> {
            }
        }
    }

    public FaultMode mode() {
        return properties.getFaultMode() == null ? FaultMode.NONE : properties.getFaultMode();
    }

    public long delayMs() {
        return properties.getFaultDelayMs();
    }

    public void update(FaultMode mode, Long delayMs) {
        properties.setFaultMode(mode);
        if (delayMs != null && delayMs > 0) {
            properties.setFaultDelayMs(delayMs);
        }
    }

    private void delay() {
        try {
            Thread.sleep(Math.max(properties.getFaultDelayMs(), 0));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException(503, "营销服务故障注入被中断");
        }
    }
}

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/fault/FaultMode.java
```java
package com.huahua.marketing.fault;

public enum FaultMode {
    NONE,
    DELAY,
    ERROR
}

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/mapper/CouponMapper.java
```java
package com.huahua.marketing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huahua.marketing.entity.CouponEntity;

public interface CouponMapper extends BaseMapper<CouponEntity> {
}

```

### File: ./huahua-marketing/src/main/java/com/huahua/marketing/service/CouponService.java
```java
package com.huahua.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huahua.api.dto.CouponPreviewRequest;
import com.huahua.api.dto.CouponPreviewResponse;
import com.huahua.marketing.entity.CouponEntity;
import com.huahua.marketing.fault.FaultInjector;
import com.huahua.marketing.mapper.CouponMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CouponService {

    private final CouponMapper couponMapper;
    private final FaultInjector faultInjector;

    public CouponService(CouponMapper couponMapper, FaultInjector faultInjector) {
        this.couponMapper = couponMapper;
        this.faultInjector = faultInjector;
    }

    public CouponPreviewResponse preview(CouponPreviewRequest request) {
        faultInjector.inject();
        CouponEntity coupon = couponMapper.selectOne(new LambdaQueryWrapper<CouponEntity>()
                .in(CouponEntity::getUserId, List.of(0L, request.userId()))
                .eq(CouponEntity::getStatus, "AVAILABLE")
                .le(CouponEntity::getThresholdAmount, request.amount())
                .orderByDesc(CouponEntity::getDiscountAmount)
                .last("limit 1"));
        if (coupon == null) {
            return CouponPreviewResponse.none();
        }
        return new CouponPreviewResponse(coupon.getDiscountAmount(), coupon.getName(), false);
    }

    public List<CouponEntity> available(Long userId) {
        faultInjector.inject();
        return couponMapper.selectList(new LambdaQueryWrapper<CouponEntity>()
                .in(CouponEntity::getUserId, List.of(0L, userId))
                .eq(CouponEntity::getStatus, "AVAILABLE")
                .orderByDesc(CouponEntity::getDiscountAmount));
    }
}

```

### File: ./huahua-marketing/src/main/resources/application.yml
```yml
server:
  port: 8084
  shutdown: graceful

spring:
  application:
    name: huahua-marketing
  lifecycle:
    timeout-per-shutdown-phase: 20s
  config:
    import: optional:nacos:huahua-marketing.yaml
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: "jdbc:mysql://${MYSQL_HOST:127.0.0.1}:${MYSQL_PORT:3306}/huahua?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
    username: ${MYSQL_USER:root}
    password: ${MYSQL_PASSWORD:root}
  cloud:
    nacos:
      username: ${NACOS_USERNAME:nacos}
      password: ${NACOS_PASSWORD:nacos}
      discovery:
        server-addr: ${NACOS_ADDR:127.0.0.1:8848}
        fail-fast: false
      config:
        server-addr: ${NACOS_ADDR:127.0.0.1:8848}
        file-extension: yaml
        timeout: 3000
        import-check:
          enabled: false
    sentinel:
      eager: true
      transport:
        dashboard: ${SENTINEL_DASHBOARD:127.0.0.1:8858}
        port: ${SENTINEL_PORT:8725}

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    banner: false
    db-config:
      id-type: input

huahua:
  snowflake:
    worker-id: ${WORKER_ID:1}
    datacenter-id: 3
  marketing:
    # none | delay | error。运行中也可以调用 /marketing/fault 切换
    fault-mode: none
    fault-delay-ms: 3000
  jwt:
    secret: ${JWT_SECRET:huahuadxcxcccxdwdwqdwqdwqdqwdsadsadsafscscvdsvcdscdscs}

management:
  endpoints:
    web:
      exposure:
        include: health,info

```

### File: ./huahua-order/pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.huahua</groupId>
        <artifactId>huahua</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>huahua-order</artifactId>
    <name>huahua-order</name>
    <description>订单中心，默认端口 8083，第二实例 8183</description>

    <dependencies>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-core</artifactId>
        </dependency>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-mq</artifactId>
        </dependency>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-api</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-sentinel</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>

```

### File: ./huahua-order/src/main/java/com/huahua/order/OrderApplication.java
```java
package com.huahua.order;

import com.huahua.order.config.OrderProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.huahua.api.feign")
@EnableConfigurationProperties(OrderProperties.class)
@MapperScan("com.huahua.order.mapper")
public class OrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
    }
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/config/MarketingDegradeConfiguration.java
```java
package com.huahua.order.config;

import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.block.degrade.circuitbreaker.CircuitBreakerStrategy;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class MarketingDegradeConfiguration {

    @PostConstruct
    public void init() {
        DegradeRule rule = new DegradeRule("marketingCouponPreview");
        rule.setGrade(CircuitBreakerStrategy.ERROR_RATIO.getType());
        rule.setCount(0.5);
        rule.setTimeWindow(10);
        rule.setMinRequestAmount(5);
        rule.setStatIntervalMs(10_000);
        DegradeRuleManager.loadRules(List.of(rule));
    }
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/config/OrderProperties.java
```java
package com.huahua.order.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "huahua.order")
public class OrderProperties {

    /**
     * 未支付订单的关单延迟级别。4 约 30 秒，便于联调；16 约 30 分钟。
     */
    private int closeDelayLevel = 4;
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/controller/OrderController.java
```java
package com.huahua.order.controller;

import com.huahua.common.core.result.Result;
import com.huahua.common.core.web.LoginUser;
import com.huahua.common.core.web.LoginUserResolver;
import com.huahua.order.dto.OrderCreateRequest;
import com.huahua.order.dto.OrderCreateResponse;
import com.huahua.order.dto.OrderView;
import com.huahua.order.service.OrderAppService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderAppService orderAppService;
    private final LoginUserResolver loginUserResolver;

    public OrderController(OrderAppService orderAppService, LoginUserResolver loginUserResolver) {
        this.orderAppService = orderAppService;
        this.loginUserResolver = loginUserResolver;
    }

    @PostMapping
    public Result<OrderCreateResponse> create(@Valid @RequestBody OrderCreateRequest request,
                                               HttpServletRequest servletRequest) {
        LoginUser user = loginUserResolver.resolve(servletRequest);
        return Result.ok(orderAppService.submit(user, request));
    }

    @GetMapping("/result")
    public Result<OrderView> result(@RequestParam String idempotencyKey, HttpServletRequest servletRequest) {
        LoginUser user = loginUserResolver.resolve(servletRequest);
        return Result.ok(orderAppService.findResult(user, idempotencyKey));
    }

    @GetMapping("/my")
    public Result<List<OrderView>> my(HttpServletRequest servletRequest) {
        LoginUser user = loginUserResolver.resolve(servletRequest);
        return Result.ok(orderAppService.myOrders(user));
    }

    @GetMapping("/{orderNo}")
    public Result<OrderView> detail(@PathVariable String orderNo, HttpServletRequest servletRequest) {
        LoginUser user = loginUserResolver.resolve(servletRequest);
        return Result.ok(orderAppService.detail(user, orderNo));
    }

    @PostMapping("/{orderNo}/pay")
    public Result<OrderView> pay(@PathVariable String orderNo, HttpServletRequest servletRequest) {
        LoginUser user = loginUserResolver.resolve(servletRequest);
        return Result.ok(orderAppService.pay(user, orderNo));
    }
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/dto/OrderCreateRequest.java
```java
package com.huahua.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderCreateRequest(
        @NotNull(message = "商品不能为空") Long skuId,
        @NotNull(message = "数量不能为空") @Min(value = 1, message = "数量至少为 1") @Max(value = 99, message = "数量过大") Integer quantity,
        @NotBlank(message = "幂等键不能为空") @Size(max = 64, message = "幂等键过长") String idempotencyKey
) {
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/dto/OrderCreateResponse.java
```java
package com.huahua.order.dto;

public record OrderCreateResponse(String messageId, String idempotencyKey, String status) {
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/dto/OrderView.java
```java
package com.huahua.order.dto;

import com.huahua.order.entity.OrderEntity;

import java.time.LocalDateTime;

public record OrderView(
        Long id,
        String orderNo,
        Long userId,
        Long skuId,
        Integer quantity,
        Long amount,
        Long discountAmount,
        Long payAmount,
        String status,
        String idempotencyKey,
        Boolean marketingDegraded,
        LocalDateTime createTime
) {

    public static OrderView queuing(String idempotencyKey) {
        return new OrderView(null, null, null, null, null, null, null, null,
                "QUEUING", idempotencyKey, null, null);
    }

    public static OrderView from(OrderEntity entity) {
        return new OrderView(
                entity.getId(),
                entity.getOrderNo(),
                entity.getUserId(),
                entity.getSkuId(),
                entity.getQuantity(),
                entity.getAmount(),
                entity.getDiscountAmount(),
                entity.getPayAmount(),
                entity.getStatus(),
                entity.getIdempotencyKey(),
                entity.getMarketingDegraded(),
                entity.getCreateTime()
        );
    }
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/entity/OrderEntity.java
```java
package com.huahua.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_order")
public class OrderEntity {

    @TableId(type = IdType.INPUT)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long skuId;
    private Integer quantity;
    private Long amount;
    private Long discountAmount;
    private Long payAmount;
    private String status;
    private String idempotencyKey;
    private Boolean marketingDegraded;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/mapper/OrderMapper.java
```java
package com.huahua.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huahua.order.entity.OrderEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface OrderMapper extends BaseMapper<OrderEntity> {

    @Update("UPDATE t_order SET status = 'CLOSED', update_time = NOW() WHERE order_no = #{orderNo} AND status = 'UNPAID'")
    int closeIfUnpaid(@Param("orderNo") String orderNo);

    @Update("UPDATE t_order SET status = 'PAID', update_time = NOW() WHERE order_no = #{orderNo} AND user_id = #{userId} AND status = 'UNPAID'")
    int payIfUnpaid(@Param("orderNo") String orderNo, @Param("userId") Long userId);
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/mq/OrderCloseListener.java
```java
package com.huahua.order.mq;

import com.huahua.common.mq.codec.MqMessageCodec;
import com.huahua.common.mq.idempotent.MqIdempotentExecutor;
import com.huahua.common.mq.model.MqMessage;
import com.huahua.order.service.OrderAppService;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Component
@RocketMQMessageListener(
        topic = OrderTopics.CLOSE,
        consumerGroup = "huahua-order-close-consumer",
        selectorExpression = "*",
        maxReconsumeTimes = 3
)
public class OrderCloseListener implements RocketMQListener<String> {

    private final MqMessageCodec codec;
    private final MqIdempotentExecutor idempotentExecutor;
    private final OrderAppService orderAppService;

    public OrderCloseListener(MqMessageCodec codec,
                              MqIdempotentExecutor idempotentExecutor,
                              OrderAppService orderAppService) {
        this.codec = codec;
        this.idempotentExecutor = idempotentExecutor;
        this.orderAppService = orderAppService;
    }

    @Override
    public void onMessage(String json) {
        MqMessage<OrderClosePayload> message = codec.parse(json, OrderClosePayload.class);
        idempotentExecutor.execute(message.getMessageId(), () -> orderAppService.close(message.getPayload().orderNo()));
    }
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/mq/OrderClosePayload.java
```java
package com.huahua.order.mq;

public record OrderClosePayload(String orderNo) {
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/mq/OrderCreateListener.java
```java
package com.huahua.order.mq;

import com.huahua.common.mq.codec.MqMessageCodec;
import com.huahua.common.mq.idempotent.MqIdempotentExecutor;
import com.huahua.common.mq.model.MqMessage;
import com.huahua.order.service.OrderAppService;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Component
@RocketMQMessageListener(
        topic = OrderTopics.CREATE,
        consumerGroup = "huahua-order-create-consumer",
        selectorExpression = "*",
        maxReconsumeTimes = 3
)
public class OrderCreateListener implements RocketMQListener<String> {

    private final MqMessageCodec codec;
    private final MqIdempotentExecutor idempotentExecutor;
    private final OrderAppService orderAppService;

    public OrderCreateListener(MqMessageCodec codec,
                               MqIdempotentExecutor idempotentExecutor,
                               OrderAppService orderAppService) {
        this.codec = codec;
        this.idempotentExecutor = idempotentExecutor;
        this.orderAppService = orderAppService;
    }

    @Override
    public void onMessage(String json) {
        MqMessage<OrderCreatePayload> message = codec.parse(json, OrderCreatePayload.class);
        idempotentExecutor.execute(message.getMessageId(), () -> orderAppService.createFromMq(message.getPayload()));
    }
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/mq/OrderCreatePayload.java
```java
package com.huahua.order.mq;

public record OrderCreatePayload(
        Long userId,
        String username,
        Long skuId,
        Integer quantity,
        String idempotencyKey
) {
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/mq/OrderTopics.java
```java
package com.huahua.order.mq;

public final class OrderTopics {

    public static final String CREATE = "huahua-order-create";
    public static final String CLOSE = "huahua-order-close";

    private OrderTopics() {
    }
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/service/MarketingFacade.java
```java
package com.huahua.order.service;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.huahua.api.dto.CouponPreviewRequest;
import com.huahua.api.dto.CouponPreviewResponse;
import com.huahua.api.feign.MarketingCouponClient;
import com.huahua.common.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MarketingFacade {

    private final MarketingCouponClient marketingCouponClient;

    public MarketingFacade(MarketingCouponClient marketingCouponClient) {
        this.marketingCouponClient = marketingCouponClient;
    }

    @SentinelResource(value = "marketingCouponPreview", fallback = "fallback", blockHandler = "block")
    public CouponPreviewResponse preview(CouponPreviewRequest request) {
        Result<CouponPreviewResponse> result = marketingCouponClient.preview(request);
        if (result == null || result.getCode() != 200 || result.getData() == null) {
            throw new IllegalStateException(result == null ? "营销服务无响应" : result.getMessage());
        }
        return result.getData();
    }

    public CouponPreviewResponse fallback(CouponPreviewRequest request, Throwable throwable) {
        log.warn("营销服务调用失败，订单继续且不使用优惠 userId={} skuId={} reason={}",
                request.userId(), request.skuId(), throwable.toString());
        return CouponPreviewResponse.whenDegraded();
    }

    public CouponPreviewResponse block(CouponPreviewRequest request, BlockException exception) {
        log.warn("营销服务熔断，订单继续且不使用优惠 userId={} skuId={} reason={}",
                request.userId(), request.skuId(), exception.getClass().getSimpleName());
        return CouponPreviewResponse.whenDegraded();
    }
}

```

### File: ./huahua-order/src/main/java/com/huahua/order/service/OrderAppService.java
```java
package com.huahua.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huahua.api.dto.CouponPreviewRequest;
import com.huahua.api.dto.CouponPreviewResponse;
import com.huahua.api.dto.ProductResponse;
import com.huahua.api.dto.StockDeductRequest;
import com.huahua.api.dto.StockDeductResponse;
import com.huahua.api.feign.ProductQueryClient;
import com.huahua.api.feign.ProductStockClient;
import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.core.id.SnowflakeIdGenerator;
import com.huahua.common.core.result.Result;
import com.huahua.common.core.web.LoginUser;
import com.huahua.common.mq.producer.MqProducer;
import com.huahua.common.redis.lock.DistributedLock;
import com.huahua.order.config.OrderProperties;
import com.huahua.order.dto.OrderCreateRequest;
import com.huahua.order.dto.OrderCreateResponse;
import com.huahua.order.dto.OrderView;
import com.huahua.order.entity.OrderEntity;
import com.huahua.order.mapper.OrderMapper;
import com.huahua.order.mq.OrderClosePayload;
import com.huahua.order.mq.OrderCreatePayload;
import com.huahua.order.mq.OrderTopics;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class OrderAppService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final MqProducer mqProducer;
    private final OrderMapper orderMapper;
    private final ProductQueryClient productQueryClient;
    private final ProductStockClient productStockClient;
    private final MarketingFacade marketingFacade;
    private final SnowflakeIdGenerator idGenerator;
    private final OrderProperties orderProperties;

    public OrderAppService(StringRedisTemplate stringRedisTemplate,
                           ObjectMapper objectMapper,
                           MqProducer mqProducer,
                           OrderMapper orderMapper,
                           ProductQueryClient productQueryClient,
                           ProductStockClient productStockClient,
                           MarketingFacade marketingFacade,
                           SnowflakeIdGenerator idGenerator,
                           OrderProperties orderProperties) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
        this.mqProducer = mqProducer;
        this.orderMapper = orderMapper;
        this.productQueryClient = productQueryClient;
        this.productStockClient = productStockClient;
        this.marketingFacade = marketingFacade;
        this.idGenerator = idGenerator;
        this.orderProperties = orderProperties;
    }

    @DistributedLock(key = "'order:api:' + #user.userId() + ':' + #request.idempotencyKey()",
            waitSeconds = 8, leaseSeconds = 15)
    public OrderCreateResponse submit(LoginUser user, OrderCreateRequest request) {
        String cacheKey = cacheKey(user.userId(), request.idempotencyKey());
        OrderCreateResponse cached = readCache(cacheKey);
        if (cached != null) {
            return cached;
        }
        OrderCreatePayload payload = new OrderCreatePayload(
                user.userId(), user.username(), request.skuId(), request.quantity(), request.idempotencyKey());
        String messageId = mqProducer.send(OrderTopics.CREATE, "create", payload);
        OrderCreateResponse response = new OrderCreateResponse(messageId, request.idempotencyKey(), "QUEUING");
        writeCache(cacheKey, response);
        return response;
    }

    @DistributedLock(key = "'order:consume:' + #payload.idempotencyKey()", waitSeconds = 8, leaseSeconds = 30)
    public void createFromMq(OrderCreatePayload payload) {
        if (payload.quantity() == null || payload.quantity() < 1 || payload.idempotencyKey() == null) {
            log.warn("丢弃非法下单消息 payload={}", payload);
            return;
        }
        if (findByKey(payload.idempotencyKey()) != null) {
            return;
        }
        ProductResponse product = loadProduct(payload.skuId());
        if (product == null) {
            return;
        }
        long amount = product.price() * payload.quantity();
        CouponPreviewResponse coupon = marketingFacade.preview(
                new CouponPreviewRequest(payload.userId(), payload.skuId(), amount));
        if (product.status() == null || product.status() != 1) {
            save(payload, product, coupon, amount, "REJECTED");
            return;
        }
        Result<StockDeductResponse> stock = productStockClient.deduct(
                new StockDeductRequest(payload.skuId(), payload.quantity(), null));
        if (stock == null) {
            throw new IllegalStateException("扣减库存无响应");
        }
        if (stock.getCode() == 400) {
            throw new IllegalStateException(stock.getMessage());
        }
        if (stock.getCode() == 409 || stock.getCode() == 404) {
            save(payload, product, coupon, amount, "SOLD_OUT");
            return;
        }
        if (stock.getCode() != 200) {
            throw new IllegalStateException(stock.getMessage());
        }
        OrderEntity order = save(payload, product, coupon, amount, "UNPAID");
        if (order == null) {
            return;
        }
        try {
            mqProducer.sendDelay(OrderTopics.CLOSE, "close", new OrderClosePayload(order.getOrderNo()),
                    orderProperties.getCloseDelayLevel());
        } catch (RuntimeException exception) {
            log.error("发送关单消息失败 orderNo={}", order.getOrderNo(), exception);
        }
    }

    public void close(String orderNo) {
        OrderEntity order = orderMapper.selectOne(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getOrderNo, orderNo));
        if (order == null || !"UNPAID".equals(order.getStatus())) {
            return;
        }
        String restoredKey = "order:stock-restored:" + orderNo;
        Boolean first = stringRedisTemplate.opsForValue().setIfAbsent(restoredKey, "1", Duration.ofDays(1));
        if (Boolean.TRUE.equals(first)) {
            Result<StockDeductResponse> result = productStockClient.restore(
                    new StockDeductRequest(order.getSkuId(), order.getQuantity(), orderNo));
            if (result == null || result.getCode() != 200) {
                stringRedisTemplate.delete(restoredKey);
                throw new IllegalStateException("归还库存失败");
            }
        }
        orderMapper.closeIfUnpaid(orderNo);
    }

    public OrderView pay(LoginUser user, String orderNo) {
        int rows = orderMapper.payIfUnpaid(orderNo, user.userId());
        if (rows == 0) {
            throw new BusinessException(409, "订单不可支付");
        }
        return OrderView.from(requireOwned(user, orderNo));
    }

    public OrderView detail(LoginUser user, String orderNo) {
        return OrderView.from(requireOwned(user, orderNo));
    }

    public OrderView findResult(LoginUser user, String idempotencyKey) {
        OrderEntity order = orderMapper.selectOne(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getUserId, user.userId())
                .eq(OrderEntity::getIdempotencyKey, idempotencyKey));
        if (order == null) {
            return OrderView.queuing(idempotencyKey);
        }
        return OrderView.from(order);
    }

    public List<OrderView> myOrders(LoginUser user) {
        return orderMapper.selectList(new LambdaQueryWrapper<OrderEntity>()
                        .eq(OrderEntity::getUserId, user.userId())
                        .orderByDesc(OrderEntity::getId))
                .stream()
                .map(OrderView::from)
                .toList();
    }

    private OrderEntity save(OrderCreatePayload payload, ProductResponse product,
                             CouponPreviewResponse coupon, long amount, String status) {
        long discount = "UNPAID".equals(status)
                ? Math.min(Math.max(coupon.discountAmount(), 0L), amount)
                : 0L;
        LocalDateTime now = LocalDateTime.now();
        long id = idGenerator.nextId();
        OrderEntity order = new OrderEntity();
        order.setId(id);
        order.setOrderNo("H" + id);
        order.setUserId(payload.userId());
        order.setSkuId(payload.skuId());
        order.setQuantity(payload.quantity());
        order.setAmount(amount);
        order.setDiscountAmount(discount);
        order.setPayAmount(amount - discount);
        order.setStatus(status);
        order.setIdempotencyKey(payload.idempotencyKey());
        order.setMarketingDegraded(coupon.degraded());
        order.setCreateTime(now);
        order.setUpdateTime(now);
        try {
            orderMapper.insert(order);
            return order;
        } catch (DuplicateKeyException exception) {
            if ("UNPAID".equals(status)) {
                restoreQuietly(payload);
            }
            log.info("订单已存在 idempotencyKey={}", payload.idempotencyKey());
            return null;
        } catch (RuntimeException exception) {
            if ("UNPAID".equals(status)) {
                restoreQuietly(payload);
            }
            throw exception;
        }
    }

    private void restoreQuietly(OrderCreatePayload payload) {
        try {
            productStockClient.restore(new StockDeductRequest(payload.skuId(), payload.quantity(), null));
        } catch (RuntimeException exception) {
            log.error("回滚库存失败 skuId={}", payload.skuId(), exception);
        }
    }

    private ProductResponse loadProduct(Long skuId) {
        try {
            Result<ProductResponse> result = productQueryClient.detail(skuId);
            if (result == null || result.getCode() != 200 || result.getData() == null) {
                throw new IllegalStateException(result == null ? "查询商品失败" : result.getMessage());
            }
            return result.getData();
        } catch (FeignException.NotFound exception) {
            log.warn("商品不存在，结束消费 skuId={}", skuId);
            return null;
        }
    }

    private OrderEntity findByKey(String idempotencyKey) {
        return orderMapper.selectOne(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getIdempotencyKey, idempotencyKey));
    }

    private OrderEntity requireOwned(LoginUser user, String orderNo) {
        OrderEntity order = orderMapper.selectOne(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getOrderNo, orderNo)
                .eq(OrderEntity::getUserId, user.userId()));
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return order;
    }

    private String cacheKey(Long userId, String idempotencyKey) {
        return "order:api:" + userId + ":" + idempotencyKey;
    }

    private OrderCreateResponse readCache(String cacheKey) {
        String json = stringRedisTemplate.opsForValue().get(cacheKey);
        if (json == null) {
            return null;
        }
        try {
            return objectMapper.readValue(json, OrderCreateResponse.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("读取下单幂等结果失败", exception);
        }
    }

    private void writeCache(String cacheKey, OrderCreateResponse response) {
        try {
            stringRedisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(response), Duration.ofHours(24));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("写入下单幂等结果失败", exception);
        }
    }
}

```

### File: ./huahua-order/src/main/resources/application.yml
```yml
server:
  # 第二实例：--server.port=8183 --huahua.snowflake.worker-id=2 --spring.cloud.sentinel.transport.port=8724
  port: ${SERVER_PORT:8083}
  shutdown: graceful

spring:
  application:
    name: huahua-order
  lifecycle:
    timeout-per-shutdown-phase: 20s
  config:
    import: optional:nacos:huahua-order.yaml
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: "jdbc:mysql://${MYSQL_HOST:127.0.0.1}:${MYSQL_PORT:3306}/huahua?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
    username: ${MYSQL_USER:root}
    password: ${MYSQL_PASSWORD:root}
  data:
    redis:
      host: ${REDIS_HOST:127.0.0.1}
      port: ${REDIS_PORT:6379}
      database: 0
  cloud:
    nacos:
      username: ${NACOS_USERNAME:nacos}
      password: ${NACOS_PASSWORD:nacos}
      discovery:
        server-addr: ${NACOS_ADDR:127.0.0.1:8848}
        fail-fast: false
      config:
        server-addr: ${NACOS_ADDR:127.0.0.1:8848}
        file-extension: yaml
        timeout: 3000
        import-check:
          enabled: false
    sentinel:
      eager: true
      transport:
        dashboard: ${SENTINEL_DASHBOARD:127.0.0.1:8858}
        port: ${SENTINEL_PORT:8723}
    openfeign:
      client:
        config:
          default:
            connectTimeout: 1000
            readTimeout: 2000
          huahua-marketing:
            connectTimeout: 500
            readTimeout: 1500

rocketmq:
  name-server: ${ROCKETMQ_NAMESRV:127.0.0.1:9876}
  producer:
    group: huahua-order-producer
    send-message-timeout: 3000

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    banner: false
    db-config:
      id-type: input

huahua:
  snowflake:
    worker-id: ${WORKER_ID:1}
    datacenter-id: 2
  order:
    # RocketMQ 延迟级别：4 约 30 秒，16 约 30 分钟
    close-delay-level: 4
  jwt:
    secret: ${JWT_SECRET:huahuadxcxcccxdwdwqdwqdwqdqwdsadsadsafscscvdsvcdscdscs}

management:
  endpoints:
    web:
      exposure:
        include: health,info

```

### File: ./huahua-product/pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.huahua</groupId>
        <artifactId>huahua</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>huahua-product</artifactId>
    <name>huahua-product</name>
    <description>商品与库存服务，默认端口 8082，第二实例 8182</description>

    <dependencies>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-core</artifactId>
        </dependency>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-common-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.huahua</groupId>
            <artifactId>huahua-api</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-sentinel</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>

```

### File: ./huahua-product/src/main/java/com/huahua/product/ProductApplication.java
```java
package com.huahua.product;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.huahua.product.mapper")
public class ProductApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductApplication.class, args);
    }
}

```

### File: ./huahua-product/src/main/java/com/huahua/product/cache/ProductCacheValue.java
```java
package com.huahua.product.cache;

import com.huahua.api.dto.ProductResponse;
import com.huahua.product.entity.ProductEntity;
import lombok.Data;

@Data
public class ProductCacheValue {

    private Long id;
    private String name;
    private Long price;
    private Integer stock;
    private Integer status;

    public static ProductCacheValue from(ProductEntity entity) {
        ProductCacheValue value = new ProductCacheValue();
        value.setId(entity.getId());
        value.setName(entity.getName());
        value.setPrice(entity.getPrice());
        value.setStock(entity.getStock());
        value.setStatus(entity.getStatus());
        return value;
    }

    public ProductResponse toResponse() {
        return new ProductResponse(id, name, price, stock, status);
    }

    public boolean empty() {
        return id == null;
    }
}

```

### File: ./huahua-product/src/main/java/com/huahua/product/controller/ProductController.java
```java
package com.huahua.product.controller;

import com.huahua.api.dto.ProductResponse;
import com.huahua.api.dto.StockDeductRequest;
import com.huahua.api.dto.StockDeductResponse;
import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.core.result.Result;
import com.huahua.product.dto.ProductSaveRequest;
import com.huahua.product.dto.StockView;
import com.huahua.product.service.ProductQueryService;
import com.huahua.product.service.ProductStockService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {

    private final ProductQueryService productQueryService;
    private final ProductStockService productStockService;

    public ProductController(ProductQueryService productQueryService, ProductStockService productStockService) {
        this.productQueryService = productQueryService;
        this.productStockService = productStockService;
    }

    @GetMapping("/list")
    public Result<List<ProductResponse>> list() {
        return Result.ok(productQueryService.list());
    }

    @GetMapping("/{id}")
    public Result<ProductResponse> detail(@PathVariable Long id) {
        return Result.ok(productQueryService.detail(id));
    }

    @PostMapping
    public Result<ProductResponse> create(@Valid @RequestBody ProductSaveRequest request) {
        return Result.ok(productQueryService.create(request));
    }

    @PostMapping("/stock/preload/{skuId}")
    public Result<StockView> preload(@PathVariable Long skuId) {
        return Result.ok(productStockService.preload(skuId));
    }

    @GetMapping("/stock/{skuId}")
    public Result<StockView> stock(@PathVariable Long skuId) {
        return Result.ok(productStockService.view(skuId));
    }

    @PostMapping("/stock/deduct")
    public Result<StockDeductResponse> deduct(@Valid @RequestBody StockDeductRequest request) {
        return stockResult(() -> productStockService.deduct(request));
    }

    @PostMapping("/stock/restore")
    public Result<StockDeductResponse> restore(@Valid @RequestBody StockDeductRequest request) {
        return stockResult(() -> productStockService.restore(request));
    }

    private Result<StockDeductResponse> stockResult(java.util.function.Supplier<StockDeductResponse> action) {
        try {
            return Result.ok(action.get());
        } catch (BusinessException exception) {
            return Result.fail(exception.getCode(), exception.getMessage());
        }
    }
}

```

### File: ./huahua-product/src/main/java/com/huahua/product/dto/ProductSaveRequest.java
```java
package com.huahua.product.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductSaveRequest(
        @NotBlank(message = "商品名称不能为空") @Size(max = 128, message = "商品名称过长") String name,
        @NotNull(message = "价格不能为空") @Min(value = 0, message = "价格不能为负") Long price,
        @NotNull(message = "库存不能为空") @Min(value = 0, message = "库存不能为负") Integer stock
) {
}

```

### File: ./huahua-product/src/main/java/com/huahua/product/dto/StockView.java
```java
package com.huahua.product.dto;

public record StockView(Long skuId, Integer dbStock, Integer redisStock) {
}

```

### File: ./huahua-product/src/main/java/com/huahua/product/entity/ProductEntity.java
```java
package com.huahua.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_product")
public class ProductEntity {

    @TableId(type = IdType.INPUT)
    private Long id;
    private String name;
    private Long price;
    private Integer stock;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

```

### File: ./huahua-product/src/main/java/com/huahua/product/mapper/ProductMapper.java
```java
package com.huahua.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huahua.product.entity.ProductEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface ProductMapper extends BaseMapper<ProductEntity> {

    @Update("UPDATE t_product SET stock = stock - #{quantity}, update_time = NOW() WHERE id = #{id} AND stock >= #{quantity}")
    int deductStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Update("UPDATE t_product SET stock = stock + #{quantity}, update_time = NOW() WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}

```

### File: ./huahua-product/src/main/java/com/huahua/product/service/ProductQueryService.java
```java
package com.huahua.product.service;

import com.huahua.api.dto.ProductResponse;
import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.core.id.SnowflakeIdGenerator;
import com.huahua.product.cache.ProductCacheValue;
import com.huahua.product.dto.ProductSaveRequest;
import com.huahua.product.entity.ProductEntity;
import com.huahua.product.mapper.ProductMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductQueryService {

    private static final String INFO_KEY = "product:info:";

    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SnowflakeIdGenerator idGenerator;

    public ProductQueryService(ProductMapper productMapper,
                               RedisTemplate<String, Object> redisTemplate,
                               SnowflakeIdGenerator idGenerator) {
        this.productMapper = productMapper;
        this.redisTemplate = redisTemplate;
        this.idGenerator = idGenerator;
    }

    public ProductResponse detail(Long id) {
        Object cached = redisTemplate.opsForValue().get(INFO_KEY + id);
        if (cached instanceof ProductCacheValue value) {
            if (value.empty()) {
                throw new BusinessException(404, "商品不存在");
            }
            return value.toResponse();
        }
        ProductEntity entity = productMapper.selectById(id);
        if (entity == null) {
            redisTemplate.opsForValue().set(INFO_KEY + id, new ProductCacheValue(), Duration.ofSeconds(30));
            throw new BusinessException(404, "商品不存在");
        }
        ProductCacheValue value = ProductCacheValue.from(entity);
        redisTemplate.opsForValue().set(INFO_KEY + id, value, Duration.ofMinutes(10));
        return value.toResponse();
    }

    public List<ProductResponse> list() {
        return productMapper.selectList(null).stream()
                .map(entity -> ProductCacheValue.from(entity).toResponse())
                .toList();
    }

    public ProductResponse create(ProductSaveRequest request) {
        LocalDateTime now = LocalDateTime.now();
        ProductEntity entity = new ProductEntity();
        entity.setId(idGenerator.nextId());
        entity.setName(request.name());
        entity.setPrice(request.price());
        entity.setStock(request.stock());
        entity.setStatus(1);
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        productMapper.insert(entity);
        return ProductCacheValue.from(entity).toResponse();
    }

    public void evict(Long id) {
        redisTemplate.delete(INFO_KEY + id);
    }
}

```

### File: ./huahua-product/src/main/java/com/huahua/product/service/ProductStockService.java
```java
package com.huahua.product.service;

import com.huahua.api.dto.StockDeductRequest;
import com.huahua.api.dto.StockDeductResponse;
import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.redis.lock.DistributedLock;
import com.huahua.common.redis.script.LuaScriptLoader;
import com.huahua.product.dto.StockView;
import com.huahua.product.entity.ProductEntity;
import com.huahua.product.mapper.ProductMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductStockService {

    private final ProductMapper productMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final LuaScriptLoader luaScriptLoader;
    private final ProductQueryService productQueryService;

    public ProductStockService(ProductMapper productMapper,
                               StringRedisTemplate stringRedisTemplate,
                               LuaScriptLoader luaScriptLoader,
                               ProductQueryService productQueryService) {
        this.productMapper = productMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.luaScriptLoader = luaScriptLoader;
        this.productQueryService = productQueryService;
    }

    public StockView preload(Long skuId) {
        ProductEntity product = requireProduct(skuId);
        stringRedisTemplate.opsForValue().set(stockKey(skuId), String.valueOf(product.getStock()));
        return view(product);
    }

    public StockView view(Long skuId) {
        return view(requireProduct(skuId));
    }

    @DistributedLock(key = "'product:stock:' + #request.skuId()", leaseSeconds = 15)
    public StockDeductResponse deduct(StockDeductRequest request) {
        ProductEntity product = requireProduct(request.skuId());
        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException(409, "商品已下架");
        }
        Long remain = luaScriptLoader.executeLong("stock_deduct", List.of(stockKey(request.skuId())),
                String.valueOf(request.quantity()));
        assertStockResult(remain, false);
        int rows = productMapper.deductStock(request.skuId(), request.quantity());
        if (rows == 0) {
            luaScriptLoader.executeLong("stock_restore", List.of(stockKey(request.skuId())),
                    String.valueOf(request.quantity()));
            throw new BusinessException(409, "库存不足");
        }
        productQueryService.evict(request.skuId());
        return new StockDeductResponse(request.skuId(), remain.intValue());
    }

    @DistributedLock(key = "'product:stock:' + #request.skuId()", leaseSeconds = 15)
    public StockDeductResponse restore(StockDeductRequest request) {
        requireProduct(request.skuId());
        Long remain = luaScriptLoader.executeLong("stock_restore", List.of(stockKey(request.skuId())),
                String.valueOf(request.quantity()));
        assertStockResult(remain, true);
        int rows = productMapper.restoreStock(request.skuId(), request.quantity());
        if (rows == 0) {
            throw new BusinessException(404, "商品不存在");
        }
        productQueryService.evict(request.skuId());
        return new StockDeductResponse(request.skuId(), remain.intValue());
    }

    private void assertStockResult(Long remain, boolean restore) {
        if (remain == null || remain == -2) {
            throw new BusinessException(400, "库存未预热");
        }
        if (!restore && remain == -1) {
            throw new BusinessException(409, "库存不足");
        }
    }

    private ProductEntity requireProduct(Long skuId) {
        ProductEntity product = productMapper.selectById(skuId);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        return product;
    }

    private StockView view(ProductEntity product) {
        String redisStock = stringRedisTemplate.opsForValue().get(stockKey(product.getId()));
        Integer cached = redisStock == null ? null : Integer.valueOf(redisStock);
        return new StockView(product.getId(), product.getStock(), cached);
    }

    private String stockKey(Long skuId) {
        return "product:stock:" + skuId;
    }
}

```

### File: ./huahua-product/src/main/resources/application.yml
```yml
server:
  # 第二实例：--server.port=8182 --huahua.snowflake.worker-id=2 --spring.cloud.sentinel.transport.port=8722
  port: ${SERVER_PORT:8082}
  shutdown: graceful

spring:
  application:
    name: huahua-product
  lifecycle:
    timeout-per-shutdown-phase: 20s
  config:
    import: optional:nacos:huahua-product.yaml
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: "jdbc:mysql://${MYSQL_HOST:127.0.0.1}:${MYSQL_PORT:3306}/huahua?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
    username: ${MYSQL_USER:root}
    password: ${MYSQL_PASSWORD:root}
  data:
    redis:
      host: ${REDIS_HOST:127.0.0.1}
      port: ${REDIS_PORT:6379}
      database: 0
  cloud:
    nacos:
      username: ${NACOS_USERNAME:nacos}
      password: ${NACOS_PASSWORD:nacos}
      discovery:
        server-addr: ${NACOS_ADDR:127.0.0.1:8848}
        fail-fast: false
      config:
        server-addr: ${NACOS_ADDR:127.0.0.1:8848}
        file-extension: yaml
        timeout: 3000
        import-check:
          enabled: false
    sentinel:
      eager: true
      transport:
        dashboard: ${SENTINEL_DASHBOARD:127.0.0.1:8858}
        port: ${SENTINEL_PORT:8721}

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    banner: false
    db-config:
      id-type: input

huahua:
  snowflake:
    worker-id: ${WORKER_ID:1}
    datacenter-id: 1
  jwt:
    secret: ${JWT_SECRET:huahuadxcxcccxdwdwqdwqdwqdqwdsadsadsafscscvdsvcdscdscs}

management:
  endpoints:
    web:
      exposure:
        include: health,info

```

### File: ./pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.huahua</groupId>
    <artifactId>huahua</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>

    <name>huahua</name>
    <description>父工程，统一管理 Spring Boot 3.2、Spring Cloud 2023.0 与 Spring Cloud Alibaba 2023.0.1 依赖版本</description>

    <modules>
        <module>huahua-common</module>
        <module>huahua-api</module>
        <module>huahua-gateway</module>
        <module>huahua-auth</module>
        <module>huahua-product</module>
        <module>huahua-order</module>
        <module>huahua-marketing</module>
    </modules>

    <properties>
        <java.version>17</java.version>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
        <maven.compiler.release>${java.version}</maven.compiler.release>

        <!-- 与 Spring Cloud Alibaba 2023.0.1.3 官方适配矩阵一致 -->
        <spring-boot.version>3.2.9</spring-boot.version>
        <spring-cloud.version>2023.0.3</spring-cloud.version>
        <spring-cloud-alibaba.version>2023.0.1.3</spring-cloud-alibaba.version>

        <mybatis-plus.version>3.5.7</mybatis-plus.version>
        <rocketmq-spring.version>2.3.1</rocketmq-spring.version>
        <!-- 2.3.1 调用了 setNamespaceV2，必须配 5.3.0。SCA BOM 默认锁在 5.1.4，这里显式覆盖。 -->
        <rocketmq.version>5.3.0</rocketmq.version>
        <jjwt.version>0.12.6</jjwt.version>
        <lombok.version>1.18.34</lombok.version>
        <maven-compiler-plugin.version>3.13.0</maven-compiler-plugin.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>com.alibaba.cloud</groupId>
                <artifactId>spring-cloud-alibaba-dependencies</artifactId>
                <version>${spring-cloud-alibaba.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>

            <dependency>
                <groupId>com.huahua</groupId>
                <artifactId>huahua-common-core</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.huahua</groupId>
                <artifactId>huahua-common-redis</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.huahua</groupId>
                <artifactId>huahua-common-mq</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.huahua</groupId>
                <artifactId>huahua-api</artifactId>
                <version>${project.version}</version>
            </dependency>

            <dependency>
                <groupId>com.baomidou</groupId>
                <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
                <version>${mybatis-plus.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.rocketmq</groupId>
                <artifactId>rocketmq-spring-boot-starter</artifactId>
                <version>${rocketmq-spring.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.rocketmq</groupId>
                <artifactId>rocketmq-client</artifactId>
                <version>${rocketmq.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.rocketmq</groupId>
                <artifactId>rocketmq-acl</artifactId>
                <version>${rocketmq.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.rocketmq</groupId>
                <artifactId>rocketmq-remoting</artifactId>
                <version>${rocketmq.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.rocketmq</groupId>
                <artifactId>rocketmq-common</artifactId>
                <version>${rocketmq.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.rocketmq</groupId>
                <artifactId>rocketmq-srvutil</artifactId>
                <version>${rocketmq.version}</version>
            </dependency>
            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-api</artifactId>
                <version>${jjwt.version}</version>
            </dependency>
            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-impl</artifactId>
                <version>${jjwt.version}</version>
            </dependency>
            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-jackson</artifactId>
                <version>${jjwt.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <build>
        <pluginManagement>
            <plugins>
                <plugin>
                    <groupId>org.springframework.boot</groupId>
                    <artifactId>spring-boot-maven-plugin</artifactId>
                    <version>${spring-boot.version}</version>
                    <executions>
                        <execution>
                            <goals>
                                <goal>repackage</goal>
                            </goals>
                        </execution>
                    </executions>
                </plugin>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <version>${maven-compiler-plugin.version}</version>
                    <configuration>
                        <release>${java.version}</release>
                        <encoding>UTF-8</encoding>
                        <parameters>true</parameters>
                        <annotationProcessorPaths>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok</artifactId>
                                <version>${lombok.version}</version>
                            </path>
                        </annotationProcessorPaths>
                    </configuration>
                </plugin>
            </plugins>
        </pluginManagement>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>

```

### File: ./sql/init.sql
```sql
-- 商品、订单、优惠券共用库。认证中心不落库，压测用户由令牌接口直接签发。
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS huahua DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE huahua;

CREATE TABLE IF NOT EXISTS t_product (
    id          BIGINT       NOT NULL COMMENT '商品 ID',
    name        VARCHAR(128) NOT NULL COMMENT '商品名称',
    price       BIGINT       NOT NULL COMMENT '价格，单位分',
    stock       INT          NOT NULL COMMENT '数据库库存',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 上架 0 下架',
    create_time DATETIME     NOT NULL,
    update_time DATETIME     NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='商品';

CREATE TABLE IF NOT EXISTS t_order (
    id                 BIGINT      NOT NULL COMMENT '订单 ID',
    order_no           VARCHAR(64) NOT NULL COMMENT '订单号',
    user_id            BIGINT      NOT NULL COMMENT '用户 ID',
    sku_id             BIGINT      NOT NULL COMMENT '商品 ID',
    quantity           INT         NOT NULL COMMENT '数量',
    amount             BIGINT      NOT NULL COMMENT '原价，单位分',
    discount_amount    BIGINT      NOT NULL DEFAULT 0 COMMENT '优惠金额，单位分',
    pay_amount         BIGINT      NOT NULL COMMENT '应付金额，单位分',
    status             VARCHAR(32) NOT NULL COMMENT 'UNPAID/PAID/CLOSED/SOLD_OUT/REJECTED',
    idempotency_key    VARCHAR(64) NOT NULL COMMENT '下单幂等键',
    marketing_degraded TINYINT     NOT NULL DEFAULT 0 COMMENT '1 表示营销降级，未使用优惠',
    create_time        DATETIME    NOT NULL,
    update_time        DATETIME    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    UNIQUE KEY uk_idempotency (idempotency_key),
    KEY idx_user_id (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='订单';

CREATE TABLE IF NOT EXISTS t_coupon (
    id               BIGINT       NOT NULL COMMENT '优惠券 ID',
    name             VARCHAR(128) NOT NULL COMMENT '券名称',
    user_id          BIGINT       NOT NULL COMMENT '0 表示平台券，所有用户可用',
    discount_amount  BIGINT       NOT NULL COMMENT '减免金额，单位分',
    threshold_amount BIGINT       NOT NULL DEFAULT 0 COMMENT '使用门槛，单位分',
    status           VARCHAR(32)  NOT NULL COMMENT 'AVAILABLE/USED',
    create_time      DATETIME     NOT NULL,
    update_time      DATETIME     NOT NULL,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='优惠券';

INSERT INTO t_product (id, name, price, stock, status, create_time, update_time)
SELECT 1001, '花花秒杀示例商品', 9900, 100, 1, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_product WHERE id = 1001);

INSERT INTO t_coupon (id, name, user_id, discount_amount, threshold_amount, status, create_time, update_time)
SELECT 2001, '满 10 减 5', 0, 500, 1000, 'AVAILABLE', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_coupon WHERE id = 2001);

```

