# King of Clubs - "Royal Demolition" 👑💥

## Overview
The King of Clubs is the ultimate clubs weapon in the CasinoMania mod, featuring a devastating combination of massive explosions, chain reactions, and area denial mechanics befitting its royal rank.

## Ability Breakdown

### 1. **Massive Explosion Power**
- **Power Level**: 8.0 (highest of all clubs cards)
- **Comparison**: 
  - Ace of Clubs: 6.0
  - King of Clubs: 8.0 (33% more powerful)
  - Queen/Jack: 5.0 base with splits
  - Number cards: Scaled by rank

### 2. **Chain Reaction Explosions**
- **Count**: 3 additional explosions
- **Pattern**: Triangular arrangement (120° apart)
- **Radius**: 3.0 blocks from center (with ±20% variation)
- **Power**: 70% of main explosion (5.6 each)
- **Timing**: Staggered with 100ms delays for dramatic effect

### 3. **Area Denial Zone** 🆕
- **Duration**: 100 ticks (5 seconds)
- **Radius**: 5.0 blocks spherical area
- **Damage**: 2.0 damage per 10 ticks (0.5 seconds)
- **Effect**: Applies Wither I for 2 seconds to affected entities
- **Visual**: Smoke particles rise from affected entities

### 4. **Throw Characteristics**
- **Velocity**: 1.5x base clubs velocity (slightly faster)
- **Accuracy**: 0.5x base inaccuracy (more precise for royal elegance)
- **Gravity**: Standard projectile physics

## Damage Calculation

### Total Potential Damage:
- **Main Explosion**: 8.0 power
- **Chain Explosions**: 3 × 5.6 = 16.8 power
- **Area Denial**: ~20 ticks of damage = ~4.0 total damage per entity in zone
- **Wither Effect**: Additional damage over time

### Strategic Use:
1. **Area Control**: The 5-second danger zone prevents enemies from approaching
2. **Crowd Control**: Wither effect slows and damages multiple targets
3. **Devastating Burst**: Main + chain explosions clear tight spaces
4. **Royal Presence**: The most powerful single clubs card

## Visual Effects

### Explosion Sequence:
1. Main explosion at impact point (8.0 power)
2. Area denial zone activates (invisible but particles visible)
3. Three chain explosions radiate outward with staggered timing
4. Smoke particles rise from affected entities in the zone

### Particle Effects:
- Smoke particles spawn above affected entities
- Subtle, elegant visual feedback
- Monochrome theme consistent with mod aesthetic

## Game Balance

### Comparison to Other Clubs Cards:
| Card | Explosions | Area Denial | Special Effects |
|------|-----------|-------------|----------------|
| **King (K)** | 1 main + 3 chain | ✅ 5s zone | Wither effect |
| **Ace (A)** | 1 homing | ❌ | Target tracking |
| **Queen (Q)** | 1 + splits (2 gen) | ❌ | Cascading explosions |
| **Jack (J)** | 1 + splits (1 gen) | ❌ | Basic splits |
| **Numbers** | 1 scaled by rank | ❌ | Standard explosion |

### Why King is Best:
- **Highest single-target damage** (main explosion)
- **Area control** (denial zone prevents escape)
- **Crowd control** (Wither effect)
- **Visual spectacle** (chain reactions + particles)

## Implementation Details

### Code Location:
- **File**: `src/main/java/com/sodium/casinomania/entity/projectile/ClubsBombProjectile.java`
- **Methods**: 
  - `createKingExplosion()` - Main explosion logic
  - `createAreaDenialZone()` - Schedules periodic damage
  - `applyAreaDenialDamage()` - Applies damage and effects
  - `spawnAreaDenialParticles()` - Visual feedback

### Constants:
```java
KING_EXPLOSION_POWER = 8.0F
KING_CHAIN_EXPLOSIONS = 3
KING_CHAIN_RADIUS = 3.0D
KING_AREA_DENIAL_DURATION = 100 // ticks
KING_AREA_DENIAL_RADIUS = 5.0D
KING_AREA_DENIAL_DAMAGE = 2.0F
```

## Usage Tips

### For Players:
1. **Use in confined spaces** - chain explosions maximize damage
2. **Deny area control** - enemies can't safely approach for 5 seconds
3. **Combine with other cards** - set up with Ace, finish with King
4. **Watch the particles** - smoke indicates active danger zone

### Counter Strategies:
1. **Stay outside 5-block radius** during denial zone
2. **Kill thrower quickly** before explosion
3. **Use range weapons** - King has medium throw distance
4. **Creative mode immunity** - players in creative take no damage

## Theme Alignment

The King of Clubs perfectly embodies the "elegant casino core" theme:
- 👑 **Royal** - Most powerful clubs card, befitting a king
- 💎 **Elegant** - Staggered explosions, subtle particles, wither effect
- 🎰 **High Stakes** - High damage, area control, strategic depth
- ♠️ **Serious** - Monochrome palette, no clowny effects

## Future Enhancement Ideas

1. **Visual danger zone indicator** - Show the 5-block radius to players
2. **Royal sound effects** - Elegant audio for explosions
3. **Card collection bonus** - Special effects for having all face cards
4. **King of Spades synergy** - Combined effect when both Kings used

---

**Version**: 1.0  
**Status**: ✅ Implemented and Tested  
**Build**: Successful
