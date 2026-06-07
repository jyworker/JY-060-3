# 4v4 团队对战模式接口契约文档

## 概述

本文档定义了 4v4 团队对战模式下，`matchingsystem` (匹配系统) 与 `backend` (游戏后端) 之间的接口契约。

---

## 一、MatchingSystem 侧接口

### 1.1 添加玩家到匹配池

**接口地址**: `POST /player/add/`

**请求方式**: `application/x-www-form-urlencoded`

**请求参数**:

| 参数名       | 类型   | 必填 | 默认值 | 说明                                       |
|--------------|--------|------|--------|--------------------------------------------|
| user_id      | int    | 是   | -      | 用户ID                                     |
| rating       | int    | 是   | -      | 用户积分(MMR)                              |
| difficulty   | string | 是   | -      | 游戏难度: `normal` / `hard`                |
| game_mode    | string | 否   | `1v1`  | 游戏模式: `1v1` / `4v4`                    |

**响应示例**:
```
add Player success
```

---

### 1.2 从匹配池移除玩家

**接口地址**: `POST /player/remove/`

**请求方式**: `application/x-www-form-urlencoded`

**请求参数**:

| 参数名  | 类型 | 必填 | 说明   |
|---------|------|------|--------|
| user_id | int  | 是   | 用户ID |

**响应示例**:
```
remove Player success
```

---

## 二、Backend 侧接口

### 2.1 启动游戏 (匹配系统回调)

**接口地址**: `POST /api/pkmatch/start/game/`

**请求方式**: `application/x-www-form-urlencoded`

**说明**: 匹配系统在匹配成功后回调此接口通知后端启动游戏。

---

#### 模式 A: 1v1 对战

**请求参数**:

| 参数名     | 类型   | 必填 | 说明                   |
|------------|--------|------|------------------------|
| a_id       | int    | 是   | A方玩家ID              |
| b_id       | int    | 是   | B方玩家ID              |
| difficulty | string | 是   | 难度: normal / hard    |
| game_mode  | string | 是   | 固定值: `1v1`          |

**请求示例**:
```
a_id=1&b_id=2&difficulty=normal&game_mode=1v1
```

---

#### 模式 B: 4v4 团队对战

**请求参数**:

| 参数名              | 类型   | 必填 | 说明                                                |
|---------------------|--------|------|-----------------------------------------------------|
| team_a_ids          | string | 是   | A队用户ID列表，逗号分隔，如: `1,2,3,4`              |
| team_a_ratings      | string | 是   | A队用户积分列表，逗号分隔，与ID一一对应              |
| team_b_ids          | string | 是   | B队用户ID列表，逗号分隔                              |
| team_b_ratings      | string | 是   | B队用户积分列表，逗号分隔                            |
| difficulty          | string | 是   | 难度: `normal` / `hard`                             |
| game_mode           | string | 是   | 固定值: `4v4`                                       |
| team_a_avg_rating   | int    | 是   | A队平均积分                                          |
| team_b_avg_rating   | int    | 是   | B队平均积分                                          |

**请求示例**:
```
team_a_ids=1,2,3,4&team_a_ratings=1500,1520,1480,1550
&team_b_ids=5,6,7,8&team_b_ratings=1510,1490,1530,1470
&difficulty=normal&game_mode=4v4
&team_a_avg_rating=1512&team_b_avg_rating=1500
```

---

### 2.2 WebSocket 事件协议

#### 2.2.1 客户端 → 服务端

**连接地址**: `ws://{host}/websocket/{token}`

**通用事件格式**:
```json
{
  "event": "事件名",
  "userid": 1001,
  "...": "其他参数"
}
```

**事件列表**:

| 事件名              | 主要参数说明                                       |
|---------------------|----------------------------------------------------|
| start-matching      | `difficulty`: 难度, `game_mode`: 模式(可选)        |
| stop-matching       | 无额外参数                                         |
| set_direction       | `userid`, `direction`: up/down/left/right          |
| set_x_y             | `userid`, `x`, `y`                                 |
| set_show_fireball   | `userid`, `x`, `y`, `direction`, `skillImg`, ...   |
| set_img             | `userid`, `direction`                              |
| send_to_message     | `userid`, `new_message`                            |
| set_enemy_direction | `userid`, `enemy_r`, `enemy_c`, `direction`        |
| update_bot_num      | `userid`, `num`                                    |

---

#### 2.2.2 服务端 → 客户端

**匹配成功事件 (1v1)**:
```json
{
  "event": "success_matching",
  "game_mode": "1v1",
  "left_or_right": "left",
  "opponent_userid": 1002,
  "opponent_username": "player2",
  "opponent_photo": "http://...",
  "water_wall_map": [[...]],
  "opskinId": 5,
  "opextraDamage": 10,
  "opextraHp": 100,
  "opcooling": 5
}
```

