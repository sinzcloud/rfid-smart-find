const mqtt = require("mqtt");

function readNumber(name, defaultValue, parseFn) {
  const raw = process.env[name];
  if (raw === undefined || raw === "") {
    return defaultValue;
  }
  const value = parseFn(raw);
  if (Number.isNaN(value)) {
    throw new Error(`Invalid numeric env ${name}: ${raw}`);
  }
  return value;
}

const MQTT_HOST = process.env.MQTT_HOST || "localhost";
const MQTT_PORT = readNumber("MQTT_PORT", 1883, Number);
const STATION_ID = process.env.STATION_ID || "001";
const TASK_TOPIC = process.env.MQTT_TASK_TOPIC || `rfid/task/${STATION_ID}`;
const DATA_TOPIC = process.env.MQTT_DATA_TOPIC || `rfid/data/${STATION_ID}`;
const READER_ID = process.env.READER_ID || "reader-001";
const ANTENNA_ID = process.env.ANTENNA_ID || "ANT-1";
const RF_FREQUENCY = readNumber("RF_FREQUENCY", 920.5, Number);
const RF_PHASE = readNumber("RF_PHASE", 0.0, Number);
const PUBLISH_INTERVAL_SEC = readNumber("PUBLISH_INTERVAL_SEC", 1.0, Number);
const RSSI_BASE = readNumber("RSSI_BASE", -60, parseInt);
const RSSI_JITTER_MIN = readNumber("RSSI_JITTER_MIN", -5, parseInt);
const RSSI_JITTER_MAX = readNumber("RSSI_JITTER_MAX", 3, parseInt);
const TARGET_RSSI_BOOST = readNumber("TARGET_RSSI_BOOST", 8, parseInt);
const FIND_HOLD_SECONDS = readNumber("FIND_HOLD_SECONDS", 20, Number);

const rawTags =
  process.env.TAG_POOL ||
  "E2000017221101441890ABCD,E2000017221101441890BCDE,E2000017221101441890CDEF";
const TAG_POOL = rawTags
  .split(",")
  .map((tag) => tag.trim())
  .filter(Boolean);

if (TAG_POOL.length === 0) {
  throw new Error("TAG_POOL 为空，请至少提供一个 EPC。");
}

const unique = new Set(TAG_POOL);
if (unique.size !== TAG_POOL.length) {
  throw new Error("同一基站内 TAG_POOL 存在重复 EPC。");
}

class SimulatedTag {
  constructor(epc) {
    this.epc = epc;
    this.targetDeadline = 0;
  }

  onFind(targetEpc) {
    if (targetEpc !== this.epc) {
      return false;
    }
    this.targetDeadline = Date.now() + FIND_HOLD_SECONDS * 1000;
    console.log(`[标签 ${this.epc} @ 基站 ${STATION_ID}] 我收到了定位指令`);
    return true;
  }

  buildPayload() {
    const now = Date.now();
    const isTargeting = now <= this.targetDeadline;
    const jitter =
      Math.floor(Math.random() * (RSSI_JITTER_MAX - RSSI_JITTER_MIN + 1)) +
      RSSI_JITTER_MIN;
    let rssi = RSSI_BASE + jitter;
    if (isTargeting) {
      rssi += TARGET_RSSI_BOOST;
    }

    return [
      {
        deviceId: STATION_ID,
        epc: this.epc,
        rssi,
        readerId: READER_ID,
        antennaId: ANTENNA_ID,
        frequency: RF_FREQUENCY,
        phase: RF_PHASE + (Math.random() * 10 - 5),
        timestamp: now
      },
      isTargeting
    ];
  }
}

const tags = TAG_POOL.map((epc) => new SimulatedTag(epc));
let publishIndex = 0;
let publishTimer = null;

const client = mqtt.connect({
  host: MQTT_HOST,
  port: MQTT_PORT,
  keepalive: 60,
  reconnectPeriod: 1000
});

client.on("connect", () => {
  console.log(`[基站 ${STATION_ID}] 已连接 MQTT ${MQTT_HOST}:${MQTT_PORT}`);
  console.log(`[基站 ${STATION_ID}] 启动成功，标签池: ${TAG_POOL.join(", ")}`);
  client.subscribe(TASK_TOPIC, (err) => {
    if (err) {
      console.error(`[基站 ${STATION_ID}] 订阅失败: ${err.message}`);
      return;
    }
    console.log(`[基站 ${STATION_ID}] 已订阅任务主题: ${TASK_TOPIC}`);
  });
});

client.on("message", (topic, payload) => {
  let data;
  try {
    data = JSON.parse(payload.toString("utf8"));
  } catch (error) {
    console.warn(`[基站 ${STATION_ID}] 收到无效 MQTT 消息: ${payload}`);
    return;
  }

  const cmd = data.cmd;
  if (cmd !== "find") {
    console.log(`[基站 ${STATION_ID}] 收到非 find 命令，忽略: ${cmd}`);
    return;
  }

  const targetEpc = data.epc;
  console.log(`[基站 ${STATION_ID}] 收到 MQTT 通知: cmd=find, epc=${targetEpc}`);
  if (!targetEpc) {
    console.warn(`[基站 ${STATION_ID}] find 命令缺少 epc`);
    return;
  }

  let matched = false;
  for (const tag of tags) {
    if (tag.onFind(targetEpc)) {
      matched = true;
      console.log(`[基站 ${STATION_ID}] 已转发到 RFID 标签: ${targetEpc}`);
    }
  }

  if (!matched) {
    console.log(`[基站 ${STATION_ID}] 本基站没有标签 ${targetEpc}，无法转发`);
  }
});

client.on("error", (err) => {
  console.error(`[基站 ${STATION_ID}] MQTT 错误: ${err.message}`);
});

client.on("reconnect", () => {
  console.log(`[基站 ${STATION_ID}] 正在重连 MQTT`);
});

function publishLoop() {
  const tag = tags[publishIndex];
  publishIndex = (publishIndex + 1) % tags.length;
  const [payload, isTargeting] = tag.buildPayload();
  client.publish(DATA_TOPIC, JSON.stringify(payload));
  if (isTargeting) {
    console.log(`[基站 ${STATION_ID}] 正在扫描目标标签: ${payload.epc}`);
  } else {
    console.log(`[基站 ${STATION_ID}] 常规扫描标签: ${payload.epc}`);
  }
}

publishTimer = setInterval(publishLoop, PUBLISH_INTERVAL_SEC * 1000);

function shutdown() {
  if (publishTimer) {
    clearInterval(publishTimer);
    publishTimer = null;
  }
  client.end(true, () => {
    process.exit(0);
  });
}

process.on("SIGINT", shutdown);
process.on("SIGTERM", shutdown);
