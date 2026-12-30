[Mathematics](README.md) / Hit intervals

# From plane crossings to a hit

The diagrams in *Moving plane cases* and *G-test v2* group shots by where the arrow starts and ends relative to a pair of faces. The November interval sketches add the final condition. A hit requires the arrow to be inside the box **on all three axes at the same time**.

![The X interval runs from 8 to 10, Y from 6 to 9, and Z from 9 to 11. All three include tick 9.](figures/overlap.svg)

## Turn roots into intervals on one axis

Let $A(t)$ be the arrow coordinate, $P(t)$ the player reference coordinate, and $l<h$ the offsets to the two faces of the box on this axis. During a segment of fixed box dimensions, define $F(t)=A(t)-P(t)$. The condition for overlap is

$$
l\le F(t)\le h.
$$

Find the times when $F(t)=l$ or $F(t)=h$ using the [fixed](fixed.md) or [moving](moving.md) face method. Include the start and end of the prediction window. Sort the times and remove duplicates.

**Why one sample between consecutive roots suffices.** On an open interval containing no roots, continuity prevents $F$ from moving between the regions below, inside, and above without taking the value $l$ or $h$. Either boundary value would be another root. Thus a midpoint determines the region across the whole open interval.

The following table condenses the case sketches. It applies to a **strictly monotone piece**. The first column describes the start and the header describes the end. Write $a,b$ for the time bounds and $t_l,t_h$ for the crossings of the corresponding faces.

| Start / end | Below | Inside | Above |
| --- | --- | --- | --- |
| Below | Empty | $[t_l,b]$ | $[t_l,t_h]$ |
| Inside | $[a,t_l]$ | $[a,b]$ | $[a,t_h]$ |
| Above | $[t_h,t_l]$ | $[t_h,b]$ | Empty |

For an endpoint exactly on a face, count it as inside. A tangent contact can contribute just $[t,t]$. A segment that coincides with a face is inside throughout. Merge overlapping or touching intervals for the same axis, preserving any gaps between visits.

The monotonicity condition is essential. For example, an arrow below the lower face at both ends can travel up through the box and descend through it again. [Split at turning points](moving.md#finding-all-candidate-times) before applying the table.

### Checking a case diagram

The [later case tables](sources.md#moving-planes-and-case-tables) also group paths by their endpoints over a whole flight. There is a quick check on any proposed sequence. If neither endpoint lies on a face, each passage through that face flips the sign of the separation. An odd count puts the endpoints on opposite sides and an even count puts them on the same side. A touch followed by a return to the same side adds no flip.

For example, a path that starts below, rises above and ends below crosses the lower, upper, upper and lower faces in that order. With crossing times $t_1<t_2<t_3<t_4$, the two visits are $[t_1,t_2]$ and $[t_3,t_4]$. Taking just the first and last roots would incorrectly include the time spent above the box. Endpoint regions constrain the possible sequences, but they cannot determine how many visits occurred.

## Intersect the three axes

For one interval from each axis, write $I_i=[s_i,e_i]$ and set

$$
s=\max(s_x,s_y,s_z),\qquad e=\min(e_x,e_y,e_z).
$$

**Proof.** A time belongs to all three intervals precisely when it satisfies every lower bound and every upper bound. These conditions reduce to $s\le t\le e$. If $s>e$ there is no hit. If $s=e$ the three intervals share exactly one instant.

The [January 6 sketch](sources.md#flight-and-geometry) combines $[2,5]$ on Z with $[3,7]$ on Y. Their overlap is $[3,5]$. Y supplies the entry and Z the exit. A hit is still possible only if X also overlaps during that time.

In the figure, $s=\max(8,6,9)=9$ and $e=\min(10,9,11)=9$. The Z interval opens last, just as the Y interval closes. Delaying X entry until tick 10 instead gives $s=10>9=e$, so that shot misses.

If an axis has several intervals, intersect each combination and retain all nonempty results. Intersecting X with Z first and then Y is equivalent because set intersection is associative. An entry at the latest lower bound identifies the entering face when that bound comes from a unique crossing. Equal entry times can indicate an edge or corner. If the arrow already starts inside, the time window itself supplies the lower bound.

## What rounding changes

Three different questions can arise when a crossing time is fractional.

| Question | Rule for a closed span $[s,e]$ |
| --- | --- |
| When is the interpolated arrow inside? | Keep the real interval $[s,e]$. |
| At which whole-tick samples is it inside? | Use $[\lceil s\rceil,\lfloor e\rfloor]$, discarding an inverted range. |
| Which tick periods contain any part of it? | Number periods $[n,n+1)$ by $n$ and use $[\lfloor s\rfloor,\lfloor e\rfloor]$. |

For instance, X might overlap on $[7.1,7.3]$ and Z on $[7.6,7.8]$. Both touch tick period 7, but they never overlap in real time. Converting each axis to tick periods **before** intersecting can therefore report a candidate that the smooth curves would reject.

The November sketches also compare $[7,8]$ with $[9,10]$. Their intersection is empty. Allowing a one-tick tolerance would be an additional decision about near misses. It would change the meaning of the test.

## Reading the Java result

1. [`CollisionFeedback`](../../src/main/java/welomehandmeloweh/superinstinct/CollisionFeedback.java) stores intervals in chronological order for one axis.
2. [`IntersectionHelper`](../../src/main/java/welomehandmeloweh/superinstinct/IntersectionHelper.java) clips them to the prediction window and converts endpoints to integers before the XZ and Y intersections. For nonnegative times this truncation behaves like flooring. The tolerance branch in `intersect` is commented out.
3. [`TraceResult`](../../src/main/java/welomehandmeloweh/superinstinct/TraceResult.java) can hold up to three resulting intervals. It compares the arrow's estimated entry height with the supplied box center to classify a high or low hit. Three is a storage limit here. The bound on roots for a single moving face cannot by itself prove a global bound across many segments.
4. [`TickableTreeMap`](../../src/main/java/welomehandmeloweh/superinstinct/TickableTreeMap.java) groups predicted entries by tick. [`BasicDefenseManager`](../../src/main/java/welomehandmeloweh/superinstinct/BasicDefenseManager.java) evaluates the earliest group together.

[Next — Geometry between ticks](geometry.md)
