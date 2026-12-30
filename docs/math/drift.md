[Mathematics](README.md) / Horizontal motion

# Can the player drift across the same line twice?

A player can turn while still carrying velocity from the previous heading. This matters when predicting the blocks the player will cross. The September *Monotoniebeweis* notes compare successive signed distances to a line parallel to the new heading. Projecting the motion onto a single axis shortens the proof.

## A monotonicity proof

Work in the XZ plane and hold yaw $\theta$ constant. Choose unit vectors along and across the intended path,

$$
f=(-\sin\theta,\cos\theta),\qquad e=(\cos\theta,\sin\theta).
$$

They are perpendicular because $e\cdot f=-\cos\theta\sin\theta+\sin\theta\cos\theta=0$. Let $B$ be any point on the reference line with direction $f$. The player's signed distance from the line is

$$
L_n=e\cdot(P_n-B).
$$

**Claim.** With forward input, a common retention factor $0<q<1$ on both axes, and no component resets, the sign of the initial sideways velocity determines the direction of drift for every tick.

**Proof.** By the [displacement formula](motion.md), $P_{n+1}-P_n=q^n v_0+M S_q(n+1)f$. Taking its dot product with $e$ eliminates the entire input term.

$$
\begin{aligned}
L_{n+1}-L_n
&=q^n(e\cdot v_0)\\
&=q^n(v_{0x}\cos\theta+v_{0z}\sin\theta).
\end{aligned}
$$

The factor $q^n$ is positive. The distance decreases when $v_{0x}\cos\theta<-v_{0z}\sin\theta$, increases for the reverse inequality, and stays constant at equality. This separates the equality case in the notebook's non-increasing inequality.

Summing the increments gives

$$
L_n=L_0+(e\cdot v_0)S_q(n),\qquad
\left|L_n-L_0\right|\le \frac{|e\cdot v_0|}{1-q}.
$$

With nonzero sideways velocity, the player can cross this particular line at most once. With zero sideways velocity, the player either stays on it or stays parallel to it. This says nothing about crossing a moving arrow's path, where the second object also moves.

The October sheet asks for the tick from the position. For sideways speed $c=e\cdot v_0\ne0$, set $L_t=0$ in the sum and isolate the exponential.

$$
q^t=1+\frac{(1-q)L_0}{c},\qquad
t=\frac{\ln(1+(1-q)L_0/c)}{\ln q}.
$$

A finite crossing at $t\ge0$ requires the logarithm's argument to be in $(0,1]$. At zero the line is only approached in the limit. The formula uses the smooth extension of the geometric sum. For a boundary parallel to a grid axis, the same test can also tell us whether the drift ever reaches the next row of blocks.

### Example

Face positive Z, so $\theta=0$ and sideways motion is along X. Start at $x=0$ with $v_{0x}=0.12$ and $q=0.6$. The successive X positions are $0.12$, $0.192$ and $0.2352$. The line $x=0.2$ is crossed during the third tick. The limiting line $x=0.3$ is approached but never reached in this model.

## How far does the path bend?

The earlier *Gebogenes Laufen* sheet measures distance from the line of the **first step**. That line can differ from the intended heading when the player turns. Let $a=Mf$ be the input vector and $d_0=v_0+a$ the first step, assumed nonzero. Define the signed area $[u,v]=u_xv_z-u_zv_x$. The distance from $P_n$ to the line through $P_0$ in direction $d_0$ is

$$
\frac{|[P_n-P_0,d_0]|}{\Vert d_0\Vert}.
$$

This is the area of a parallelogram divided by its base. Substituting the position sum and using $[v_0,a]=-[a,v_0]$ gives

$$
\begin{aligned}
[P_n-P_0,d_0]
&=\left(S_q(n)-\frac{n-qS_q(n)}{1-q}\right)[v_0,a]\\
&=\frac{S_q(n)-n}{1-q}[v_0,a].
\end{aligned}
$$

At $n=1$ the distance is zero. At $n=2$ it is $|[v_0,a]|/\Vert d_0\Vert$. If the initial velocity and input are parallel, every point stays on the line. Otherwise the deviation from the first-step line can grow even while drift across the intended heading remains bounded. The choice of reference line explains the difference.

## What changes on a new surface?

The *Slipperiness* notes introduce the surface under the player's feet. In [`CSAlgorithm.getM`](../../src/main/java/welomehandmeloweh/superinstinct/CSAlgorithm.java), the forward input has magnitude $M$. For ground slipperiness $s$, movement speed $a$, and forward input factor $c$, the expressions are approximately

$$
q=0.91s,\qquad M=c a \frac{0.21600002}{s^3}.
$$

In air the code uses $q=0.91$ and a separate flying speed. A change in $s$ affects both the velocity carried forward and the size of the next input. Reusing the first surface's geometric sum over the full path would miss both effects.

For a segment of $N$ ticks, carry the following state into the next segment, separately for X and Z.

