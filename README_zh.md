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

## 关键接口

| 接口 | 职责 |
| --- | --- |
| `BalanceServer<T>` | 底层存储抽象：创建/删除协调者、参与者，同步元数据，注册监听器。 |
| `Coordinator` | 协调者：执行 `pendingBroadcast` / `shardingBroadcast` / `runningBroadcast`，广播分片结果。 |
| `Participant<T>` | 参与者：接收广播 `accept(Broadcast)`，返回 `Command` 状态。 |
| `Partition` | 分片抽象：`partitionId` + `owner`。 |
| `Balance` / `ConsistentBalance` | 分片策略。 |
| `BalanceJob` | 作业生命周期：`prepare → job → recoup → done/fail`。 |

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
