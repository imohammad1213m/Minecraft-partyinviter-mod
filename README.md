# Minecraft-partyinviter-mod
Client-side Fabric mod for Minecraft 1.21.11 that sends /party invite to every player on the server with a configurable delay.
# Party Inviter

A small client-side Fabric mod for Minecraft 1.21.11 that invites every player on the server to your party with one command.

## Features

- Sends `/party invite <name>` for every player in the tab list (except you)
- Adjustable delay between invites (minimum 0.05s, 1 tick)
- Stop at any time

## Usage

| Command | Description |
|---|---|
| `/inviteall` | Invite everyone, 1 second between invites |
| `/inviteall 0.1` | Invite everyone, custom delay in seconds |
| `/inviteall stop` | Stop inviting |

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.11
3. Put the Party Inviter jar and Fabric API in your `mods` folder

## Building

```
./gradlew build
```

The jar will be in `build/libs/`.

## Notes

- Very short delays may get you kicked for command spam on some servers. Increase the delay if that happens.
- Check your server's rules before using automation.

## License

MIT
