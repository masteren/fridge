# AI Fridge — Android

**[日本語](#日本語) · [English](#english) · [中文](#中文)**

---

## 日本語

[食材・レシピ管理アプリ（ai-food-smallapp）](https://github.com/masteren/ai-food-smallapp)の Android 版クライアントです。Web 版と同じサーバー（<https://fridge.masteren.cloud/>）の JSON API を使い、ログインして、写真からの食材認識と在庫の確認・登録をスマホで行えます（デモ画面あり）。

- **言語・UI**：Kotlin / Jetpack Compose（Material 3、Navigation Compose）
- **構成**：MVVM（`ui/` 画面、`viewmodel/`、`repository/`、`network/`、`model/`）
- **通信**：Retrofit + Gson。接続先は `config/AppConfig.kt` の `BASE_URL`
- **動作環境**：Android 8.0（API 26）以上

Android Studio でプロジェクトを開き、実機またはエミュレーターで実行します。

## English

The Android client for the [ingredient & recipe manager (ai-food-smallapp)](https://github.com/masteren/ai-food-smallapp). It uses the same server's JSON API as the web version (<https://fridge.masteren.cloud/>), so after logging in you can recognize ingredients from photos and check and save your pantry on your phone (a demo screen is included).

- **Language / UI**: Kotlin / Jetpack Compose (Material 3, Navigation Compose)
- **Architecture**: MVVM (`ui/` screens, `viewmodel/`, `repository/`, `network/`, `model/`)
- **Networking**: Retrofit + Gson; the server is set by `BASE_URL` in `config/AppConfig.kt`
- **Requirements**: Android 8.0 (API 26) or later

Open the project in Android Studio and run it on a device or emulator.

## 中文

[食材・菜谱管理应用（ai-food-smallapp）](https://github.com/masteren/ai-food-smallapp)的 Android 客户端。和 Web 版使用同一台服务器（<https://fridge.masteren.cloud/>）的 JSON API，登录后可以在手机上拍照识别食材、查看和保存库存（另有演示页面）。

- **语言・UI**：Kotlin / Jetpack Compose（Material 3、Navigation Compose）
- **结构**：MVVM（`ui/` 页面、`viewmodel/`、`repository/`、`network/`、`model/`）
- **网络**：Retrofit + Gson，服务器地址在 `config/AppConfig.kt` 的 `BASE_URL`
- **运行环境**：Android 8.0（API 26）以上

用 Android Studio 打开项目，在真机或模拟器上运行。
