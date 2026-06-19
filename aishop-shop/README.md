# aishop-shop 店铺模块

店铺域核心模块，负责多平台店铺管理、商品铺货、订单同步等功能。

## 模块结构

```
aishop-shop
├── src/main/java/com/aishop/platform/shop/
│   ├── adapter/           # 平台适配器
│   │   └── PlatformAdapter.java       # 统一适配接口
│   │
│   ├── controller/        # 控制器
│   │   └── ShopStoreController.java   # 店铺管理API
│   │
│   ├── entity/            # 实体类
│   │   ├── ShopStore.java             # 平台店铺
│   │   ├── ShopStoreGroup.java        # 店铺分组
│   │   ├── ShopStoreProduct.java      # 店铺商品
│   │   ├── ShopCategoryMapping.java   # 类目映射
│   │   ├── ShopPublishTask.java       # 铺货任务
│   │   └── ShopPublishTaskItem.java   # 铺货明细
│   │
│   ├── enums/             # 枚举类
│   │   ├── PlatformType.java          # 平台类型
│   │   ├── AuthStatus.java            # 授权状态
│   │   └── StoreStatus.java           # 店铺状态
│   │
│   ├── mapper/            # MyBatis Mapper
│   │   ├── ShopStoreMapper.java
│   │   ├── ShopStoreGroupMapper.java
│   │   ├── ShopStoreProductMapper.java
│   │   ├── ShopCategoryMappingMapper.java
│   │   ├── ShopPublishTaskMapper.java
│   │   └── ShopPublishTaskItemMapper.java
│   │
│   └── service/           # 服务层
│       ├── ShopStoreService.java
│       └── impl/
│           └── ShopStoreServiceImpl.java
│
└── pom.xml
```

## 核心功能

### 1. 店铺管理
- 多平台店铺接入（抖音/快手/拼多多/淘宝/视频号/京东）
- OAuth2.0授权管理
- 店铺分组管理
- 店铺状态管理（启用/禁用）

### 2. 商品铺货
- 批量铺货到多个店铺
- 标题策略（原样/替换/模板/AI优化）
- 价格策略（原价/加价/比例）
- 库存策略（全部/固定/比例）
- 异步执行铺货任务
- 失败重试机制

### 3. 平台适配
- 统一的PlatformAdapter接口
- 各平台独立实现
- 易于扩展新平台

### 4. HTTP客户端封装
- 基于OkHttp的通用HTTP客户端
- 支持GET/POST/PUT/DELETE请求
- 支持JSON和表单请求
- 内置签名工具（MD5/HMAC-SHA256）
- 内置限流器（基于Redis）
- 内置重试机制（指数退避）

## API接口

### 店铺管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/shop/store/page | 分页查询店铺 |
| GET | /api/shop/store/list | 查询所有店铺 |
| GET | /api/shop/store/list/platform | 按平台查询店铺 |
| GET | /api/shop/store/{id} | 查询店铺详情 |
| POST | /api/shop/store | 创建店铺 |
| PUT | /api/shop/store/{id} | 更新店铺 |
| PUT | /api/shop/store/{id}/disable | 禁用店铺 |
| PUT | /api/shop/store/{id}/enable | 启用店铺 |
| DELETE | /api/shop/store/{id} | 删除店铺 |

### 铺货管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/shop/publish/task | 创建铺货任务 |
| POST | /api/shop/publish/task/{taskId}/execute | 执行铺货任务 |
| GET | /api/shop/publish/task/list | 铺货任务列表 |
| GET | /api/shop/publish/task/{taskId} | 任务详情 |
| GET | /api/shop/publish/task/{taskId}/items | 任务明细列表 |
| POST | /api/shop/publish/task/{taskId}/retry | 重试失败项 |
| POST | /api/shop/publish/task/{taskId}/cancel | 取消任务 |
| GET | /api/shop/publish/store/{storeId}/products | 店铺铺货商品 |

### 订单管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/shop/order/sync | 同步订单 |
| GET | /api/shop/order/list | 订单列表 |
| GET | /api/shop/order/{orderNo} | 订单详情 |
| POST | /api/shop/order/{orderNo}/sync-status | 同步订单状态 |
| POST | /api/shop/order/{orderNo}/ship | 订单发货 |
| POST | /api/shop/order/batch-ship | 批量发货 |

### 库存管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/shop/inventory/sync/{skuId} | 同步库存到所有店铺 |
| POST | /api/shop/inventory/sync/{skuId}/store/{storeId} | 同步库存到指定店铺 |
| POST | /api/shop/inventory/sync/batch | 批量同步库存 |
| POST | /api/shop/inventory/allocation | 更新库存分配 |
| GET | /api/shop/inventory/allocation/{skuId} | 查询库存分配 |
| POST | /api/shop/inventory/deduct | 扣减库存 |
| POST | /api/shop/inventory/release | 释放库存 |
| GET | /api/shop/inventory/alerts | 查询库存预警 |
| GET | /api/shop/inventory/available/{skuId} | 查询SKU可用库存 |
| GET | /api/shop/inventory/available/{skuId}/store/{storeId} | 查询店铺可用库存 |

## 平台适配器

### 已实现的适配器

| 平台 | 适配器类 | 状态 |
|------|----------|------|
| 抖音小店 | DouyinAdapter | ✅ 基础框架 |
| 快手小店 | KuaishouAdapter | ✅ 基础框架 |
| 拼多多 | PinduoduoAdapter | ✅ 基础框架 |
| 淘宝 | TaobaoAdapter | 🔲 待实现 |
| 视频号 | ShipinhaoAdapter | 🔲 待实现 |
| 京东 | JingdongAdapter | 🔲 待实现 |

### 适配器接口

