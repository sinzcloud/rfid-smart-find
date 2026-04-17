# RFID Smart Find

基于 `Spring Boot + MQTT + Redis + WebSocket` 的 RFID 寻物演示项目，包含后端服务、前端可视化页面和 Node.js 基站模拟器。

## 项目结构

```text
rfid-smart-find/
├─ backend/                 # Spring Boot 后端（含静态页面）
├─ station-simulator/       # Node.js 模拟基站
├─ docker/
│  └─ docker-compose.yml                # EMQX + Redis + MySQL（基础依赖）
└─ README.md
```

## 核心能力

- 通过 MQTT 下发寻物任务，并监听基站上报数据。
- 将标签状态写入 Redis，维护任务状态机：
  `QUEUED -> SCANNING -> FOUND -> ACTIVATED -> COMPLETED`。
- 基于最近若干条 RSSI 数据进行简易加权定位。
- 通过 WebSocket 实时推送标签状态到前端地图页面。
- 前端支持发起寻物、实时查看设备/RSSI/任务状态/定位信息。

## 技术栈

- Java 17
- Spring Boot 3.2.0
- Redis 7
- MySQL 8
- Eclipse Paho MQTT Client
- WebSocket
- Node.js（模拟器）
- EMQX（MQTT Broker）

## 消息与接口

### MQTT 主题

- 任务下发（按基站）：`rfid/task/{stationId}`
- 标签数据订阅：`rfid/data/#`
- 执行器控制前缀：`rfid/actuators/{deviceId}`

### HTTP 接口

- `POST /rfid/find?epc={epc}`
  - 功能：兼容旧接口，按 EPC 直接发起寻物任务。
- `POST /rfid/bind?productCode={p}&epc={e}&stationId={s}`
  - 功能：入录绑定关系（商品编码 -> EPC，EPC -> 基站）。
- `GET /rfid/bind?productCode={p}`
  - 功能：按商品编码查询绑定关系。
- `POST /rfid/notify?productCode={p}`
  - 功能：按商品编码查询绑定后，定向通知对应基站查找对应标签。
- `POST /rfid/pickup?productCode={p}`
  - 功能：商品取走，解除该商品与 EPC/基站绑定关系。
- `GET /rfid/status?epc={epc}`
  - 功能：查询当前标签状态；不存在时返回 404。

### WebSocket

- 地址：`/ws/tag-status`
- 功能：广播 `TagStatus`，前端按当前 EPC 过滤并实时刷新页面。

## 快速启动

### 方式一：本地开发（推荐）

1. 启动基础依赖（EMQX + Redis + MySQL）：

```bash
docker compose -f docker/docker-compose.yml up -d
```

其中 MySQL 会在首次创建数据卷时自动执行：

- `docker/mysql/001_schema.sql`（建表）
- `docker/mysql/002_seed.sql`（初始化基站/标签/商品/绑定）

如果你修改了初始化 SQL 并希望重新执行，需要删除数据卷后重建：

```bash
docker compose -f docker/docker-compose.yml down -v
docker compose -f docker/docker-compose.yml up -d
```

2. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

3. 启动 Node.js 模拟器：

```bash
cd station-simulator
npm install
```

单基站：

```bash
node rfid_station.js
```

多基站（默认读取 `station-simulator/stations.config.json`）：

```bash
node station-simulator/start-stations.js
```

Windows 下可直接使用批处理：

```bat
station-simulator\start-stations-node.bat
```

可选参数：

```bat
station-simulator\start-stations-node.bat [config_path] [mqtt_host] [mqtt_port]
```

4. 打开页面：

```text
http://localhost:8080/
```

数据库初始化 SQL 已写入测试绑定，可直接输入以下商品编码查询：

- `SKU-1001` / `SKU-1002` / `SKU-1003` -> 基站 `001`
- `SKU-2001` / `SKU-2002` / `SKU-2003` -> 基站 `002`
- `SKU-3001` / `SKU-3002` / `SKU-3003` -> 基站 `003`

### 方式二：Docker 全容器（需要先修改 compose）

当前 `docker/docker-compose.yml` 中 `backend` 与 `simulator` 服务是注释状态。  
如果要一条命令起全套，需要先取消注释对应服务，再执行：

```bash
docker compose -f docker/docker-compose.yml up --build
```

## 配置说明

后端配置文件：`backend/src/main/resources/application.yml`

主要环境变量：

- `REDIS_HOST`（默认 `localhost`）
- `REDIS_PORT`（默认 `6379`）
- `MQTT_HOST`（默认 `localhost`）
- `MQTT_PORT`（默认 `1883`）

数据库配置（用于商品/标签/基站/绑定持久化）：

- `DB_URL`（默认 `jdbc:mysql://localhost:3306/rfid_smart_find?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai`）
- `DB_USER`（默认 `rfid`）
- `DB_PASSWORD`（默认 `rfid123`）
- `JPA_DDL_AUTO`（默认 `update`）

持久化表：`station`、`rfid_tag`、`product`、`product_binding`

模拟器环境变量（可选）：

- `MQTT_HOST` / `MQTT_PORT`
- `STATION_ID`（默认 `001`）
- `MQTT_TASK_TOPIC`（默认 `rfid/task/{STATION_ID}`）
- `MQTT_DATA_TOPIC`（默认 `rfid/data/{STATION_ID}`）
- `TAG_POOL`（逗号分隔 EPC 列表）
  - 同一基站内不允许重复 EPC，建议不同基站之间也保持全局不重复
- `PUBLISH_INTERVAL_SEC`（默认 `1.0`）
- `FIND_HOLD_SECONDS`（收到寻物后持续聚焦目标标签的秒数，默认 `20`）
- `TARGET_RSSI_BOOST`（目标标签在寻物期间的 RSSI 增强值，默认 `8`）

日志行为（便于联调）：

- 基站收到 MQTT 任务后会输出：`收到MQTT通知`、`已转发到 RFID 标签`
- 命中的标签会输出：`我收到了定位指令`

## 典型流程

1. 在页面输入商品编码，点击“查询绑定”。
2. 点击“通知寻物”，后端查询绑定并发布到 `rfid/task/{stationId}`，消息含 `epc`。
3. 基站模拟器收到任务后输出“收到MQTT通知/已转发到RFID标签”，标签输出“我收到了定位指令”。
4. 模拟器持续上报标签数据，后端更新状态并通过 WebSocket 推送到页面。
5. 商品取走时可点击“商品取走”，后端解除绑定关系。

## 参考入口

- 后端入口：`backend/src/main/java/com/rfid/RfidSmartFindApplication.java`
- 前端页面：`backend/src/main/resources/static/index.html`
- 模拟器：`station-simulator/rfid_station.js`
- Docker 编排：`docker/docker-compose.yml`
