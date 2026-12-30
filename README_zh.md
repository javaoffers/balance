# Balance

> 将海量数据均匀地分布到集群中每台服务器的内存里，用于快速构建或检索。数据可来源于 DB，由协调者统一分片并广播给参与者执行。

[English](./README.md)

Balance 是一个基于 Zookeeper 的**分布式数据分片与负载均衡框架**。它通过 `Coordinator / Participant` 角色模型，利用**两阶段广播（two-stage broadcast）**机制，将大量数据（如缓存预热数据）在集群各节点内存中均匀分布，并保证集群分片的一致性。在此之上，还提供了一套分布式的**作业调度（job schedule）**能力。

## 核心特性

- **均匀分片**：协调者负责计算分片，将海量数据均匀打散到每台服务器的内存中。
- **两阶段广播**：`pending → sharding → running` 三段式广播，配合 ACK 机制，保证集群分片一致性。
- **角色自动竞选**：每个节点启动时先竞争成为 Coordinator，失败则降级为 Participant，无需外部指定主节点。
- **故障检测与补偿**：超时检测、失败节点快照（faildown）、参与者自动剔除，以及作业失败后的 `recoup` 补偿。
- **一致性校验**：后台 `ConsistencyCheckTask` 持续检查集群状态，断线重连后自动恢复。
- **基于 Zookeeper 实现**：使用 Curator，节点监听 + 临时节点表达存活状态。
- **可扩展 SPI**：协调者、参与者、分片策略均为接口，可自行实现替换。

## 模块说明

| 模块 | 说明 |
| --- | --- |
| `spi` | 核心服务接口定义：`BalanceServer`、`Coordinator`、`Participant`、`Partition`、`Balance` 分片策略及各类 Listener。 |
| `core` | 抽象实现 `AbstractBalanceServer`，封装角色竞选、命名空间管理、广播任务调度（`task/coordinator`、`task/participant`）、一致性校验等核心逻辑。 |
| `support/zookeeper` | 基于 Curator（新版 ZK）的 `BalanceServer` 实现：`ZookeeperBalanceServer` / `ZookeeperBalanceCoordinator` / `ZookeeperBalanceParticipant`。 |
| `support/zookeeper-34` | 针对 Zookeeper 3.4.x 的兼容实现。 |
| `job` | 作业调度层：`BalanceJob` 接口、`JobManager`、Cron 调度、分片作业执行与补偿。 |
| `sample` | 使用示例：服务启动、作业调度、Cron 等。 |

## 架构概览

```
                ┌──────────────────────────────────────┐
                │           Coordinator (主)            │
                │   竞选产生 · 监听 participants        │
                │   pendingBroadcast → shardingBroadcast│
                │          → runningBroadcast           │
                └───────────────┬──────────────────────┘
                                │ 广播分片结果 (写 coordinator 节点)
               ┌────────────────┼────────────────┐
               ▼                ▼                ▼
        ┌──────────┐      ┌──────────┐      ┌──────────┐
        │Participant│     │Participant│     │Participant│
        │  执行分片  │     │  执行分片  │     │  执行分片  │
        │  ACK 回执  │     │  ACK 回执  │     │  ACK 回执  │
        └──────────┘      └──────────┘      └──────────┘
```

**Zookeeper 命名空间结构：**

```
/balance-server/
└── {balanceId}/                 # 一个平衡任务的全局唯一命名空间
    ├── coordinator              # 临时节点，标识当前 Coordinator（谁抢到谁是主）
    ├── participants/            # 参与者目录
    │   └── {participantId}      # 临时节点，标识一个存活的 Participant，携带 meta 信息
    └── faildowns/               # 失败节点快照，用于补偿
```

## 快速开始

### 1. 环境要求

- JDK 1.8+
- Maven 3.x
- Zookeeper（本地 `localhost:2181` 用于示例）

### 2. 编译

```bash
mvn clean install -DskipTests
```

### 3. 启动一个 Balance 集群

以 `ZookeeperBalanceServerSample` 为例，启动 3 个节点，框架会自动选出一个 Coordinator：

```java
CuratorFramework curatorFramework = CuratorFrameworkFactory.newClient(
        "localhost:2181", new ExponentialBackoffRetry(1000, 3));
curatorFramework.start();

String id = UUID.randomUUID().toString();
ZookeeperBalanceServer server = new ZookeeperBalanceServer(
        "MyBalanceService",      // balanceName / balanceId
        curatorFramework,
        20,                       // shardingNum，-1 表示按参与者数量自动分片
        id,                       // coordinatorId / participantId
        new ZookeeperBalanceCoordinator(),
        new ZookeeperBalanceParticipant());
server.start();
```