**匹配成功事件 (4v4)**:
```json
{
  "event": "success_matching",
  "game_mode": "4v4",
  "my_team_id": 1,
  "my_team_index": 0,
  "water_wall_map": [[...]],
  "team_a": [
    {
      "user_id": 1001,
      "username": "p1",
      "photo": "http://...",
      "skin_id": 5,
      "extra_damage": 10,
      "extra_hp": 100,
      "cooling": 5
    }
  ],
  "team_b": [...]
}
```

**游戏同步事件 (广播)**:
```json
{
  "event": "set_direction / set_x_y / set_show_fireball / ...",
  "userid": 1001,
  "...": "事件具体参数"
}
```

---

## 三、匹配算法说明

### 3.1 4v4 组队匹配两阶段流程

```
阶段一: 组队 (Player → Team)
  └─ 从 soloPlayers 中选取 4v4 玩家
  └─ 动态阈值: MMR_THRESHOLD_BASE(50) + waitingTime * 10
  └─ 满足条件的玩家组成 4 人小队
  └─ 计算队伍平均 MMR

阶段二: 对战匹配 (Team vs Team)
  └─ 从 waitingTeams 中匹配两支队伍
  └─ 动态阈值: MMR_THRESHOLD_BASE(50) + maxWaitTime * 20
  └─ 匹配成功后回调 backend 启动游戏
```

### 3.2 MMR 平均值约束

- 组队时: 新玩家 MMR 与队伍平均 MMR 差距 ≤ 动态阈值
- 对战时: 两支队伍的平均 MMR 差距 ≤ 动态阈值
- 动态阈值随等待时间线性增长，避免长时间匹配不到

---

## 四、ELO 团队结算算法

### 4.1 1v1 模式

```
预期胜率: E_A = 1 / (1 + 10^((R_B - R_A)/400))
积分变化: ΔR_A = K * (S_A - E_A)
其中:
  K = 32 (1v1 K系数)
  S_A = 1 (胜利) / 0 (失败)
```

### 4.2 4v4 团队模式

```
队伍平均: R_A_avg = avg(R_A1, R_A2, R_A3, R_A4)
预期胜率: E_A = 1 / (1 + 10^((R_B_avg - R_A_avg)/400))
基础变化: ΔR_base = K_team * (S_A - E_A)
个人系数: factor = 1 + (R_i - R_avg) / 1000
个人变化: ΔR_i = round(ΔR_base * factor)
边界限制: -50 ≤ ΔR_i ≤ +50

其中:
  K_team = 24 (团队模式 K 系数，略低于 1v1)
  S_A = 1 (队伍胜利) / 0 (队伍失败)
```

---

## 五、数据库表结构

### 5.1 team_record 表 (团队对战记录)

| 字段名            | 类型         | 说明                                       |
|-------------------|--------------|--------------------------------------------|
| id                | INT PK AI    | 主键                                       |
| game_mode         | VARCHAR(32)  | 游戏模式: 4v4, 2v2                         |
| difficulty        | VARCHAR(32)  | 难度                                       |
| team_a_user_ids   | VARCHAR(512) | A队用户ID列表,逗号分隔                     |
| team_a_usernames  | VARCHAR(512) | A队用户名列表,逗号分隔                     |
| team_a_avg_rating | INT          | A队平均积分                                |
| team_b_user_ids   | VARCHAR(512) | B队用户ID列表                              |
| team_b_usernames  | VARCHAR(512) | B队用户名列表                              |
| team_b_avg_rating | INT          | B队平均积分                                |
| loser_team_id     | INT          | 失败队伍ID: 1-A队, 2-B队, 0-未决           |
| all_user_ratings  | VARCHAR(1024)| 所有用户赛后积分                           |
| all_rating_changes| VARCHAR(1024)| 所有用户积分变化                           |
| game_time         | DATETIME     | 游戏时间                                   |

**索引**:
- `idx_game_time`: 按游戏时间查询
- `idx_game_mode`: 按游戏模式查询

### 5.2 record 表 (原有 1v1 记录表)

保持原结构不变，新增索引 `idx_game_mode` 优化查询。

---

## 六、友军伤害豁免规则

- 判定时机: 伤害应用前调用 `Game.canDamage(attackerId, targetId)`
- 豁免条件: `isTeamMode() && isSameTeam(attackerId, targetId)`
- 1v1 模式下无友军豁免逻辑
- 建议前端也做同队判定，减少无效消息传输

---

## 七、DB 迁移与回滚

### 迁移脚本
- 位置: `backend/src/main/resources/db/migration/V202506070001__add_team_record_table.sql`
- 执行: 服务启动时由 Flyway 自动执行，或手动执行

### 回滚脚本
- 位置: `backend/src/main/resources/db/migration/U202506070001__rollback_team_record_table.sql`
- 手动执行，会删除 team_record 表及相关索引

### 注意事项
1. 迁移前备份 `team_record` 表数据（如已存在）
2. 回滚会永久删除团队对战记录，请谨慎操作
3. 原 `record` 表不受影响，1v1 数据保持完整
