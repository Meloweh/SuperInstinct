# Do the Legacy proofs still describe Minecraft?

**Java Edition 26.4.1 · 30 December 2026 · Super Instinct [be8606e](https://github.com/Meloweh/SuperInstinct/tree/be8606e63ac56f7454cdf1ceed3dc529cce2dba0)**

**Keep the derivations. Change how the tracer recognizes a hit.** The current movement methods still satisfy the recurrences under the guide’s assumptions. The largest discrepancy in the examples below is the shape and timing of the collision test. A small change to the arrow gravity constant matters much less.

The review covers the six chapters of the [mathematical guide](https://github.com/Meloweh/SuperInstinct/tree/be8606e63ac56f7454cdf1ceed3dc529cce2dba0/docs/math). It does not certify every draft in the raw OneNote export or the full Fabric mod.

## Results by chapter

| Chapter | Verdict | What the game requires |
| --- | --- | --- |
| 1. Tick updates and positions | Holds on constant segments | Arrow drag precedes gravity. Player gravity precedes vertical drag. Horizontal input contributes to the current step. Read effective parameters at each segment boundary. |
| 2. Heading and drift | Projection and drift bound hold under the stated assumptions | Use the actual movement direction. The player’s small-speed rule couples X and Z. Surface friction and movement attributes can change the next segment. |
| 3. Fixed planes | Logarithm and Lambert W derivations hold | The fractional roots belong to the smooth curve. The engine clips the chord joining consecutive arrow positions. |
| 4. Moving faces | Three visits per face remain possible | The bound applies to each uninterrupted segment with a fixed face offset and the stated retention factors. Changing margins or poses can introduce new segments. |
| 5. Hit intervals | The common-time test holds for closed intervals | Keep fractional times through the intersection. Counting shared tick numbers can merge disjoint intervals. Check endpoint conventions against the game. |
| 6. Geometry between ticks | Segment, rotation, grid and error arguments hold | The game checks the arrow segment against the target box available when the arrow ticks. A simultaneously moving box is a different geometric model. |

## Direct checks against the release

The [launcher manifest](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json) identified [26.4.1](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4-1) as the latest stable Java release. I checked the [official package metadata](https://piston-meta.mojang.com/v1/packages/9e644161ef390571bf01f72f722d6a428aedbbfd/26.4.1.json) and inspected the client and server classes. I invoked the release’s Java methods under Java 25 with simulated world and entity state. The prediction side used the guide’s equations independently of the mod.

| Method and inputs | Samples | Largest absolute coordinate error in blocks |
| --- | ---: | ---: |
| Arrow tick, unobstructed air | 1,000 | 1.365 × 10⁻¹² or less |
| Player travel, airborne, fixed forward input | 1,000 | 8.527 × 10⁻¹³ or less |
| Player travel, horizontal walk on stone | 200 | 1.137 × 10⁻¹³ or less |
| Same on ice | 200 | 1.422 × 10⁻¹⁴ or less |
| Same on slime blocks | 200 | 3.198 × 10⁻¹⁴ or less |
| Same on blue ice | 200 | 2.132 × 10⁻¹⁴ or less |

Each flight used 200 updates from (0, 64, 0) with initial velocity (1, w, 0.2) and w chosen from 0.3, −0.2, 0.42, −0.8 and 1.3. Walks began at rest with speed 0.1 and forward input 0.98 at yaw zero. The test simulated level support by fixing the vertical state between ground steps. It isolated the movement methods from collisions, the separate small-speed reset, other entities, network latency and input changes. There was no live multiplayer session.

**The three-crossing example survived.** Starting one block above the face, the arrow had vertical velocity −0.6 and the player started at rest. The two movement methods ran independently to allow them to pass through each other. These are signed separations in blocks.

| Ticks | First | Second | Direction relative to face |
| --- | ---: | ---: | --- |
| 1–2 | +0.400000 | −0.165600 | Down |
| 74–75 | −0.116886 | +0.015557 | Up |
| 127–128 | +0.126494 | −0.027019 | Down |

Each bracket has opposite signs, so each contains a crossing. For constant retentions strictly between 0 and 1, the second difference of the separation is the sum of two geometric sequences. Dividing by either positive exponential leaves a monotone sequence or a constant. That gives at most one sign change of the second difference, at most two turns of the separation, and at most three distinct visits. An impact or landing can end the flight earlier.

## Where hit predictions diverge

The release’s `ProjectileUtil.getManyEntityHitResult` checked a standing player centered on X = Z = 0. Each shot ran from (−1, 1, z) to (1, 1, z), with an unobstructed path and a single eligible target. Each age was tested independently. The final column uses Minecraft’s box clip with the [prototype’s fixed expansion](https://github.com/Meloweh/SuperInstinct/blob/be8606e63ac56f7454cdf1ceed3dc529cce2dba0/src/main/java/welomehandmeloweh/superinstinct/BowArrowIntersectionTracer.java#L382-L397), isolating that choice from the other code.

| Lateral offset z | Vanilla hit ages tested, in ticks | With 0.45 expansion |
| ---: | --- | --- |
| 0.00 | 1–9 | All |
| 0.38 | 4–9 | All |
| 0.55 | 7–9 | All |
| 0.68 | None | All |

The [projectile margin rule](https://www.minecraft.net/en-us/article/minecraft-java-edition-1-21-6) starts at zero for ages 1 and 2, increases by 0.05 per tick, and reaches 0.30 at age 8. The player’s half-width is about 0.30 blocks. At full margin the outer reach is about 0.60, while the prototype allows 0.75. An extra safety buffer may be useful for dodging. It should be distinguishable from a predicted vanilla hit.

The release traces from the arrow’s position. The prototype takes the center of the arrow’s bounding box for Y, which is 0.25 blocks higher for a standard arrow. The release also checks for blocking geometry when considering a hit via the expanded target.

The fixed-plane example in chapter 3 illustrates a second timing difference. With initial upward velocity 0.3 and a plane 0.75 blocks up, the smooth crossings occur at **3.050672 and 9.579606** ticks with current constants. Linear interpolation of the same tick samples gives **3.059403 and 9.542180**. Either pair brackets the same whole-tick samples, but a second axis can leave the box between those times.

## Other changes for a port

- **Slow motion.** `LivingEntity.aiStep` clears both player horizontal components when vx² + vz² < 0.000009. At (0.0025, 0.0025) both components survive. Independent 0.003 tests discard both. For an analytic split, write vₙ = V + (v₀ − V)qⁿ with V = qu/(1 − q). Solve ‖V + (v₀ − V)s‖² = 0.000009 for s in (0, 1], then check neighboring integer ticks around log(s)/log(q) using the strict inequality. Vertical speed has its own absolute threshold of 0.003.
- **Movement attributes.** [Java 26.2](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-2) introduced air drag and friction modifiers. Both default to 1. The ground acceleration factor uses the inverse cube only above an effective friction of 0.6. Use the actual in-game coefficients and split when they change. For retention 1, use pₙ = p₀ + nd₀ + bn(n−1)/2. For retention 0, the first displacement is d₀ and all later displacements are b. Neither case needs a logarithm.
- **Constants.** Arrow retention is Java `0.99f` promoted to double and gravity is `0.05d`. Replacing gravity alone with the prototype’s float-derived value changes height by about 0.00000273 blocks after 100 ticks. Ordinary airborne player retention uses `0.91f` horizontally and `0.98f` vertically, with gravity `0.08d`.
- **Network velocity.** The spawn and motion packets use `Vec3.LP_STREAM_CODEC`. The current codec returned (1, 0.3000061039, 0.2000244156) for (1, 0.3, 0.2). The README’s three-short description is historical. The proof that a velocity error ε produces position error ε Sⱼ(n) still holds for identical initial positions and uninterrupted flight.

**Recommended order for a port** — Keep the present solver as a way to locate candidate times. Check those ticks using the arrow’s actual position, the target’s pose and age-dependent margin, and the game’s segment and obstruction tests. Then update the velocity reset and effective movement coefficients. Add regression cases for the four offsets above and the diagonal near-zero velocity before tuning constants.

## Evidence

The server bundle SHA-1 was `20079a472e74225dc17f924ae69eb7710b372f58`. The client SHA-1 was `c51ee711a01fe08367403248f57ab6be85b372ac`. Both matched Mojang’s release metadata.

The motion, crossing, collision, attribute and packet checks used temporary Java programs. The test programs and their logs stayed outside the repository.
