# 刀光剑影 · Swordlight

一个轻量的 Forge Mod，为 Minecraft **原版武器** 添加了**突刺、斩击、竖劈**三种粒子刀光效果。


|               |                            |
| ------------- | -------------------------- |
| **Minecraft** | 1.20.1                     |
| **Forge**     | 47.x（开发环境：47.4.20）         |
| **Mod ID**    | `swordlight`               |
| **版本**        | 1.0.0                      |
| **许可证**       | [MIT](LICENSE)             |
| **作者**        | Zuan_shi_zhuan (RhineIris) |


## 功能

### 剑类刀光（满攻击指示器命中时）


| 攻击方式     | 触发条件                |
| -------- | ------------------- |
| **突刺粒子** | 满攻击指示器 + 疾跑命中       |
| **斩击粒子** | 满攻击指示器 + 普通地面命中     |
| **竖劈粒子** | 满攻击指示器 + 跳劈（空中下落攻击） |


支持原版剑：**木 / 石 / 铁 / 金 / 钻石 / 下界合金**，各材质有独立粒子配色；附魔武器会有额外光效点缀（如钻石剑 `glow`）。

### 斧头

任意原版斧命中敌人时，在目标胸部位置生成红石块碎片与红石粉粒子。

> 本 Mod 仅添加视觉效果，**不修改**原版伤害与攻击机制。

## 安装

1. 安装 [Minecraft Forge 1.20.1](https://files.minecraftforge.net/)（47.x）。
2. 将编译得到的 `swordlight-1.0.0.jar` 放入对应目录（见下表）。
3. 启动游戏，在 Mod 列表中确认 **刀光剑影 / Swordlight** 已加载。

### 客户端 / 服务端（可二选一，也可同时装）


| 安装方式     | 放置位置                  | 谁能看到刀光               | 配置建议                                       |
| -------- | --------------------- | -------------------- | ------------------------------------------ |
| **仅服务端** | 专用服 `mods/`           | **所有玩家**（无需客户端装 Mod） | `runOnServer=true`，`runOnClient=false`（默认） |
| **仅客户端** | 玩家 `.minecraft/mods/` | **仅你自己**             | `runOnServer=false`，`runOnClient=true`     |
| **双方都装** | 两边 `mods/`            | 所有玩家（服务端权威）          | 保持默认；单人游戏不会重复播放                            |


连接校验已设为 `IGNORE_ALL_VERSION`：**不强制**客户端与服务端 Mod 列表一致。

## 从源码构建

```bash
./gradlew build
```

产物位于 `build/libs/`。

## 自定义配置

首次运行后生成 `config/swordlight-common.toml`：


| 配置项                  | 说明                                 |
| -------------------- | ---------------------------------- |
| `runOnServer`        | 服务端生成粒子（默认 `true`）                 |
| `runOnClient`        | 客户端本地粒子，仅无 Mod 服务端联机时开（默认 `false`） |
| `enableBladeLight`   | 是否启用剑类刀光                           |
| `enableAxeBlood`     | 是否启用斧血液粒子                          |
| `requireFullCharge`  | 是否仅在满攻击指示器时触发刀光                          |
| `useItemTags`        | 是否读取物品标签扩展武器                       |
| `particleDensity`    | 粒子数量倍率（0.25 ~ 2.0）                 |
| `tagFallbackPalette` | 仅通过标签加入的武器使用的配色（如 `IRON`）          |


## 数据包 / 整合包适配

将 Mod 武器加入标签即可：

- `swordlight:blade_weapons` — 获得刀光（配色用 `tagFallbackPalette`）
- `swordlight:axe_blood_weapons` — 获得斧血液效果

示例（将你的剑加入刀光标签）：

```json
{
  "values": [
    "yourmod:ruby_sword"
  ]
}
```

路径：`data/swordlight/tags/items/blade_weapons.json`（`replace: false` 合并即可）。

## 其他 Mod 开发者 API

在依赖本 Mod 后，于公共设置阶段注册配色或监听事件。

### 注册自定义刀光配色

```java
import com.rhineiris.swordlight.api.CustomBladePalette;
import com.rhineiris.swordlight.api.SwordlightApi;

// 五层 RGB + 可选鲜艳度、是否弧上交替变色
BladePalette ruby = new CustomBladePalette(
        0.9f, 0.1f, 0.2f,  // core
        1.0f, 0.3f, 0.4f,  // edge
        1.0f, 0.6f, 0.7f,  // ember
        0.4f, 0.05f, 0.1f, // blurTrail
        0.7f, 0.15f, 0.25f,// blurHot
        1.12f, true);      // vibrancy, cyclesAccent

SwordlightApi.registerBladePalette(new ResourceLocation("yourmod", "ruby_sword"), ruby);
```

### 监听刀光事件（取消或追加粒子）

```java
@SubscribeEvent
public static void onBladePre(BladeEffectEvent.Pre event) {
    // event.getContext(): 玩家、目标、武器、配色、THRUST/SWEEP/SMASH
    // event.setCanceled(true); // 取消默认刀光
}

@SubscribeEvent
public static void onBladePost(BladeEffectEvent.Post event) {
    // 在默认刀光之后追加自己的粒子
}
```

公开 API 包：`com.rhineiris.swordlight.api`（`SwordlightApi`、`BladePalette`、`BladeAttackType`、`BladeEffectEvent`）。  
  
#注明：*部分代码在开发中借助 AI 助手完成，并由作者审阅后发布。*

## 许可证

本项目采用 MIT 许可证，详见 [LICENSE](LICENSE)。
