<p align="center">
  <img src="assets/auction-sniper.png" alt="Auction Sniper icon" width="180">
</p>

<h1 align="center">DonutSMP Auction Sniper</h1>

<p align="center">
  A client-side Fabric mod that watches the DonutSMP auction house for your target item and attempts to quick-buy the cheapest matching listing within your price limit.
</p>

<p align="center">
  <a href="https://github.com/theantoshka111/donutsmp-auction-sniper/releases/tag/v1.0.0"><img alt="View release and download v1.0.0" src="https://img.shields.io/badge/Download-v1.0.0-2ea44f?style=for-the-badge"></a>
  <a href="https://github.com/theantoshka111/donutsmp-auction-sniper/releases/tag/v1.0.0"><img alt="Installs: 180" src="https://img.shields.io/badge/installs-180-8a2be2?style=for-the-badge"></a>
  <a href="https://github.com/theantoshka111/donutsmp-auction-sniper/releases/tag/v1.0.0"><img alt="Downloads v1.0.0" src="https://img.shields.io/github/downloads/theantoshka111/donutsmp-auction-sniper/v1.0.0/total.svg?label=downloads&style=for-the-badge"></a>
  <img alt="Minecraft 1.21.4" src="https://img.shields.io/badge/Minecraft-1.21.4-62a653?style=for-the-badge">
  <a href="LICENSE"><img alt="MIT License" src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge"></a>
</p>

> [!WARNING]
> This mod automates in-game purchases and may not be allowed by DonutSMP. Check and follow the server's rules before using it. You are responsible for any consequences, including account suspension or a permanent ban.

## What it does

- Watches auction-house listings while you are connected.
- Looks for the exact target item you configure.
- Picks the cheapest matching listing at or below your maximum price.
- Uses DonutSMP's **Auction Quick Buy** feature to attempt the purchase.
- Lets you start or stop the sniper with a configurable keybind.

The mod uses the maximum price you set; it does not promise that a listing is below market value. Purchases are not guaranteed—another player, server latency, or changing listings can affect the outcome.

## How it works

1. Set a target item and maximum price in the mod's settings.
2. Make sure Auction Quick Buy is enabled on the server. The mod can remind you if it is not.
3. Open the auction house and toggle the sniper on.
4. As listings update, the mod searches for the cheapest matching item within your limit and attempts to quick-buy it.
5. Toggle it off when you are done.

## Settings

Open the settings screen with `/auctionsniper`. You can also configure the target item, maximum price, and start/stop key there.

Settings are saved to `config/auction_sniper.json`. The default configuration is:

```json
{
  "targetItem": "diamond",
  "maximumPrice": 100000,
  "dontShowQuickBuyPrompt": false
}
```

| Setting | Description |
| --- | --- |
| `targetItem` | Item to look for in the auction house. |
| `maximumPrice` | Highest listing price the sniper will consider. |
| `dontShowQuickBuyPrompt` | Set to `true` to hide the Auction Quick Buy reminder. |

Use the **Auction Sniper** keybind to start or stop monitoring. Set or change the key in Minecraft's **Options → Controls**.

## Compatibility

| Requirement | Version |
| --- | --- |
| Minecraft | 1.21.4 |
| Java | 21 or later |
| Fabric Loader | 0.16.10 or later |
| Fabric API | Required |

## Download

**[View the release, download count, and JAR for Auction Sniper v1.0.0](https://github.com/theantoshka111/donutsmp-auction-sniper/releases/tag/v1.0.0)**

![Release downloads](https://img.shields.io/github/downloads/theantoshka111/donutsmp-auction-sniper/v1.0.0/total.svg?label=downloads&style=for-the-badge)

[![Installs: 180](https://img.shields.io/badge/installs-180-8a2be2?style=for-the-badge)](https://github.com/theantoshka111/donutsmp-auction-sniper/releases/tag/v1.0.0)

The install total is manually maintained. The live GitHub badge counts release-asset downloads, not confirmed installs.

## Source

Browse the [reconstructed Java source](src/main/java/com/auctionsniper/) and [Gradle build files](build.gradle).

The Java sources were reconstructed from the v1.0.0 JAR and remapped with Yarn. They may differ from the original source in formatting and comments; the original Gradle build files were not included in the JAR, so the build configuration here was recreated from its metadata.

To build the mod, use JDK 21 or later and run `.\gradlew.bat build` on Windows or `./gradlew build` on macOS/Linux.

## Support and contributions

- [Report a bug or request a feature](https://github.com/theantoshka111/donutsmp-auction-sniper/issues/new/choose)
- Read the [contribution guide](CONTRIBUTING.md)
- See the [security policy](SECURITY.md)

Please remove credentials, session tokens, and personal information before sharing logs or configuration.

## Credits and license

The mod metadata credits **Titanitus** as the author. This project is distributed under the [MIT License](LICENSE).
