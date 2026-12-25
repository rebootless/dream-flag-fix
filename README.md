# Dream Flag Fix

**A small companion fix for Deep Subconscious that restores dream functionality when a stuck flag prevents sleeping from triggering dreams.**

## Why This Exists

Deep Subconscious sets `Hasattemptedtodream` after waking up and rolls a 35% chance to trigger a dream. The flag normally resets after 10 minutes, but quitting or dying can interrupt the timer, leaving it stuck.

This mod resets the flag to `false`:
- **On world join** — recovers from interrupted timers.
- **On respawn** — clears the flag after death or returning from the End.

Each reset is logged to `logs/latest.log`:

```text
Reset Hasattemptedtodream for <player>
```

> No log entry means the flag was already `false`.

## Requirements

- Minecraft 1.20.1 (Forge 47)
- Deep Subconscious 1.0.0