```java
public interface PlatformAdapter {
    PlatformType getPlatformType();
    String getAuthUrl(String redirectUri, String state);
    AuthToken exchangeToken(String authCode);
    AuthToken refreshToken(String refreshToken);
    ShopInfo getShopInfo(String accessToken);
    CreateProductResult createProduct(String accessToken, PlatformProduct product);
    UpdateProductResult updateProduct(String accessToken, String platformProductId, PlatformProduct product);
    UpdateInventoryResult updateInventory(String accessToken, String platformSkuId, int quantity);
    OrderPullResult pullOrders(String accessToken, LocalDateTime startTime, LocalDateTime endTime, int page, int pageSize);
    ShipResult shipOrder(String accessToken, String platformOrderId, String logisticsCompany, String logisticsNo);
}
```

### 使用示例

```java
@Autowired
private PlatformAdapterFactory adapterFactory;

// 获取抖音适配器
PlatformAdapter douyinAdapter = adapterFactory.getAdapter(PlatformType.DOUYIN);

// 获取授权URL
String authUrl = douyinAdapter.getAuthUrl("https://your-domain.com/callback", "random_state");

// 换取token
AuthToken token = douyinAdapter.exchangeToken("auth_code_from_callback");

// 创建商品
PlatformProduct product = new PlatformProductDTO();
product.setName("测试商品");
CreateProductResult result = douyinAdapter.createProduct(token.getAccessToken(), product);
```

## 铺货服务使用示例

### 创建铺货任务

```bash
POST /api/shop/publish/task
{
  "tenantId": 1,
  "operatorId": 1,
  "taskType": 1,
  "titleStrategy": 3,
  "titleTemplate": "{name} 优质好货",
  "priceStrategy": 2,
  "priceValue": 10.00,
  "inventoryStrategy": 2,
  "inventoryValue": 100,
  "items": [
    {
      "spuId": 1,
      "skuId": 1,
      "storeId": 1
    },
    {
      "spuId": 1,
      "skuId": 1,
      "storeId": 2
    }
  ]
}
```

### 执行铺货任务

```bash
POST /api/shop/publish/task/1/execute
```

### 查询任务状态

```bash
GET /api/shop/publish/task/1
```

### 重试失败项

```bash
POST /api/shop/publish/task/1/retry
```

## 订单同步使用示例

### 同步订单

```bash
POST /api/shop/order/sync?storeId=1&startTime=2026-06-01 00:00:00&endTime=2026-06-19 23:59:59
```

### 查询订单列表

```bash
GET /api/shop/order/list?tenantId=1&storeId=1&orderStatus=2&current=1&size=20
```

### 订单发货

```bash
POST /api/shop/order/ORD123456/ship
{
  "logisticsCompany": "SF",
  "logisticsNo": "SF1234567890"
}
```

### 批量发货

```bash
POST /api/shop/order/batch-ship
{
  "items": [
    {
      "orderNo": "ORD123456",
      "logisticsCompany": "SF",
      "logisticsNo": "SF1234567890"
    },
    {
      "orderNo": "ORD789012",
      "logisticsCompany": "YTO",
      "logisticsNo": "YT9876543210"
    }
  ]
}
```

## 库存同步使用示例

### 同步库存到所有店铺

```bash
POST /api/shop/inventory/sync/1
```

### 同步库存到指定店铺

```bash
POST /api/shop/inventory/sync/1/store/1
```

### 批量同步库存

```bash
POST /api/shop/inventory/sync/batch
[1, 2, 3, 4, 5]
```

### 更新库存分配

```bash
POST /api/shop/inventory/allocation
{
  "skuId": 1,
  "storeId": 1,
  "allocQty": 50,
  "allocMode": 1
}
```

### 扣减库存（订单使用）

```bash
POST /api/shop/inventory/deduct
{
  "skuId": 1,
  "storeId": 1,
  "quantity": 2,
  "orderNo": "ORD123456"
}
```

### 释放库存（取消订单使用）

```bash
POST /api/shop/inventory/release
{
  "skuId": 1,
  "storeId": 1,
  "quantity": 2,
  "orderNo": "ORD123456"
}
```

### 查询库存预警

```bash
GET /api/shop/inventory/alerts?tenantId=1
```

## 定时任务

### 订单同步定时任务

| 任务 | Cron表达式 | 说明 |
|------|------------|------|
| syncOrders | `0 */5 * * * ?` | 每5分钟同步一次订单 |
| syncOrdersDaily | `0 0 2 * * ?` | 每天凌晨2点全量同步前一天订单 |

### 库存同步定时任务

| 任务 | Cron表达式 | 说明 |
|------|------------|------|
| syncInventory | `0 */10 * * * ?` | 每10分钟同步一次库存 |
| checkInventoryAlerts | `0 0 * * * ?` | 每小时检查一次库存预警 |

### 令牌刷新定时任务

| 任务 | Cron表达式 | 说明 |
|------|------------|------|
| refreshTokens | `0 0 * * * ?` | 每小时刷新即将过期的令牌 |
| checkExpiredTokens | `0 0 3 * * ?` | 每天凌晨3点检查授权过期的店铺 |

## 后续开发计划

1. **完善平台适配器**
   - 实现实际的HTTP调用（使用OkHttp）
   - 添加签名验证
   - 添加限流处理
   - 添加失败重试

2. **铺货服务**
   - PublishService 铺货任务管理
   - 批量铺货执行
   - 铺货结果处理

3. **订单同步服务**
   - OrderSyncService 订单拉取
   - 订单状态同步
   - 物流信息回传

4. **库存同步服务**
   - InventorySyncService 库存同步
   - 防超卖机制
   - 库存分配策略

5. **定时任务**
   - OrderSyncJob 订单定时同步
   - InventorySyncJob 库存定时同步
   - TokenRefreshJob 令牌定时刷新
