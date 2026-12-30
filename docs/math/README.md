[Super Instinct](../../README.md) / Mathematics

# The mathematics of arrow prediction

A skeleton fires while the player is moving. Will the arrow arrive at the player's hitbox while the player is still there? Super Instinct answers this by finding **time intervals**. It predicts the motion of both objects, finds when the arrow crosses each face of the box, and looks for times shared by X, Y, and Z.

[![The arrow enters the Z range at tick 9, just as it leaves the Y range. X already overlaps, so tick 9 is the only shared time.](figures/overlap.svg)](intervals.md)

## Reading guide

| Chapter | Question | Main result |
| --- | --- | --- |
| 1. [Tick updates and positions](motion.md) | How far does each object move in $n$ ticks? | One geometric sum describes both motion models, with different update orders. |
| 2. [Heading and sideways drift](drift.md) | What happens when the player turns or changes surface? | A projection isolates sideways drift and gives a bound on its size. |
| 3. [Crossing a plane](fixed.md) | When does an arrow reach a given coordinate? | A logarithm solves the horizontal case. The two real branches of Lambert W explain ascent and descent. |
| 4. [Moving faces](moving.md) | How can a sign test miss two crossings? | Splitting at extrema yields monotone intervals suitable for bisection. |
| 5. [Hit intervals](intervals.md) | Which crossings describe the same hit? | The latest entry must precede or equal the earliest exit. |
| 6. [Geometry between ticks](geometry.md) | Can an arrow hit when both samples are outside? | Intersecting the segment with the box gives the entry fraction. A separate bound quantifies the error of linear interpolation. |

For the example in the project README, start with [chapter 5](intervals.md). For an implementation walkthrough, follow the chapters in order. Each links to the corresponding [Java sources](../../src/main/java/welomehandmeloweh/superinstinct/). To look up a particular proof by export number, use the [Legacy source index](sources.md).

## Conventions and scope

- $n$ counts whole ticks since the observation. $t$ can also be fractional when studying a smooth curve through the tick positions. Distances are in blocks.
- $A$ denotes an arrow coordinate and $P$ a player coordinate. A box face $B$ moves at a fixed offset from $P$ within a segment.
- $j$ is the fraction of velocity the arrow retains after drag. $q$ plays the same role for horizontal player movement. $r$ denotes a general retention factor. Gravity magnitudes are positive and act downward.
- The model assumes free flight and constant parameters on each segment. A direction change, collision, jump, or new surface can require a new segment. The derivations take the observed state as given. They cannot recover precision lost when the server transmits the velocity.

## From the research notebook

Welomeh and Meloweh developed these arguments in the **Legacy** section group of their 2021–2022 OneNote notebook. This English edition groups selected handwritten derivations by topic. The table gives the original German page titles or dates for untitled sheets.

| Legacy pages | Where the work appears |
| --- | --- |
| *Vorarbeit-schräger Wurf*, *Arrow Vel* and *Y-Richtung*, December 2021 to January 2022 | [Arrow updates](motion.md#arrow-flight) and the [vertical crossing equation](fixed.md#a-fixed-y-face) |
| January 5–9 calculation sheets and *Kollision mit linear gleichmäßig bewegendem Spieler* | [Lambert W and constant-speed motion](fixed.md#inverting-with-lambert-w) |
| January collision and grid sketches, rotation notes and the June 14 interpolation sheet | [Segment intersections, grid traversal and interpolation error](geometry.md) |
| *Moving plane cases*, the July 9 position formula, *Fallunterscheidung Spieler & Pfeil* and *G-test v2* | [Difference of two trajectories](moving.md#why-two-derivatives-suffice) and the [case table](intervals.md#turn-roots-into-intervals-on-one-axis) |
| *Rekursionen umformen*, *Rekursion richtig* and the November 12–13 index checks | [Player recurrence and tick numbering](motion.md#horizontal-player-movement) |
| *Krummes Laufen*, *Gebogenes Laufen* and *Monotoniebeweis ohne Dateikonflikt* | [Straight-line error and monotonicity](drift.md) |
| *Schnittpunkte XZ*, *Fallunterscheidung für XZ* and its October 17 correction | [Horizontal crossing bounds](moving.md#why-the-terminal-speed-case-has-at-most-two-crossings) and [face crossings](intervals.md) |
| August 27 threshold sketch, *Slipperiness* and the November 1 and 6 interval sketches | [Segment boundaries](drift.md#the-small-velocity-region) and [tick rounding](intervals.md#what-rounding-changes) |

The chapters combine repeated drafts, standardize signs and indices, and fill in intermediate algebra. The numerical examples and diagrams illustrate the derivations. The proofs apply to the stated models. Implementation notes identify places where the prototype uses approximations or different conventions. The [source index](sources.md) records which sheets were combined, extended or left out.
