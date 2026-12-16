# 功能导览

## 谁痛苦，谁改变

Clash Meta for Android（原版）功能完整，但首页信息较少，入口都堆在列表里。琉璃 Clash Pro 在保留规则、代理组、订阅、日志这些核心能力的同时，把常用状态直接放到了首页。

## 液态玻璃底栏

首页底部是浮动的液态玻璃胶囊，包含「代理 / 日志 / 设置 / 关于」四个入口。它基于 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) 的 `LiquidBottomTabs`：

- 每次绘制时实时采样下方页面内容；
- 切换页面、滚动列表时，折射和模糊内容跟着变化；
- 支持按下放大、弹簧回弹与高光效果。

## miuix 风格首页

首页使用真实的 [miuix](https://github.com/compose-miuix-ui/miuix) 组件（`MiuixTheme`、`Card`、`Icon`、`Text`）：

**状态大卡片**：显示「工作中 / 已停止」、当前模式标签、版本号和右下角大号对勾图标。点击后展开原来的启动/配置操作卡，统计卡和下方内容会带动画顺势下移；收起时上移。

**双统计卡**：左侧订阅数量，右侧多个订阅中最新的更新时间。

**当前配置信息卡**：当前配置、代理模式、已用流量 / 总量、到期时间、更新间隔。

## 内置壁纸

一张竖版壁纸覆盖首页、代理、日志、设置以及全部二级菜单（关于页除外），使用 `CENTER_CROP` 等比铺满：不拉伸，不留黑边。深色主题会在壁纸和页面之间加一层半透明蒙层，保证白色文字可读。底栏的实时折射采样也会带上壁纸。

## 渐变关于页

关于页保留了 Clash Wiki、Clash Meta Core、Clash Meta for Android 三条链接，并加入「琉璃 Clash Pro 作者·忆星河」与 GitHub 入口。背景移植自 miuix 官方 OS3 着色器，紫蓝粉渐变随时间缓慢流动。

## 与上游的关系

- 基于 [Clash Meta for Android](https://github.com/MetaCubeX/ClashMetaForAndroid) v2.11.38。
- 内核：[Clash.Meta](https://github.com/MetaCubeX/Clash.Meta)。
- 许可：GPL-3.0，与上游一致。
- 琉璃 Clash Pro 是社区二次创作项目，与 MetaCubeX 无关。
