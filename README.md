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

## Cron Scheduling

Cron-based scheduling is built on [Quartz](https://www.quartz-scheduler.org/) cron expressions. Two classes compose the API:

- `CronJobManager` — wraps one `BalanceJob` together with a cron expression.
- `CronJobSchedule` — the unified scheduler entry point; registers multiple `CronJobManager`s, starts them together, and supports runtime re-scheduling.

```java
ZookeeperBalanceServer server = /* as above */;

// Wrap the job with a cron expression (every minute)
CronJobManager cronJobManager =
        new CronJobManager(server, new MyBalanceJob(), "0 0/1 * * * ?");

// Register one or more managers and start
CronJobSchedule cronJobSchedule = new CronJobSchedule();
cronJobSchedule.addCronJobManager(cronJobManager);
cronJobSchedule.start();   // starts the Quartz scheduler and fires server.start()
```

**Dynamically rescheduling** at runtime — swap the expression of a registered job without restarting:

```java
cronJobSchedule.reset(balanceJob, balanceName, "0 0/5 * * * ?");
```

> Only the Coordinator (master) actually fires the balance job on each cron tick; Participants just stand by for the broadcast. The Quartz scheduler runs locally on every node, but the sharding broadcast is driven by the elected master.

### Cron expression format (Quartz)

Quartz cron has **6 or 7 fields** separated by whitespace — more granular than Unix cron because it includes seconds:

| Position | Field | Range | Allowed special chars |
| --- | --- | --- | --- |
| 1 | Seconds | `0-59` | `, - * /` |
| 2 | Minutes | `0-59` | `, - * /` |
| 3 | Hours | `0-23` | `, - * /` |
| 4 | Day-of-month | `1-31` | `, - * ? / L W` |
| 5 | Month | `1-12` or `JAN-DEC` | `, - * /` |
| 6 | Day-of-week | `1-7` or `SUN-SAT` | `, - * ? / L #` |
| 7 | Year (optional) | empty or `1970-2099` | `, - * /` |

Special characters:

| Char | Meaning |
| --- | --- |
| `*` | Any value (every unit in that field). |
| `?` | "No specific value" — used only in day-of-month **or** day-of-week; the other must be `*` or a value. |
| `,` | List of values, e.g. `MON,WED,FRI`. |
| `-` | Range, e.g. `9-18`. |
| `/` | Increments: `start/increment`, e.g. `0/15` = every 15 starting at 0. |
| `L` | Last — last day of month, or last weekday (`6L` = last Friday). |
| `W` | Nearest weekday to a given day, e.g. `15W`. |
| `#` | Nth weekday of month, e.g. `6#3` = 3rd Friday. |

### Common examples

| Expression | Meaning |
| --- | --- |
| `0 0/1 * * * ?` | Every minute |
| `0 0/5 * * * ?` | Every 5 minutes |
| `0 0 * * * ?` | Every hour on the hour |
| `0 0 12 * * ?` | Every day at 12:00 |
| `0 0 9-18 * * ?` | Every hour from 9:00 to 18:00 |
| `0 0 0 ? * MON` | Every Monday at 00:00 |
| `0 0 12 ? * SUN` | Every Sunday at 12:00 |
| `0 30 10 L * ?` | 10:30 on the last day of every month |
| `0 0 12 ? * 6#3` | 12:00 on the 3rd Friday of every month |

> **Note:** Quartz requires that day-of-month and day-of-week are not both set — one of them must be `?`. This is the most common source of `java.text.ParseException` when writing expressions.

## Key Interfaces

| Interface | Responsibility |
| --- | --- |
| `BalanceServer<T>` | Storage abstraction: create/delete coordinator & participants, sync meta, register listeners. |
| `Coordinator` | Runs `pendingBroadcast` / `shardingBroadcast` / `runningBroadcast`; broadcasts shard results. |
| `Participant<T>` | Receives broadcasts via `accept(Broadcast)`, returns a `Command` status. |
| `Partition` | Shard abstraction: `partitionId` + `owner`. |
| `Balance` / `ConsistentBalance` | Sharding strategies. |
| `BalanceJob` | Job lifecycle: `prepare → job → recoup → done/fail`. |

## State Machine & Consistency

### Coordinator state transitions

The coordinator records its current state in `lastBroadcastCommand`. All transitions are driven by tasks executed serially by a single-thread `workExecutor`, avoiding concurrency issues. One normal scheduling round goes through:

```mermaid
stateDiagram-v2
    [*] --> NODE
    NODE --> PENDING: pendingBroadcast
    PENDING --> SHARDING: all PENDING_DONE
    SHARDING --> FINISH_SHARDING: all SHARDING_DONE
    FINISH_SHARDING --> RUNNING: cron fires
    RUNNING --> FINISH_RUNNING_STARTED: all RUNNING_STARTED
    FINISH_RUNNING_STARTED --> FINISH_RUNNING_WORK_DONE: all RUNNING_WORK_DONE
    FINISH_RUNNING_WORK_DONE --> RUNNING: cron fires next round
    RUNNING --> FAIL_RUNNING_WORK_DONE: all participants gone
    FINISH_RUNNING_STARTED --> FAIL_RUNNING_WORK_DONE: all participants gone
```

| State | Meaning | Expected participant ACK | After all ACK |
| --- | --- | --- | --- |
| `PENDING` | Pre-shard; tell participants to stop | `PENDING_DONE` | → `SHARDING` |
| `SHARDING` | Deliver shard result | `SHARDING_DONE` | → `FINISH_SHARDING` |
| `FINISH_SHARDING` | Sharding done, await cron | — | → `RUNNING` |
| `RUNNING` | Tell participants to start | `RUNNING_STARTED` | → `FINISH_RUNNING_STARTED` |
| `FINISH_RUNNING_STARTED` | Participants executing jobs | `RUNNING_WORK_DONE` | → `FINISH_RUNNING_WORK_DONE` (calls `done`/`recoup`) |
| `FINISH_RUNNING_WORK_DONE` | Round complete | — | await next cron |
| `FAIL_RUNNING_WORK_DONE` | Round failed | — | calls `fail` |

Every broadcast stage attaches a 30s timeout check (`TimeOutBroadcastCheckTask`); if ACKs are not collected in time it re-pends. Every 10th timeout triggers a `ConsistencyCheckTask` that re-aligns the whole cluster.

### re-pending: going back to PENDING and starting over

Any of the following sends the coordinator back to `PENDING` and re-runs the sharding broadcast with a new seq (all ACKs for the old seq are discarded):

```mermaid
stateDiagram-v2
    direction TB
    PENDING --> SHARDING: all PENDING_DONE
    SHARDING --> FINISH_SHARDING: all SHARDING_DONE
    FINISH_SHARDING --> RUNNING: cron
    RUNNING --> FINISH_RUNNING_STARTED: all RUNNING_STARTED
    FINISH_RUNNING_STARTED --> FINISH_RUNNING_WORK_DONE: all RUNNING_WORK_DONE

    PENDING --> PENDING: 30s timeout, ACKs not collected
    SHARDING --> PENDING: 30s timeout / membership change
    RUNNING --> PENDING: 30s timeout / membership change
    FINISH_RUNNING_STARTED --> PENDING: membership change (DecideTask)

    PENDING --> SKIP_TIME_OUT_CHECK: receives WORKING (job unfinished)
    SKIP_TIME_OUT_CHECK --> PENDING: WaitWorkDoneTask jobs done
```

| Trigger | Source | Notes |
| --- | --- | --- |
| 30s timeout | `TimeOutBroadcastCheckTask` | Any of PENDING/SHARDING/RUNNING not collecting expected ACKs in 30s → re-pending |
| Membership change | `NewAddParticipantTask` / `ParticipantExitTask` → `DecideTask` | A participant joined or left; shard ownership must be recomputed |
| Job unfinished | `AccessParticipantAckTask` receives `WORKING` → `SKIP_TIME_OUT_CHECK` | Membership change during RUNNING; still-running participants reply `WORKING`, wait for them to finish, then re-pending |
| seq behind | `AccessParticipantAckTask` receives `LOW_SEQ` | A participant's seq is higher than the coordinator's; coordinator `casBroadcastSeq` raises it, then re-pending |
| Consistency fallback | `ConsistencyCheckTask` → `DecideTask` | ZK reconnect / every 10th timeout; re-aligns online participants and re-pends if needed |

The `PENDING → SKIP_TIME_OUT_CHECK → PENDING` sub-flow is the "lost FINISH but eventually consistent" path expanded in the next section.

### Membership-change interruption & "lost FINISH"

If participants join/leave during the `RUNNING` phase (`FINISH_RUNNING_STARTED`, jobs executing), `DecideTask` decides re-sharding is needed and re-pends. Participant states then split:

- Participants whose job already finished receive the new `PENDING` → reply `PENDING_DONE`
- Participants still executing → reply `WORKING`; the coordinator enters `SKIP_TIME_OUT_CHECK` and starts `WaitWorkDoneTask` to wait for them

As the still-running participants finish and report `RUNNING_WORK_DONE`, `WaitWorkDoneTask` kicks off the next re-pending. **The interrupted old round never reaches `FINISH_RUNNING_WORK_DONE`** — i.e. `done()/recoup()/fail()` for the old `jobId` are not called; it becomes an orphan jobId.

**But this does not break eventual consistency**:

1. The new round's `shardingBroadcast` redistributes **all** `shardingNum` shards across the current online participants (including the new member);
2. The new round's `runningBroadcast` re-executes all shards under a new `jobId` (including ones the old round already finished or failed);
3. The new round eventually reaches `FINISH_RUNNING_WORK_DONE` and calls `done(newId)` / `recoup(newId)`, covering every shard.

So dropping the old round's FINISH is safe — no shard data is lost, it is simply re-executed once.

**Constraints on your job implementation**:

- The job must tolerate re-execution (the framework does not guarantee idempotency, as the `recoup` docs state);
- `BalanceJob` implementations must tolerate "`prepare(id)` is not always paired with a `done(id)/fail(id)`" — a round interrupted by a membership change becomes an orphan jobId, covered by the new round.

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
