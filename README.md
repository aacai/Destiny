# Destiny

跨平台命理应用，包含紫微斗数、八字、七政、六爻、梅花、奇门等模块。

> 致谢：紫微斗数核心基于 [SylarLong/iztro](https://github.com/SylarLong/iztro)，感谢原作者的开源工作。

## 运行

- Android：`./gradlew :androidApp:assembleDebug`
- Desktop：`./gradlew :desktopApp:run`
- Web：`./gradlew :webApp:wasmJsBrowserDevelopmentRun`
- iOS：打开 `iosApp/` 用 Xcode 运行

## 测试

- `./gradlew :shared:jvmTest`

Web 静态部署需为 `.wasm` 配置 MIME，并带上 `Cross-Origin-Opener-Policy: same-origin`、`Cross-Origin-Embedder-Policy: require-corp`。
