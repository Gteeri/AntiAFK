![Paper](https://img.shields.io/badge/Paper-1.21+-blue?style=flat-square) ![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square) ![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)

# AntiAFK

Anti-AFK system for Paper 1.21+ with movement detection, autokick and warning system.

## Features

- Movement and look detection
- Configurable AFK timeout
- Auto-kick after extended inactivity
- Warning system before kick
- Manual `/afk` toggle
- Bypass permission for staff
- Broadcasts when player goes AFK / returns
- Multi-language support (EN/RU)
- Tab completion

## Commands

| Command | Description | Permission |
|---------|-------------|------------|
| `/afk` | Toggle your AFK status | everyone |
| `/afk <player>` | Check player's AFK status | everyone |
| `/antiafk reload` | Reload configuration | `antiafk.admin` |
| `/antiafk list` | List all AFK players | `antiafk.admin` |

## Permissions

- `antiafk.admin` — admin commands (default: op)
- `antiafk.bypass` — bypass AFK detection (default: false)

## Configuration

```yaml
afk-after-seconds: 300
warn-before-kick-seconds: 60
kick-after-seconds: 600
broadcast-afk: true
broadcast-return: true
detect-mouse-look: true
language: en
kick-message: "&cYou have been kicked for being AFK"
```

## Installation

1. Download the latest release
2. Place in `plugins/` folder
3. Configure timeouts in `config.yml`
4. Run `/antiafk reload`

## Requirements

- Paper 1.21+
- Java 21
