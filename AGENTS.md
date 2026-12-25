# AGENTS.md

1. **禁止猜测**：结论必须有证据（读源码、看日志、实际运行、联网核实）。改完必须验证；信息不足就查证或提问，不靠直觉下判断。
2. **两次未解决先联网搜索**：同一问题改 2 次仍无效，停止盲改，先查官方文档 / issue / 社区 / 博客，再基于依据继续；仍无解则汇总已排除项与用户一起定位。

3. **Compose Desktop 原生绘制崩溃规避**：Windows 桌面端出现 `0xC0000005`、`NTSTATUS`、`java.exe` 直接退出等错误时，优先检查 Skiko、Backdrop、`drawBackdrop`、RuntimeShader 和 D3D/OpenGL 绘制路径，并查看 Windows Application Error / WER 日志。此类错误不是 Kotlin 异常，不能只看 Gradle stacktrace。
   - 悬浮液态玻璃 Dock 必须保持为应用内浮层，不能依赖系统底栏来实现；安全区 padding 应放在玻璃表面外层，避免玻璃表面扩展到系统底部区域。
   - 不要让详情页 Dock 在导航转场期间复用根 `NavHost` 的 `Backdrop`。页面进入/退出动画会同时重绘新旧页面，Backdrop 采样层可能在 Skiko 原生层触发访问冲突。
   - 若 Windows 桌面端详情页仍触发原生崩溃，先将该页面的玻璃 Dock 保留悬浮胶囊布局，但切换为半透明回退绘制（`backdrop = null`），其他平台再保留真实 `drawBackdrop` 效果。
