# BixisLaunchpad

A Paper plugin that lets you register specific block locations as launchpads, each with its own horizontal and vertical launch force.

## Requirements

- Paper 1.21.4+
- Java 21+

## Installation

1. Build with Maven: `mvn clean package`
2. Drop `target/BixisLaunchpad-1.0.0.jar` into your server's `plugins/` folder
3. Restart the server

Data is saved to `plugins/BixisLaunchpad/launchpads.json`.

## Commands

All commands require the `bixislaunchpad.admin` permission (default: op).

| Command | Description |
|---|---|
| `/launchpad set <horizontal> <vertical>` | Registers the block you're looking at as a launchpad |
| `/launchpad remove` | Removes the launchpad at the block you're looking at |
| `/launchpad list` | Lists all registered launchpads with their coords and forces |
| `/launchpad tp <id>` | Teleports you to a launchpad by its ID |

## How It Works

- Step on a registered block to be launched. Horizontal force is applied in your facing direction.
- Fall damage is cancelled for 3 seconds after being launched.
- Set `horizontal` to `0` for a straight vertical bounce pad.