### 4. 运行分布式作业

实现 `BalanceJob` 接口，通过 `JobManager` 调度：

```java
ZookeeperBalanceServer server = /* 如上构造 */;
JobManager jobManager = new JobManager(server, new MyBalanceJob());
jobManager.fire();   // 内部会调用 server.start()
```

`BalanceJob` 生命周期：

```java
public class MyBalanceJob implements BalanceJob {
    // 仅 master（Coordinator）调用，分片准备完成前执行
    public void prepare(String id, int shardingCount) { }

    // 每个参与者按自己的分片号执行
    public JobStatue job(String id, List<Integer> shardingNum) {
        // ... 处理属于本节点的分片数据
        return JobStatue.SUCCESS;
    }

    // 作业失败后的补偿（不保证幂等，仅补偿一次）
    public JobStatue recoup(String id, List<Integer> shardingNum) {
        return JobStatue.SUCCESS;
    }

    // 全部分片完成（仅 master 调用）
    public void done(String id) { }

    // 补偿仍失败时的最终回调
    public void fail(String id, Map<Integer, String> failShardingNum) { }
}
```

更多示例见 `sample` 模块：

- `ZookeeperBalanceServerSample` — 集群启动与角色竞选
- `ZookeeperBalanceJobSample` — 分布式作业调度
- `CronJobManagerSample` / `CronSample` — Cron 定时调度
- `PrintJobSample` / `HelloJob` — 简单作业实现

## Cron 定时调度

