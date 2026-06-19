# ai-shop-platform

商品中台 SaaS 系统

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | LTS 版本 |
| Spring Boot | 3.5.9 | 基础框架 |
| MyBatis Plus | 3.5.10 | ORM 框架 |
| MySQL | 8.0+ | 主数据库 |
| Redis | 7.0+ | 缓存 |
| Lombok | - | 简化代码 |
| Hutool | 5.8.35 | 工具集 |

## 项目结构

```
ai-shop-platform
├── pom.xml                    # 父 POM
├── aishop-common              # 公共模块（工具、异常、配置）
├── aishop-system              # 系统模块（租户、用户、角色）
├── aishop-product             # 商品模块（SPU、SKU、类目）
├── aishop-inventory           # 库存模块（库存、预占、流水）
├── aishop-order               # 订单模块（订单、售后）
└── aishop-server              # 启动模块（入口、配置）
```

## 快速启动

```bash
# 1. 创建数据库
mysql -u root -p < sql/init.sql

# 2. 修改配置
vim aishop-server/src/main/resources/application-dev.yml

# 3. 编译打包
mvn clean package -DskipTests

# 4. 启动服务
java -jar aishop-server/target/aishop-server-1.0.0-SNAPSHOT.jar
```

## API 接口

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 租户管理 | `/api/sys/tenant` | 租户 CRUD、审核 |
| SPU 管理 | `/api/prod/spu` | 商品 CRUD、审核 |
| 库存管理 | `/api/inv/inventory` | 库存查询、锁定、释放 |
| 订单管理 | `/api/order` | 订单查询、取消 |
