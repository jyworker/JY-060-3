# 对话记录：4v4 团队对战模式搭建

## 用户需求
> 请在现有 1v1 PK 基础上，从零搭建 4v4 团队对战模式：涉及匹配池的多人组队算法（含 MMR 平均值约束）、startGame 多人入参重构、Game 线程内的队伍判定、伤害友军豁免、团队胜负与 ELO 团队结算、记录表的多人字段拓展。请给出 matchingsystem 与 backend 双侧的接口契约、DB 迁移脚本与回滚方案。

---

## 实现方案概览

### 一、整体架构变更

| 模块 | 改动点 | 核心文件 |
|------|--------|----------|
| **MatchingSystem** | 两阶段匹配算法（组队+对战）、MMR平均值约束 | MatchingPool.java、Team.java |
| **Backend核心** | 队伍抽象、友军豁免、多人消息广播 | Team.java、Players.java |
| **Game逻辑** | 队伍判定、伤害豁免、胜负状态 | Game.java |
| **ELO结算** | 团队ELO算法、个人系数调整 | EloCalculator.java |
| **数据持久化** | team_record新表、迁移+回滚脚本 | TeamRecord.java |

---

## 二、详细实现

### 1. MatchingSystem 侧改造

#### 1.1 Player 类扩展
- 新增 `gameMode` 字段，默认值 `"1v1"`
- 兼容原有构造函数

#### 1.2 Team 类（匹配池）
- 临时队伍实体，包含玩家列表、平均MMR、等待时间
- 支持动态计算平均积分
- `checkPlayerMatchTeam()`: 玩家与队伍匹配校验

#### 1.3 MatchingPool 两阶段匹配
**阶段一：组队 (Player → Team)**
- 从 `soloPlayers` 中选取 4v4 玩家
- 动态阈值：`MMR_THRESHOLD_BASE(50) + waitingTime * 10
- 满足条件的玩家组成 4 人小队

**阶段二：对战匹配 (Team vs Team)**
- 从 `waitingTeams` 中匹配两支队伍
- 动态阈值：`MMR_THRESHOLD_BASE(50) + maxWaitTime * 20
- 匹配成功后回调 backend 启动游戏

#### 1.4 send4v4Result 参数
- 队伍ID列表：逗号分隔字符串
- 队伍积分列表：逗号分隔字符串
- 平均MMR：队伍整体实力参考

---

### 2. Backend 侧改造

#### 2.1 Team 类（游戏内）
- 队伍ID、玩家列表、平均积分、队伍颜色
- `containsUser()`: 检查用户是否在队伍中
- `calculateAvgRating()`: 动态计算平均积分

#### 2.2 Players 类重构
- 同时支持 1v1 和 4v4 两种模式
- `isTeamMode()`: 判断是否团队模式
- `getAllPlayers()`: 获取所有玩家
- `isSameTeam(userId1, userId2)`: 同队判定

#### 2.3 startGame 多人入参
**1v1 模式（兼容**：原有参数不变
**4v4 团队模式**：
- `teamAIds`, `teamBIds`: 队伍ID列表
- 初始化两支队伍，广播匹配成功消息
- 每个玩家收到完整的双方队伍信息

#### 2.4 Game 类扩展
- `isFriendlyFire(attackerId, targetId)`: 友军判定
- `canDamage(attackerId, targetId)`: 伤害可否应用
- 游戏状态管理、败北队伍ID

#### 2.5 WebSocket 多人消息转发
- `broadcastToAllExcept(senderId, resp)`: 广播给所有其他玩家
- `findPlayersByUserId(userId)`: 查找玩家所在对局
- 所有消息转发逻辑改为广播模式

---

### 3. ELO 团队结算算法

**1v1 模式：
```
预期胜率: E_A = 1 / (1 + 10^((R_B - R_A)/400))
积分变化: ΔR_A = K * (S_A - E_A), K = 32
```

4v4 团队模式：
```
队伍平均: R_A_avg = avg(R_A1..R_A4)
预期胜率: E_A = 1 / (1 + 10^((R_B_avg - R_A_avg)/400))
基础变化: ΔR_base = K_team * (S_A - E_A), K_team = 24
个人系数: factor = 1 + (R_i - R_avg) / 1000
个人变化: ΔR_i = round(ΔR_base * factor)
边界限制: -50 ≤ ΔR_i ≤ +50
```

