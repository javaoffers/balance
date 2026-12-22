# Balance

> Distribute massive amounts of data evenly across the memory of every server in a cluster, for fast construction or retrieval. Data may come from a DB; a coordinator shards it and broadcasts the result to participants for execution.

[中文文档](./README_zh.md)

Balance is a **distributed data sharding and load-balancing framework** built on Zookeeper. Through a `Coordinator / Participant` role model and a **two-stage broadcast** mechanism, it spreads large volumes of data (e.g. cache warm-up data) evenly across cluster nodes in memory while guaranteeing sharding consistency across the cluster. On top of this it provides a distributed **job scheduling** layer.

## Key Features

- **Even sharding** — the coordinator computes the shards and spreads massive data evenly across every server's memory.
- **Two-stage broadcast** — a `pending → sharding → running` pipeline with ACK ensures cluster-wide sharding consistency.
- **Automatic role election** — every node first competes to become Coordinator on startup; the losers fall back to Participant. No external master assignment needed.
- **Failure detection & compensation** — timeout checks, faildown snapshots, automatic eviction of bad participants, and a `recoup` pass for failed jobs.
- **Consistency checking** — a background `ConsistencyCheckTask` continuously inspects cluster state and auto-recovers after reconnect.
- **Zookeeper-backed** — built on Curator; node watches + ephemeral nodes express liveness.
- **Extensible SPI** — coordinator, participant, and sharding strategy are all interfaces you can implement and swap.

## Modules

| Module | Description |
| --- | --- |
| `spi` | Core service interfaces: `BalanceServer`, `Coordinator`, `Participant`, `Partition`, `Balance` strategy and listeners. |
| `core` | Abstract implementation `AbstractBalanceServer` — role election, namespace management, broadcast task scheduling (`task/coordinator`, `task/participant`), consistency checks. |
| `support/zookeeper` | Curator-based (modern ZK) `BalanceServer`: `ZookeeperBalanceServer` / `ZookeeperBalanceCoordinator` / `ZookeeperBalanceParticipant`. |
| `support/zookeeper-34` | Compatibility implementation for Zookeeper 3.4.x. |
| `job` | Job scheduling layer: `BalanceJob` interface, `JobManager`, Cron scheduling, shard execution and compensation. |
| `sample` | Usage examples: server startup, job scheduling, Cron, etc. |

## Architecture

```
                ┌──────────────────────────────────────┐
                │           Coordinator (master)        │
                │   elected · watches participants      │
                │   pendingBroadcast → shardingBroadcast│
                │          → runningBroadcast           │
                └───────────────┬──────────────────────┘
                                │ broadcast shard result (writes coordinator node)
               ┌────────────────┼────────────────┐
               ▼                ▼                ▼
        ┌──────────┐      ┌──────────┐      ┌──────────┐
        │Participant│     │Participant│     │Participant│
        │ run shards │     │ run shards │     │ run shards │
        │  ACK reply │     │  ACK reply │     │  ACK reply │
        └──────────┘      └──────────┘      └──────────┘
```

**Zookeeper namespace layout:**

```
/balance-server/
└── {balanceId}/                 # global namespace for one balance task
    ├── coordinator              # ephemeral node identifying the current Coordinator
    ├── participants/            # participant directory
    │   └── {participantId}      # ephemeral node for a live Participant, carries meta info
    └── faildowns/               # failed-node snapshots, used for compensation
```

## Quick Start

### 1. Requirements

- JDK 1.8+
- Maven 3.x
- Zookeeper (`localhost:2181` for the samples)

### 2. Build

```bash
mvn clean install -DskipTests
```

### 3. Start a Balance cluster

`ZookeeperBalanceServerSample` starts 3 nodes; the framework elects one Coordinator automatically:

```java
CuratorFramework curatorFramework = CuratorFrameworkFactory.newClient(
        "localhost:2181", new ExponentialBackoffRetry(1000, 3));
curatorFramework.start();

String id = UUID.randomUUID().toString();
ZookeeperBalanceServer server = new ZookeeperBalanceServer(
        "MyBalanceService",      // balanceName / balanceId
        curatorFramework,
        20,                       // shardingNum; -1 = auto by participant count
        id,                       // coordinatorId / participantId
        new ZookeeperBalanceCoordinator(),
        new ZookeeperBalanceParticipant());
server.start();
```

### 4. Run a distributed job

Implement `BalanceJob` and schedule it with `JobManager`:

```java
ZookeeperBalanceServer server = /* as above */;
JobManager jobManager = new JobManager(server, new MyBalanceJob());
jobManager.fire();   // internally calls server.start()
```

`BalanceJob` lifecycle:

```java
public class MyBalanceJob implements BalanceJob {
    // Called only on master (Coordinator), before sharding completes
    public void prepare(String id, int shardingCount) { }

    // Each participant runs its own shard numbers
    public JobStatue job(String id, List<Integer> shardingNum) {
        // ... handle the shard data owned by this node
        return JobStatue.SUCCESS;
    }

    // Compensation after a failure (NOT idempotent; runs at most once)
    public JobStatue recoup(String id, List<Integer> shardingNum) {
        return JobStatue.SUCCESS;
    }

    // All shards done (master only)
    public void done(String id) { }

    // Final callback when compensation also fails
    public void fail(String id, Map<Integer, String> failShardingNum) { }
}
```

More examples in the `sample` module:

- `ZookeeperBalanceServerSample` — cluster startup and role election
- `ZookeeperBalanceJobSample` — distributed job scheduling
- `CronJobManagerSample` / `CronSample` — Cron scheduling
- `PrintJobSample` / `HelloJob` — simple job implementations

## Key Interfaces

| Interface | Responsibility |
| --- | --- |
| `BalanceServer<T>` | Storage abstraction: create/delete coordinator & participants, sync meta, register listeners. |
| `Coordinator` | Runs `pendingBroadcast` / `shardingBroadcast` / `runningBroadcast`; broadcasts shard results. |
| `Participant<T>` | Receives broadcasts via `accept(Broadcast)`, returns a `Command` status. |
| `Partition` | Shard abstraction: `partitionId` + `owner`. |
| `Balance` / `ConsistentBalance` | Sharding strategies. |
| `BalanceJob` | Job lifecycle: `prepare → job → recoup → done/fail`. |

## Configuration (`BalanceServerConfiguration`)

| Field | Description |
| --- | --- |
| `shardingNum` | Total shard count; `-1` = auto by participant count; `0` = invalid. |
| `balanceId` / `balanceName` | Globally unique identifier for the balance task. |
| `coordinatorId` / `participantId` | Usually host or ip. |
| `waitDoneLimit` | Wait-completion count for `WaitWorkDoneTask` (×30s). |
| `participantFailLimit` | Threshold at which a participant auto-exits (default 2). |
| `recoup` | Compensation strategy (default `Recoup.ALL`). |

## License

For learning and reference purposes only.