基于 [Quartz](https://www.quartz-scheduler.org/) 的 Cron 表达式实现，由两个类组合使用：

- `CronJobManager` —— 将一个 `BalanceJob` 与 Cron 表达式绑定。
- `CronJobSchedule` —— 统一调度入口，可注册多个 `CronJobManager`、统一启动，并支持运行时重置表达式。

```java
ZookeeperBalanceServer server = /* 如上构造 */;

// 用 Cron 表达式包装作业（每分钟执行一次）
CronJobManager cronJobManager =
        new CronJobManager(server, new MyBalanceJob(), "0 0/1 * * * ?");

// 注册一个或多个作业后启动
CronJobSchedule cronJobSchedule = new CronJobSchedule();
cronJobSchedule.addCronJobManager(cronJobManager);
cronJobSchedule.start();   // 启动 Quartz 调度器，内部触发 server.start()
```

**运行时动态重置**——无需重启即可更换已注册作业的表达式：

```java
cronJobSchedule.reset(balanceJob, balanceName, "0 0/5 * * * ?");
```

> 每个 Cron 触发点，只有 Coordinator（主）才会真正发起分片广播，Participant 仅待命接收。Quartz 调度器在每个节点本地运行，但分片广播由选出的主节点驱动。

### Cron 表达式格式（Quartz）

Quartz Cron 由 **6 或 7 个字段**组成，以空格分隔——比 Unix cron 多了「秒」位，粒度更细：

| 位置 | 字段 | 取值范围 | 支持的特殊字符 |
| --- | --- | --- | --- |
| 1 | 秒 Seconds | `0-59` | `, - * /` |
| 2 | 分 Minutes | `0-59` | `, - * /` |
| 3 | 时 Hours | `0-23` | `, - * /` |
| 4 | 日 Day-of-month | `1-31` | `, - * ? / L W` |
| 5 | 月 Month | `1-12` 或 `JAN-DEC` | `, - * /` |
| 6 | 周 Day-of-week | `1-7` 或 `SUN-SAT` | `, - * ? / L #` |
| 7 | 年 Year（可选） | 留空 或 `1970-2099` | `, - * /` |

特殊字符说明：

| 字符 | 含义 |
| --- | --- |
| `*` | 任意值（该字段每个单位都触发）。 |
| `?` | 「不指定具体值」——只能用于日或周中的一个，另一个必须为 `*` 或具体值。 |
| `,` | 列出多个值，如 `MON,WED,FRI`。 |
| `-` | 区间，如 `9-18`。 |
| `/` | 步进：`起始/步长`，如 `0/15` 表示从 0 开始每 15 个单位一次。 |
| `L` | 最后（Last）——当月最后一天，或 `6L` 表示最后一个周五。 |
| `W` | 最近的工作日，如 `15W` 表示离 15 号最近的工作日。 |
| `#` | 第几个周几，如 `6#3` 表示当月第 3 个周五。 |

### 常用示例

| 表达式 | 含义 |
| --- | --- |
| `0 0/1 * * * ?` | 每分钟 |
| `0 0/5 * * * ?` | 每 5 分钟 |
| `0 0 * * * ?` | 每整点 |
| `0 0 12 * * ?` | 每天 12:00 |
| `0 0 9-18 * * ?` | 9:00 到 18:00 每小时 |
| `0 0 0 ? * MON` | 每周一 00:00 |
| `0 0 12 ? * SUN` | 每周日 12:00 |
| `0 30 10 L * ?` | 每月最后一天 10:30 |
| `0 0 12 ? * 6#3` | 每月第 3 个周五 12:00 |

> **注意：** Quartz 要求「日」和「周」不能同时指定——其中一个必须写成 `?`。这是写表达式时最常见的 `java.text.ParseException` 来源。

## 关键接口

| 接口 | 职责 |
| --- | --- |
| `BalanceServer<T>` | 底层存储抽象：创建/删除协调者、参与者，同步元数据，注册监听器。 |
| `Coordinator` | 协调者：执行 `pendingBroadcast` / `shardingBroadcast` / `runningBroadcast`，广播分片结果。 |
| `Participant<T>` | 参与者：接收广播 `accept(Broadcast)`，返回 `Command` 状态。 |
| `Partition` | 分片抽象：`partitionId` + `owner`。 |
| `Balance` / `ConsistentBalance` | 分片策略。 |
| `BalanceJob` | 作业生命周期：`prepare → job → recoup → done/fail`。 |

## 状态机与一致性

### 协调者状态流转

协调者用 `lastBroadcastCommand` 记录当前所处状态。所有状态迁移由单线程 `workExecutor` 串行执行的任务驱动，避免并发冲突。一轮正常调度经历如下状态：

```mermaid
stateDiagram-v2
    [*] --> NODE
    NODE --> PENDING: pendingBroadcast
    PENDING --> SHARDING: 全员 PENDING_DONE
    SHARDING --> FINISH_SHARDING: 全员 SHARDING_DONE
    FINISH_SHARDING --> RUNNING: cron 触发
    RUNNING --> FINISH_RUNNING_STARTED: 全员 RUNNING_STARTED
    FINISH_RUNNING_STARTED --> FINISH_RUNNING_WORK_DONE: 全员 RUNNING_WORK_DONE
    FINISH_RUNNING_WORK_DONE --> RUNNING: cron 触发下一轮
    RUNNING --> FAIL_RUNNING_WORK_DONE: 全部参与者下线
    FINISH_RUNNING_STARTED --> FAIL_RUNNING_WORK_DONE: 全部参与者下线
```

| 状态 | 含义 | 期望的参与者 ACK | 全员 ACK 后 |
| --- | --- | --- | --- |
| `PENDING` | 预备分片，通知参与者停止 | `PENDING_DONE` | → `SHARDING` |
| `SHARDING` | 下发分片结果 | `SHARDING_DONE` | → `FINISH_SHARDING` |
| `FINISH_SHARDING` | 分片完成，等待 cron | — | → `RUNNING` |
| `RUNNING` | 通知开始执行 | `RUNNING_STARTED` | → `FINISH_RUNNING_STARTED` |
| `FINISH_RUNNING_STARTED` | 参与者执行作业中 | `RUNNING_WORK_DONE` | → `FINISH_RUNNING_WORK_DONE`（调 `done`/`recoup`） |
| `FINISH_RUNNING_WORK_DONE` | 一轮完成 | — | 等待下一轮 cron |
| `FAIL_RUNNING_WORK_DONE` | 整轮失败 | — | 调 `fail` |

每个广播阶段挂一个 30s 超时检查（`TimeOutBroadcastCheckTask`），超时未收齐 ACK 则重新 re-pending；每 10 次超时触发一次 `ConsistencyCheckTask` 全量对齐。

### re-pending：回到 PENDING 重新来过

下列任意一种情况都会让协调者回到 `PENDING`、用新的 seq 重新走一轮分片广播（旧 seq 的 ACK 全部作废）：

```mermaid
stateDiagram-v2
    direction TB
    PENDING --> SHARDING: 全员 PENDING_DONE
    SHARDING --> FINISH_SHARDING: 全员 SHARDING_DONE
    FINISH_SHARDING --> RUNNING: cron
    RUNNING --> FINISH_RUNNING_STARTED: 全员 RUNNING_STARTED
    FINISH_RUNNING_STARTED --> FINISH_RUNNING_WORK_DONE: 全员 RUNNING_WORK_DONE

    PENDING --> PENDING: 30s 超时未收齐 ACK
    SHARDING --> PENDING: 30s 超时 / 成员变更
    RUNNING --> PENDING: 30s 超时 / 成员变更
    FINISH_RUNNING_STARTED --> PENDING: 成员变更 (DecideTask)

    PENDING --> SKIP_TIME_OUT_CHECK: 收到 WORKING (作业未完成)
    SKIP_TIME_OUT_CHECK --> PENDING: WaitWorkDoneTask 作业完成
```

| 触发场景 | 来源 | 说明 |
| --- | --- | --- |
| 30s 超时 | `TimeOutBroadcastCheckTask` | PENDING/SHARDING/RUNNING 任一阶段未在 30s 内收齐期望 ACK → re-pending |
| 成员变更 | `NewAddParticipantTask` / `ParticipantExitTask` → `DecideTask` | 参与者加入或退出，分片归属需要重新计算 |
| 作业未完成 | `AccessParticipantAckTask` 收到 `WORKING` → `SKIP_TIME_OUT_CHECK` | RUNNING 期间成员变更，仍在跑的参与者回 `WORKING`，先等其完成再 re-pending |
| seq 落后 | `AccessParticipantAckTask` 收到 `LOW_SEQ` | 参与者 seq 高于协调者，协调者 `casBroadcastSeq` 拉高后再 re-pending |
| 一致性兜底 | `ConsistencyCheckTask` → `DecideTask` | ZK 重连 / 每 10 次超时，全量对齐在线参与者后视情况 re-pending |

`PENDING → SKIP_TIME_OUT_CHECK → PENDING` 这条子流程就是下一节「成员变更打断」要展开的"丢 FINISH 但最终一致"路径。

### 成员变更打断与「FINISH 丢失」

`RUNNING` 阶段（`FINISH_RUNNING_STARTED`，参与者正在执行作业）若发生参与者加入/退出，`DecideTask` 会判定需要重新分片并 re-pending。此时参与者状态会分裂：

- 已完成作业的参与者收到新 `PENDING` → 回 `PENDING_DONE`
- 仍在执行作业的参与者 → 回 `WORKING`，协调者进入 `SKIP_TIME_OUT_CHECK` 并启动 `WaitWorkDoneTask` 等待其完成

当还在跑的参与者陆续完成、上报 `RUNNING_WORK_DONE` 后，`WaitWorkDoneTask` 发起下一轮 re-pending。**这一轮被打断的旧作业不会再进入 `FINISH_RUNNING_WORK_DONE`**——即旧 `jobId` 的 `done()/recoup()/fail()` 不会被调用，成为孤儿 jobId。

**但这不影响最终一致性**：

1. 新一轮的 `shardingBroadcast` 会把全部 `shardingNum` 个分片**整体重新分配**给当前在线参与者（含新成员）；
2. 新一轮的 `runningBroadcast` 用新 `jobId` 重新执行全部分片（含旧轮次已完成和失败的）；
3. 新一轮最终会正常走到 `FINISH_RUNNING_WORK_DONE`，调用 `done(新jobId)` / `recoup(新jobId)` 覆盖所有分片。

因此旧轮次的 FINISH 被丢弃是安全的——分片数据不会丢，只是被重做一次。

**对作业实现的约束**：

- 作业应能容忍重复执行（框架本不保证幂等，`recoup` 文档亦如此声明）；
- `BalanceJob` 实现需容忍「`prepare(id)` 之后不一定有对应的 `done(id)/fail(id)`」——被成员变更打断的轮次会成为孤儿 jobId，由新一轮覆盖。

## 配置项（`BalanceServerConfiguration`）

| 字段 | 说明 |
| --- | --- |
| `shardingNum` | 总分片数；`-1` 表示按参与者数量自动分片；`0` 无效。 |
| `balanceId` / `balanceName` | 平衡任务全局唯一标识。 |
| `coordinatorId` / `participantId` | 通常用 host 或 ip。 |
| `waitDoneLimit` | `WaitWorkDoneTask` 等待完成次数（×30s）。 |
| `participantFailLimit` | 达到此值，参与者自动退出（默认 2）。 |
| `recoup` | 补偿策略（默认 `Recoup.ALL`）。 |

## License

本项目仅供学习参考。
