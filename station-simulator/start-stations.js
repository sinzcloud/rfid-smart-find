const fs = require("fs");
const path = require("path");
const { spawn } = require("child_process");

const simulatorScript = path.resolve(__dirname, "rfid_station.js");
const configPath = path.resolve(__dirname, process.argv[2] || "stations.config.json");

if (!fs.existsSync(simulatorScript)) {
  console.error(`[错误] 缺少模拟器脚本: ${simulatorScript}`);
  process.exit(1);
}

if (!fs.existsSync(configPath)) {
  console.error(`[错误] 缺少配置文件: ${configPath}`);
  process.exit(1);
}

let config;
try {
  config = JSON.parse(fs.readFileSync(configPath, "utf8"));
} catch (error) {
  console.error(`[错误] 配置 JSON 格式无效: ${error.message}`);
  process.exit(1);
}

const mqttHost = process.env.MQTT_HOST || (config.mqtt && config.mqtt.host) || "localhost";
const mqttPort = String(
  process.env.MQTT_PORT || ((config.mqtt && config.mqtt.port) || 1883)
);
const defaults = config.defaults || {};
const stations = Array.isArray(config.stations) ? config.stations : [];

if (stations.length === 0) {
  console.error("[错误] 配置中未找到任何基站。");
  process.exit(1);
}

const stationIdSet = new Set();
const children = [];

for (const station of stations) {
  const stationId = String(station.stationId || "").trim();
  if (!stationId) {
    console.error("[错误] 每个基站都必须配置 stationId。");
    process.exit(1);
  }
  if (stationIdSet.has(stationId)) {
    console.error(`[错误] 配置中存在重复 stationId: ${stationId}`);
    process.exit(1);
  }
  stationIdSet.add(stationId);

  const tagPool = Array.isArray(station.tagPool)
    ? station.tagPool.map((v) => String(v).trim()).filter(Boolean)
    : [];
  if (tagPool.length === 0) {
    console.error(`[错误] 基站 ${stationId} 的 tagPool 为空。`);
    process.exit(1);
  }
  if (new Set(tagPool).size !== tagPool.length) {
    console.error(`[错误] 基站 ${stationId} 的 tagPool 含重复 EPC。`);
    process.exit(1);
  }

  const env = {
    ...process.env,
    MQTT_HOST: mqttHost,
    MQTT_PORT: mqttPort,
    STATION_ID: stationId,
    MQTT_TASK_TOPIC:
      station.taskTopic || defaults.taskTopicTemplate?.replace("{stationId}", stationId) || `rfid/task/${stationId}`,
    MQTT_DATA_TOPIC:
      station.dataTopic || defaults.dataTopicTemplate?.replace("{stationId}", stationId) || `rfid/data/${stationId}`,
    TAG_POOL: tagPool.join(","),
    READER_ID: station.readerId || defaults.readerId || "reader-001",
    ANTENNA_ID: station.antennaId || defaults.antennaId || "ANT-1",
    RF_FREQUENCY: String(station.rfFrequency ?? defaults.rfFrequency ?? 920.5),
    RF_PHASE: String(station.rfPhase ?? defaults.rfPhase ?? 0.0),
    PUBLISH_INTERVAL_SEC: String(
      station.publishIntervalSec ?? defaults.publishIntervalSec ?? 1.0
    ),
    RSSI_BASE: String(station.rssiBase ?? defaults.rssiBase ?? -60),
    RSSI_JITTER_MIN: String(station.rssiJitterMin ?? defaults.rssiJitterMin ?? -5),
    RSSI_JITTER_MAX: String(station.rssiJitterMax ?? defaults.rssiJitterMax ?? 3),
    TARGET_RSSI_BOOST: String(
      station.targetRssiBoost ?? defaults.targetRssiBoost ?? 8
    ),
    FIND_HOLD_SECONDS: String(
      station.findHoldSeconds ?? defaults.findHoldSeconds ?? 20
    )
  };

  const child = spawn(process.execPath, [simulatorScript], {
    cwd: __dirname,
    env,
    stdio: ["ignore", "pipe", "pipe"]
  });

  child.stdout.on("data", (chunk) => {
    process.stdout.write(chunk);
  });

  child.stderr.on("data", (chunk) => {
    process.stderr.write(chunk);
  });

  child.on("exit", (code) => {
    console.log(`[station ${stationId}] 进程已退出，退出码 ${code}`);
  });

  children.push(child);
}

console.log(
  `已通过 Node.js 启动 ${children.length} 个基站，MQTT ${mqttHost}:${mqttPort}`
);

function stopAll() {
  for (const child of children) {
    if (!child.killed) {
      child.kill("SIGINT");
    }
  }
  setTimeout(() => process.exit(0), 300);
}

process.on("SIGINT", stopAll);
process.on("SIGTERM", stopAll);
