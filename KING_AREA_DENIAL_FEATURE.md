# King of Clubs - Area Denial Zone 👑💀

## Overview
The King of Clubs now creates a **visible, damaging wither zone** that persists for 5 seconds after explosion, creating a true area of continued danger befitting its royal rank.

## Visual Effects

### 1. **Wither Rose Ground Marker** 🌹
- **Pattern**: Circular ring of wither roses at the zone boundary
- **Radius**: 5 blocks from center
- **Placement**: Automatically finds ground level and places wither roses
- **Visual**: Dark, ominous flowers mark the danger zone perimeter

### 2. **Soul Fire Flame Particles** 🔥
- **Type**: `SOUL_FIRE_FLAME` (dark blue/black wither particles)
- **Pattern**: Spherical distribution throughout the zone
- **Count**: 8 particles per tick + ambient smoke
- **Effect**: Creates a visible dark aura around the danger zone

### 3. **Entity-Specific Particles** 💀
- **Location**: Around each affected entity
- **Count**: 5 particles per damage tick
- **Effect**: Shows which entities are being affected

### 4. **Ambient Smoke** 💨
- **Type**: `SMOKE` particles
- **Pattern**: Random throughout the zone
- **Effect**: Additional atmospheric haze

## Gameplay Mechanics

### Damage Application:
- **Frequency**: Every 10 ticks (0.5 seconds)
- **Duration**: 100 ticks (5 seconds total)
- **Damage**: 2.0 per tick = ~20 total damage per entity
- **Effect**: Applies Wither I for 2 seconds to each hit

### Zone Tracking:
- **Storage**: Static `ConcurrentHashMap<UUID, AreaDenialZone>`
- **Ticking**: Server tick event calls `tickAreaDenialZones()`
- **Cleanup**: Zones automatically removed when duration expires

## Visual Hierarchy

```
King Bomb Impact
    ↓
Main Explosion (8.0 power)
    ↓
Area Denial Zone Created
    ↓
├─ Ground Marker: Wither roses in circle
├─ Ambient Particles: Soul fire flames everywhere
├─ Entity Particles: Around affected targets
└─ Smoke Haze: Atmospheric effect
    ↓
5 Seconds of Damage
    ↓
Zone Expires, Particles Stop
```

## Strategic Use

### For Players:
1. **Area Control**: 5-block radius prevents enemy approach
2. **Visual Warning**: Wither roses show dangerous zone
3. **Crowd Control**: Multiple enemies affected simultaneously
4. **Psychological Impact**: Dark particles create ominous atmosphere

### Counter Strategies:
1. **Stay Outside 5 Blocks**: Don't enter the wither rose circle
2. **Kill Thrower**: Eliminate before explosion
3. **Range Weapons**: Attack from outside zone
4. **Creative Mode**: Immune to area denial damage

## Implementation Details

### Files Modified:
- `ClubsBombProjectile.java`: Area denial logic, particles, ground markers
- `Casinomania.java`: Server tick event registration

### Key Methods:
- `createAreaDenialZone()`: Initializes zone and ground marker
- `createGroundMarker()`: Places wither roses in circular pattern
- `tickAreaDenialZones()`: Static method called every server tick
- `applyAreaDenialDamage()`: Applies damage and effects
- `spawnWitherParticles()`: Entity-specific particles
- `spawnAmbientWitherParticles()`: Zone-wide particles

### Constants:
```java
KING_AREA_DENIAL_DURATION = 100 // 5 seconds
KING_AREA_DENIAL_RADIUS = 5.0D // 5 blocks
KING_AREA_DENIAL_DAMAGE = 2.0F // Per 0.5 seconds
```

## Comparison to Other Cards

| Card | Area Effect | Visual | Damage Over Time |
|------|-------------|--------|------------------|
| **King** | ✅ 5s zone | Wither roses + particles | ✅ 20 total |
| **Ace** | ❌ | None | ❌ |
| **Queen** | ❌ | None | ❌ |
| **Jack** | ❌ | None | ❌ |
| **Numbers** | ❌ | None | ❌ |

## Theme Alignment

The King of Clubs perfectly embodies the "elegant casino core" theme:
- 👑 **Royal**: Most powerful clubs card with unique area control
- 💀 **Ominous**: Dark wither particles and roses create serious atmosphere
- 🎰 **High Stakes**: Area denial forces strategic positioning
- ♠️ **Elegant**: Monochrome dark palette, no clowny effects

## Future Enhancement Ideas

1. **Wither Storm**: Spawn wither skeleton minions in the zone
2. **Decay Effect**: Turn grass/dirt into wither roses permanently
3. **Royal Crown**: Visual crown particle effect at zone center
4. **King Synergy**: Combined effect when King of Spades + King of Clubs used together

---

**Status**: ✅ Fully Implemented  
**Build**: Successful  
**Visual Effects**: Complete  
**Gameplay**: Balanced and Strategic
