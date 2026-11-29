# DonutSMP Auction Sniper

A Fabric mod that monitors the DonutSMP auction house, spots listings below your configured price threshold, and attempts to purchase them automatically.

> [!NOTE]
> The mod implementation and release `.jar` have not been added yet. This repository currently contains project documentation; the features below describe the intended behavior.

> [!WARNING]
> This mod automates in-game actions and may violate server rules. Use it only where permitted. You are responsible for any consequences, including account suspension or a permanent ban.

## Planned features

- Monitors incoming auction listings in real time
- Compares prices against a built-in item value database
- Automatically attempts to buy listings below your configured threshold
- Supports item whitelists and blacklists
- Limits spending per purchase and per day
- Logs purchase activity in chat and to a local file

## Intended operation

1. The mod watches auction listings while you are connected.
2. It compares each listing with the internal price database.
3. If the listing is below your configured threshold, the mod attempts to purchase it, subject to your spending limits.
4. Purchase activity is reported in chat and saved to a local log.

Market values and listing details may be inaccurate or change quickly. Review your settings and spending limits before enabling the mod.

## Requirements

- Minecraft Java Edition `1.20.x`
- Fabric Loader `0.15` or later
- Fabric API compatible with your Minecraft version

## Installation

No release is available yet. These steps apply once a compatible mod `.jar` is published.

1. Install [Fabric Loader](https://fabricmc.net/) for a supported Minecraft version.
2. Install the matching [Fabric API](https://modrinth.com/mod/fabric-api).
3. Download the mod `.jar` from the project's releases.
4. Place the `.jar` in your Minecraft `mods` folder.
5. Launch Minecraft with the Fabric profile and join DonutSMP.
6. Review the configuration before enabling the mod.

## Configuration

Configure the mod with `/sniper config` or edit `config/auctionsniper.json`:

```json
{
  "enabled": true,
  "threshold": 0.35,
  "max_spend_per_snipe": 50000,
  "daily_spend_cap": 500000,
  "whitelist": ["diamond sword", "elytra", "netherite ingot"],
  "blacklist": [],
  "log_snipes": true
}
```

| Option | Description |
| --- | --- |
| `enabled` | Whether the sniper is enabled. |
| `threshold` | Buy when the listing is below this fraction of the estimated market value. For example, `0.35` means 35%. |
| `max_spend_per_snipe` | Maximum coins to spend on a single purchase. |
| `daily_spend_cap` | Maximum total coins to spend in one day. |
| `whitelist` | Items eligible for sniping. An empty list allows all items. |
| `blacklist` | Items the mod must not snipe. |
| `log_snipes` | Whether to save purchase history to `logs/snipes.log`. |

## Commands

| Command | Description |
| --- | --- |
| `/sniper on` | Enable the mod. |
| `/sniper off` | Disable the mod. |
| `/sniper status` | Show the current configuration and today's spending. |
| `/sniper config` | Configure the mod. |
| `/sniper log` | Show recent snipes in chat. |

## Logs

When logging is enabled, purchase history is written to:

```text
logs/snipes.log
```

## Responsible use

Automated purchases can affect other players and may be prohibited by server rules. Check the rules that apply to your account before using this mod. The spending limits are safeguards, not a guarantee against unexpected behavior or losses.

## Disclaimer

This mod is provided as-is. By using it, you accept responsibility for any consequences, including account suspension, permanent bans, or losses. The developers are not liable for actions taken by DonutSMP staff or its moderation team.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution guidance. When reporting an issue, include your Minecraft version, Fabric Loader and Fabric API versions, relevant configuration with personal information removed, and useful log output.

For responsible disclosure of security issues, see [SECURITY.md](SECURITY.md).

## License

No license has been specified yet. Add a license before distributing the project or accepting contributions; without one, others should not assume they have permission to reuse the code.