$$
\begin{aligned}
P_{\mathrm{next}} &= P_0+v_0 S_q(N)+\frac{u}{1-q}\bigl(N-qS_q(N)\bigr),\\
v_{\mathrm{next}} &= q^N v_0+qu S_q(N).
\end{aligned}
$$

Restart the local clock at zero with the new $q$ and $u$. The arrow's elapsed time continues from the original observation.

The sign argument above survives changes in $q$ alone. Projecting $v_{k+1}=q_k(v_k+M_k f)$ gives $e\cdot v_{k+1}=q_k(e\cdot v_k)$. A product of positive factors preserves the sign. Turning, strafing, collisions, or zeroing just one velocity component can invalidate the argument.

### Which predictions can be reused?

[Sheet 17](sources.md#horizontal-motion-and-surfaces) follows a path across four surfaces with slipperiness $0.6$, $0.98$, $0.8$ and $0.6$. Suppose the first two changes occur at ticks $T_1$ and $T_2$. To find $T_1$, a search can temporarily extend the first surface all the way to the prediction horizon. It may evaluate positions well beyond the actual boundary.

Why discard those later samples? Let $v$ be the carried velocity at $T_1$. On the first tick after the change the old prediction advances by $v+u_1$, while the new surface gives $v+u_2$. Their difference is already $u_1-u_2$. Even if the inputs agree, different retention factors generally give different velocities for the following tick.

Keep the state at $T_1$, discard predictions beyond it, and search for the second boundary on $[T_1,T_{\mathrm{end}}]$. The new position formula uses **elapsed time** $t-T_1$, so the second segment lasts $T_2-T_1$ ticks. The same rule applies at every later change.

In [`CSAlgorithm.getPointIntersectionMovingPlane`](../../src/main/java/welomehandmeloweh/superinstinct/CSAlgorithm.java#L531-L560), `progress.floorKey(t)` selects the latest cached sample at or before a trial time. [`SlipperinessSplitter`](../../src/main/java/welomehandmeloweh/superinstinct/SlipperinessSplitter.java#L202-L250) starts a fresh map for each search. When checking the handoff, verify that the velocity read from `progress.lastKey()` belongs to the accepted boundary tick. A bisection search can probe a later time before it finishes.

There is a second timing issue to check in the prototype. [`Bisection.iteration`](../../src/main/java/welomehandmeloweh/superinstinct/Bisection.java) returns a time on the clock used for its search bounds. [The caller](../../src/main/java/welomehandmeloweh/superinstinct/CSAlgorithm.java#L559-L562) passes `localStartTick` as the lower bound and then adds it again. For a crossing bracketed by ticks 6 and 7, bisection returns the left endpoint 6. Adding 6 yields 12, outside the bracket. A search starting at tick zero would hide the discrepancy.

## The small-velocity region

The Java code splits the motion again near $|v|=0.003$ blocks per tick. The carried velocity in one uninterrupted segment can be written as

$$
v_n=V+(v_0-V)q^n,\qquad V=\frac{qu}{1-q}.
$$

For a threshold $b$ equal to $+0.003$ or $-0.003$, solve $v_t=b$ by isolating $q^t$.

$$
t=\frac{\ln((b-V)/(v_0-V))}{\ln q}.
$$

If $v_0=V$, the component is constant. Otherwise the ratio must lie in $(0,1]$ for a finite nonnegative time. Check the discrete velocities around the candidate time and apply the threshold rule at the tick boundary. A candidate outside the current surface segment is irrelevant.

When a component is reset to zero before input on each tick, each displacement on that axis is just $u$. This explains the linear expression $nu$ in the `Middle` case. Check whether the next carried velocity $qu$ still belongs in that region before extending the line.

### Combining the splits

The [November sketches](sources.md#horizontal-motion-and-surfaces) put the surface and speed changes on a common clock. Suppose a surface change occurs at tick 6, X first resets at tick 4 and Z first resets at tick 7. The search over ticks 0 through 10 then has boundaries $0,4,6,7,10$. On each piece, evaluate both axes from the state at its left boundary. Carry the final state forward exactly once.

A predicted change at tick 7 depends on the state at tick 6. Recompute it with the new surface before accepting the split. Otherwise an event predicted under the old friction can survive after the motion that produced it has changed.

### Code map

- [`FloatingPointBresenham`](../../src/main/java/welomehandmeloweh/superinstinct/FloatingPointBresenham.java) lists candidate blocks along a line. A straight line is an approximation when the player drifts.
- [`SlipperinessSplitter`](../../src/main/java/welomehandmeloweh/superinstinct/SlipperinessSplitter.java) finds surface boundaries and adjusts the edge when the player moves over air.
- [`NegectableSpeedLimit`](../../src/main/java/welomehandmeloweh/superinstinct/NegectableSpeedLimit.java) and [`NSLSplitter`](../../src/main/java/welomehandmeloweh/superinstinct/NSLSplitter.java) handle the small-velocity cases. The threshold derivation above is a reference for checking the branches, including the choice of sign at each boundary.

[Next — Intersections with stationary faces](fixed.md)
