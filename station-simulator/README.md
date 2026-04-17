# Station Simulator (Node.js)

RFID 基站模拟器，基于 Node.js + MQTT。

## 1. 环境要求

- Node.js 18+（建议 20+）
- 可用 MQTT Broker（例如 EMQX，默认 `localhost:1883`）

## 2. 安装依赖

在 `station-simulator` 目录执行：

```bash
npm install
```

## 3. 启动方式

### 3.1 单基站启动

```bash
npm run single
```

等价命令：

```bash
node rfid_station.js
```

### 3.2 多基站启动（推荐）

```bash
npm run multi
```

等价命令：

```bash
node start-stations.js stations.config.json
```

Windows 下也可以：

```bat
start-stations-node.bat
```

带参数：

```bat
start-stations-node.bat [config_path] [mqtt_host] [mqtt_port]
```

## 4. 配置文件说明

默认配置文件：`stations.config.json`

关键字段：

- `mqtt.host` / `mqtt.port`：MQTT 地址
- `defaults.*`：所有基站的默认参数
- `stations[]`：基站列表
- `stations[].stationId`：基站编号（必须唯一）
- `stations[].tagPool`：该基站下 EPC 列表（同一基站内不能重复）

示例（节选）：

```json
{
  "mqtt": { "host": "localhost", "port": 1883 },
  "stations": [
    { "stationId": "001", "tagPool": ["EPC-A001", "EPC-A002"] },
    { "stationId": "002", "tagPool": ["EPC-B001", "EPC-B002"] }
  ]
}
```

## 5. 常用环境变量

### 单基站脚本（`rfid_station.js`）

- `MQTT_HOST` / `MQTT_PORT`
- `STATION_ID`
- `MQTT_TASK_TOPIC`（默认 `rfid/task/{STATION_ID}`）
- `MQTT_DATA_TOPIC`（默认 `rfid/data/{STATION_ID}`）
- `TAG_POOL`（逗号分隔 EPC）
- `PUBLISH_INTERVAL_SEC`
- `RSSI_BASE` / `RSSI_JITTER_MIN` / `RSSI_JITTER_MAX`
- `TARGET_RSSI_BOOST`
- `FIND_HOLD_SECONDS`

### 多基站脚本（`start-stations.js`）

支持用环境变量覆盖：

- `MQTT_HOST`
- `MQTT_PORT`

## 6. 日志说明

- `已连接 MQTT`：连接成功
- `已订阅任务主题`：订阅 `rfid/task/{stationId}` 成功
- `常规扫描标签`：正常上报标签数据
- `收到 MQTT 通知: cmd=find`：收到寻物指令
- `正在扫描目标标签`：命中目标 EPC 后进入聚焦阶段

## 7. 常见问题

### 依赖缺失

报错 `Missing dependency: mqtt`：

```bash
npm install
```

### MQTT 无法连接

确认：

1. Broker 已启动并可访问
2. `MQTT_HOST`、`MQTT_PORT` 正确
3. 防火墙未阻断端口（默认 1883）
