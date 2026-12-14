
Huahua Mall

A high-concurrency e-commerce microservices simulation platform built with Java 17, Spring Boot 3.2, Spring Cloud 2023.0, and Spring Cloud Alibaba 2023.0.1.
Designed specifically for stress testing, distributed architecture experimentation, and fault-injection drills (e.g., flash sales, overselling prevention, cache breakdown, asynchronous peak shaving, and circuit breaking).

🏗 Architecture & Modules

text
huahua-mall
├── huahua-common                  # Shared infrastructure libraries
│   ├── huahua-common-core         # Unified Result<T>, global exception handler, Snowflake ID, JWT
│   ├── huahua-common-redis        # Jackson RedisTemplate, SpEL @DistributedLock, Lua script loader
│   └── huahua-common-mq           # RocketMQ producer wrapper, message codec, idempotent consumer
├── huahua-api                     # OpenFeign clients and Java Record DTOs
├── huahua-gateway                 # [Port 8080] API Gateway, JWT authentication, Sentinel QPS rate limiting
├── huahua-auth                    # [Port 8081] Authentication & batch stress-test JWT token generator
├── huahua-product                 # [Port 8082/8182] Product catalog, multi-level cache, Lua atomic stock deduction
├── huahua-order                   # [Port 8083/8183] Async order creation, RocketMQ delayed auto-close, idempotency
└── huahua-marketing               # [Port 8084] Coupon preview & built-in runtime fault injector


🛠 Tech Stack

• Core Framework: Java 17, Spring Boot 3.2.9, Spring Cloud 2023.0.3, Spring Cloud Alibaba 2023.0.1.3
• Service Governance: Nacos 2.3.2 (Discovery & Config), Sentinel 1.8.6 (Rate Limiting & Circuit Breaking), OpenFeign
• Persistence & Cache: MySQL 8.0, MyBatis-Plus 3.5.7, Redis 7.2 (Lua Scripts + Distributed Locks)
• Message Queue: Apache RocketMQ 5.1.4 (Async Peak Shaving & Delayed Order Cancellation)

✨ Key High-Concurrency Features

1. Traffic Shaping & Gateway Rate Limiting:
	• Spring Cloud Gateway + Sentinel route-level QPS throttling (429 Too Many Requests fallback).
	• Stateless JWT verification at the gateway edge, forwarding X-User-Id and X-Username headers downstream.
2. Overselling Prevention & Inventory Warm-up:
	• Preloads SKU stock into Redis (/product/stock/preload/{skuId}).
	• Executes atomic stock check-and-deduct via Redis Lua scripts (stock_deduct.lua / stock_restore.lua) combined with database optimistic stock checks (stock >= quantity).
3. Asynchronous Order Processing & Delayed Close:
	• Decouples order submission from database writes using RocketMQ (huahua-order-create), returning an immediate QUEUING status.
	• Schedules a RocketMQ delayed message (huahua-order-close) upon order creation to automatically cancel unpaid orders and restore inventory.
4. End-to-End Idempotency:
	• Enforces request-level idempotency via client-supplied idempotencyKey (backed by Redis cache, distributed locks, and a MySQL UNIQUE KEY).
	• Consumer-level deduplication via MqIdempotentExecutor.
5. Chaos Engineering & Circuit Breaking:
	• huahua-marketing exposes a runtime fault injection endpoint (PUT /marketing/fault) supporting NONE, DELAY, and ERROR modes.
	• huahua-order wraps marketing calls with @SentinelResource to gracefully degrade (marketingDegraded = true) without blocking core checkout flows.

🚀 Quick Start (Local Docker Middleware)


1. Prerequisites

• JDK 17+
• Maven 3.8+
• Docker & Docker Compose

2. Start Infrastructure

Launch MySQL (auto-initialized with sql/init.sql), Redis, Nacos, and RocketMQ:
bash
docker compose -f docker-compose-local.yml up -d


3. Build & Run Microservices

Compile the project and start each Spring Boot application (GatewayApplication, AuthApplication, ProductApplication, OrderApplication, MarketingApplication):
bash
mvn clean package -DskipTests


🧪 Stress Testing & Fault Injection Guide

1. Generate Batch Stress-Test Tokens (up to 10,000 users):bash
curl -X POST "http://127.0.0"

2. Preload Product Stock to Redis (Default sample SKU 1001):bash
curl -X POST "http://127.0.0"

3. Submit Async Order:bash
curl -X POST "http://127.0.0" \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"skuId": 1001, "quantity": 1, "idempotencyKey": "req-001"}'

4. Inject Downstream Latency / Errors:bash
# Simulate 3000ms latency in huahua-marketing
curl -X PUT "http://127.0.0" \
  -H "Content-Type: application/json" \
  -d '{"mode": "DELAY", "delayMs": 3000}'
