# springboot-mysql-toggle-demo

Spring Boot 3 + Java 17 + Gradle demo
- **MySQL 开关**：默认关闭（内存DAO + 控制台打印“将要写入的SQL/数据”）；开启后使用 MySQL/JPA 持久化。
- **CRUD**：/api/customers 提供增删改查接口。
- **无 Kafka**。

## 一键开关
- **默认（关闭 MySQL）**：不需要任何依赖，直接运行
  ```bash
  ./gradlew bootRun
  ```
  行为：数据写入内存 Map；控制台打印将要执行的 SQL 语义：`DRY-RUN: INSERT/UPDATE/DELETE ...`

- **开启 MySQL**（需 Docker）：
  ```bash
  docker compose up -d    # 启 MySQL
  ./gradlew bootRun --args='--spring.profiles.active=mysql'
  ```

## API 示例
```bash
curl -X POST http://localhost:8080/api/customers       -H 'Content-Type: application/json'       -d '{"name":"Carol","email":"carol@example.com","status":"ACTIVE"}'

curl http://localhost:8080/api/customers

curl -X PUT http://localhost:8080/api/customers/1001       -H 'Content-Type: application/json'       -d '{"name":"Carol Zhang","email":"carol@example.com","status":"ACTIVE"}'

curl -X DELETE http://localhost:8080/api/customers/1001
```

## 配置说明
- `application.yml`：默认 **app.persistence.enabled=false**，并 `exclude` JDBC/JPA 自动配置（避免尝试连接数据库）。
- `application-mysql.yml`（profile: mysql）：配置数据源与 JPA，且 **app.persistence.enabled=true**。

## 代码组织
- `customer/Customer`：JPA 实体（即使在 console 模式也可复用）
- `customer/CustomerDao`：DAO 接口
- `customer/JpaCustomerDao`：`@Profile("mysql")` → 真正写 MySQL
- `customer/ConsoleCustomerDao`：`@Profile("!mysql")` → 内存 Map + 控制台打印“拟执行 SQL”
- `customer/CustomerService`：业务逻辑（无 @Transactional，避免在 console 模式缺事务管理器时报错）
- `customer/CustomerController`：REST CRUD

## MySQL 表
- `schema.sql`：创建 `customers` 表
- `data.sql`：初始化演示数据（在 mysql profile 下生效）
