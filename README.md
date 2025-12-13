# ZebrasToggleSneak-Fabric

This mod replicates the behavior of [**Zebra's Toggle Sneak**](https://github.com/BlueAnanas/ZebrasToggleSneak) in a Fabric environment.
(Fly-Boost is ommitted.)

**The vanilla sneak/sprint toggle functionality is disabled.**

This mod requires a [Fabric](https://fabricmc.net/), [Fabric-API](https://modrinth.com/mod/fabric-api/versions), [Cloth Config API](https://modrinth.com/mod/cloth-config).

## Features

- Enhanced sneak/sprint toggle behavior, closely matching **Zebra's Toggle Sneak**
- Toggle sneak/sprint on or off using configurable keybindings
- Holding the key will **not** trigger toggling
  - The hold detection threshold can be adjusted via the config
- Customizable HUD display position
  (`left / center / right`, `top / center / bottom`)
- Multiple toggle state display modes:(`Color-coded`, `Text only`, `no display`)
- In-game configuration screen

## Build Instructions

Clone this repository on a machine with JDK installed and debug it using IntelliJ IDEA.

Alternatively, run `gradlew` (or `./gradlew` on non-Windows systems) in the root directory of the repository.

## Development Environment (2025.12.13)

- Windows 11
- IntelliJ IDEA 2025.3
- Minecraft Development 2025.3-1.8.10
- JDK Eclipse Temurin 21.04

==================

# ZebrasToggleSneak-Fabric

Fabric環境で[**Zebra's Toggle Sneak**](https://github.com/BlueAnanas/ZebrasToggleSneak) の挙動を再現するModです。
(Fly-Boost機能は実装していません。)

**バニラのスニーク/スプリントのトグル機能が無効化されます。**

動作には[Fabric](https://fabricmc.net/)、 [Fabric-API](https://modrinth.com/mod/fabric-api/versions)、 [Cloth Config API](https://modrinth.com/mod/cloth-config) が必要です。

## 機能
- スニーク/スプリントのトグル機能の改善(Zebra's Toggle Sneakに近い挙動)
- キーバインドによるトグル機能の有効化/無効化
- 長押し時はトグルしない
  - Config画面で判定の調節が可能
- 表示位置の設定(`left / center / right`, `top / center / bottom`)
- トグル状態の表示方法(`Color-coded`、`Text only`、`no display`)
- Config画面の実装

## ビルド方法
JDKがインストールされたマシンにこのリポジトリをクローンし、IntelliJ IDEAでデバッグしてください。

またはリポジトリのルートディレクトリでgradlew(Windows以外では./gradlew)を実行してください。

## 開発環境 (2025.12.13)

- Windows11
- IntelliJ IDEA 2025.3
- Minecraft Development 2025.3-1.8.10
- JDK Eclipse Temurin 21.04