---

### 4. 数据库设计

#### team_record 表
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | INT PK | 主键 |
| game_mode | VARCHAR(32) | 游戏模式 |
| difficulty | VARCHAR(32) | 难度 |
| team_a_user_ids | VARCHAR(512) | A队ID列表 |
| team_a_usernames | VARCHAR(512) | A队用户名 |
| team_a_avg_rating | INT | A队平均积分 |
| team_b_user_ids | VARCHAR(512) | B队ID列表 |
| team_b_usernames | VARCHAR(512) | B队用户名 |
| team_b_avg_rating | INT | B队平均积分 |
| loser_team_id | INT | 失败队伍ID |
| all_user_ratings | VARCHAR(1024) | 所有用户赛后积分 |
| all_rating_changes | VARCHAR(1024) | 所有用户积分变化 |
| game_time | DATETIME | 游戏时间 |

---

### 5. 迁移与回滚

**迁移脚本**：`V202506070001__add_team_record_table.sql`
- 创建 team_record 表
- 为 record 表增加 game_mode 索引

**回滚脚本**：`U202506070001__rollback_team_record_table.sql`
- 删除 team_record 表
- 删除新增的索引

---

## 三、接口契约

### MatchingSystem 侧接口

#### 添加玩家
```
POST /player/add/
Params: user_id, rating, difficulty, game_mode(可选,默认1v1)
```

#### 移除玩家
```
POST /player/remove/
Params: user_id
```

### Backend 侧接口

#### 启动游戏（匹配系统回调）
```
POST /api/pkmatch/start/game/

1v1模式参数: a_id, b_id, difficulty, game_mode=1v1
4v4模式参数: team_a_ids, team_a_ratings, team_b_ids, team_b_ratings,
              difficulty, game_mode=4v4, team_a_avg_rating, team_b_avg_rating
```

#### WebSocket 事件

**匹配成功(4v4**:
```json
{
  "event": "success_matching",
  "game_mode": "4v4",
  "my_team_id": 1,
  "my_team_index": 0,
  "water_wall_map": [[...]],
  "team_a": [{...}, ...],
  "team_b": [{...}, ...]
}
```

**游戏同步事件**: 广播给所有玩家，携带 userid 标识发送者

---

## 四、修改文件清单

### MatchingSystem 模块
1. `matchingsystem/service/impl/utils/Player.java` - 扩展 gameMode 字段
2. `matchingsystem/service/impl/utils/Team.java` - 新增匹配池Team类
3. `matchingsystem/service/impl/utils/MatchingPool.java` - 两阶段匹配算法
4. `matchingsystem/service/MatchingService.java` - 接口扩展
5. `matchingsystem/service/impl/MatchingServiceImpl.java` - 实现扩展
6. `matchingsystem/controller/MatchingController.java` - 支持 game_mode 参数

### Backend 模块
1. `backend/consumer/utils/Team.java` - 新增游戏内Team类
2. `backend/consumer/utils/Players.java` - 重构支持双模式
3. `backend/consumer/utils/Game.java` - 队伍判定、友军豁免
4. `backend/consumer/utils/EloCalculator.java` - 新增ELO结算工具
5. `backend/consumer/utils/GamePool.java` - 增加 getGamePlayers
6. `backend/consumer/WebSocketServer.java` - startTeamGame、广播逻辑
7. `backend/service/pkmatch/StartPkMatchService.java` - 接口扩展
8. `backend/service/impl/pkmatch/StartPkMatchServiceImpl.java` - 实现扩展
9. `backend/controller/pkmatch/StartPkMatchController.java` - 双模式解析
10. `backend/pojo/Record.java` - 扩展团队字段(非持久化)
11. `backend/pojo/TeamRecord.java` - 新增团队记录POJO
12. `backend/mapper/TeamRecordMapper.java` - 新增团队记录Mapper
13. `backend/resources/db/migration/V202506070001__add_team_record_table.sql` - 迁移脚本
14. `backend/resources/db/migration/U202506070001__rollback_team_record_table.sql` - 回滚脚本

### 文档
1. `API_CONTRACT_4v4.md` - 完整接口契约文档
