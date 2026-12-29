# RH-Optimizations

**Less lag with Lycanites Mobs and RHSkillable.** You only need one of them: each part works on its own.

## What it does
- **Lycanites Mobs:** creatures looking for a target no longer make the game wait for chunks that are still loading or being created. This avoids freezes when exploring.
- **RHSkillable:** the table of item requirements is kept in memory instead of being rebuilt for each check.

Creatures, skills and requirements work the same way as before. A creature can only notice something in a chunk once that chunk has finished loading.

## Requirements
- Minecraft **1.16.5** with Forge **36**
- **Lycanites Mobs**, **RHSkillable**, or both

Works in single player and on servers. On a server, players do not need to install it.

Tested with Lycanites Mobs 2.3.3.3 and RHSkillable 1.7. With another version, a part that does not fit is left off and a message is written in the log.

## Credits
Works with Lycanites Mobs by Lycanite and RHSkillable by xc_s0lo, published with the permission of the author of RHSkillable. This mod does not include any code from them. It is not an official addon.

## License
MIT License. You can use, modify and share it, as long as the license notice is kept.

Designed and tested by KneaXy, with code written by AI tools (Claude and Codex).

## Building
Install and start Forge 1.16.5-36.2.42 once, put a JDK between 9 and 25 in your PATH, then run:

```powershell
./build.ps1 -RHSkillable "path\to\RHSkillable - 1.7.jar"
```
