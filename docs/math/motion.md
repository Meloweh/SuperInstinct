[Mathematics](README.md) / Motion

# From tick updates to positions

The tracer needs the position at a future tick. Stepping through every intermediate tick works, but repeating that loop for every candidate hit time is expensive. The recurrence derivations in *Rekursionen umformen* and *Rekursion richtig* replace that loop with a geometric sum.

## A clock for both objects

Let $n=0$ be the observation, $p_n$ the position at that boundary, and $d_n=p_{n+1}-p_n$ the displacement **during the next tick**. Positions are in blocks. Work on one axis at a time.

For constant $r$ and $b$, suppose

$$
d_{n+1}=r d_n+b, \qquad 0<r<1.
$$

Write $S_r(n)=1+r+\cdots+r^{n-1}$, with $S_r(0)=0$. Subtracting $rS_r(n)$ from $S_r(n)$ cancels every interior term, so

$$
S_r(n)=\frac{1-r^n}{1-r}.
$$

**Claim.** With $D=b/(1-r)$, the displacement and position are

$$
\begin{aligned}
d_n &= D+(d_0-D)r^n,\\
p_n &= p_0+Dn+(d_0-D)S_r(n).
\end{aligned}
$$

**Proof.** The constant displacement $D$ satisfies $D=rD+b$. Subtract that equality from the update to obtain $d_{n+1}-D=r(d_n-D)$. Applying it $n$ times proves the first line. Summing $d_k$ for $0\le k<n$ proves the second. In particular, $p_1-p_0=d_0$. This one-tick check catches an index shift that can otherwise survive a long derivation.

## Arrow flight

Let $w$ be the observed component of the arrow's velocity, $j$ its retained fraction per tick, and $g$ the positive magnitude of gravity. The arrow moves by its current velocity before the next update. Horizontally $b=0$. Vertically $b=-g$ because the update is $w_{n+1}=jw_n-g$.

$$
\begin{aligned}
A_x(n)&=A_x(0)+w_x S_j(n),\\
A_z(n)&=A_z(0)+w_z S_j(n),\\
A_y(n)&=A_y(0)+w_y S_j(n)-g\frac{n-S_j(n)}{1-j}.
\end{aligned}
$$

The gravity term is zero on the first tick. On the second tick the total vertical displacement is $(1+j)w_y-g$. Expanding $S_j$ gives the numerator $j^n-jn+n-1$ over $(j-1)^2$ in [`tracePosY`](../../src/main/java/welomehandmeloweh/superinstinct/BowArrowIntersectionTracer.java).

For example, with $j=0.99$, $g=0.05$, $A_y(0)=0$ and $w_y=0.3$, the first three displacements are $0.3$, $0.247$ and $0.19453$. The formula gives the same height, $0.74153$ blocks, after three ticks.

### What a rounded velocity costs

The [project findings](../../README.md#findings-and-limitations) describe a loss of precision when the client receives an arrow's velocity. Suppose two predictions start at the same position, with the same drag and gravity, but differ in one velocity component by $\varepsilon$. Subtracting their position formulas cancels every term except

$$
\Delta A(n)=\varepsilon S_j(n).
$$

With $j=0.99$, a difference of $0.0001$ blocks per tick produces about $0.00182$ blocks of separation after 20 ticks. In this idealized flight the separation is bounded by $|\varepsilon|/(1-j)$. Even a small offset can change whether a shot grazing a face is classified as a hit.

## Horizontal player movement

The player has an extra step. Input changes the displacement **before** the player moves. Let $v_n$ be the velocity carried into the tick, $u$ the signed movement input on one axis, and $q$ the retained fraction after movement. Assume a fixed heading, input, and surface, with no speed reset.

$$
d_n=v_n+u,\qquad v_{n+1}=q d_n.
$$

Substituting the second equation into the first at tick $n+1$ gives $d_{n+1}=qd_n+u$. The initial displacement is $v_0+u$. Consequently

$$
\begin{aligned}
d_n &= v_0q^n+u S_q(n+1),\\
v_n &= v_0q^n+qu S_q(n),\\
P(n)-P(0) &= v_0 S_q(n)+\frac{u}{1-q}\bigl(n-qS_q(n)\bigr).
\end{aligned}
$$

The last line follows by summing $S_q(k+1)=(1-q^{k+1})/(1-q)$ from $k=0$ to $n-1$. The sum of the powers is $qS_q(n)$. This explains the extra factor of $q$ in the position formula.

### Translating the notebook indices

The corrected sheet numbers the first displacement as tick $t=1$. Its expression $v_0q^{t-1}\pm m S_q(t)$ is $d_{t-1}$ here. The sign is negative on X and positive on Z. In [`CSAlgorithm`](../../src/main/java/welomehandmeloweh/superinstinct/CSAlgorithm.java), `tracePlayerPosXDelta` and `tracePlayerPosZDelta` set `t = tDelta - 1`. Our $n$ is `tDelta`.

The November notes check the offset by substituting $t=-1$ and $t=0$ into the summed expression that ends at index $t$. Those values correspond to zero and one elapsed ticks. The expected displacements are $0$ and $v_0+u$. The Java methods also return zero for fractional `tDelta` below one. Extending the formula smoothly between ticks, as in the later proofs, is a separate mathematical choice.

For forward input at yaw $\theta$ in radians, write $u_x=-M\sin\theta$ and $u_z=M\cos\theta$. The method `getM` includes the trigonometric factor. The X subtraction happens in the position formula. Applying the minus sign twice reverses that component.

### A two-tick check from rest

Set $q=0.546$, $u=0.098$, $v_0=0$ and $P(0)=0$. These are rounded values for an illustrative walk along positive Z.

| Tick completed | Displacement during tick | Velocity carried forward | Position |
| ---: | ---: | ---: | ---: |
| 1 | 0.098 | 0.053508 | 0.098 |
| 2 | 0.151508 | 0.082723368 | 0.249508 |

The closed form gives $u(2+q)=0.249508$. Summing the carried velocities instead would give a different position. The limiting displacement is $u/(1-q)\approx 0.21586$ blocks per tick.

## Vertical player movement

In free flight the player moves by the current vertical velocity, then gravity acts before drag. With retained fraction $r$ and gravity magnitude $h$, the update is $v_{n+1}=r(v_n-h)$. Substituting $b=-rh$ in the claim gives

$$
P_y(n)=P_y(0)+v_0S_r(n)-rh\frac{n-S_r(n)}{1-r}.
$$

The factor $r$ multiplying $h$ distinguishes the player update from the arrow update. A landing or a new jump ends this segment.

### At which tick is the player highest?

On [sheet 31](sources.md#flight-and-geometry) the velocity calculation precedes the height calculation. Put $D=-rh/(1-r)$. The displacement $v_n=D+(v_0-D)r^n$ is negative in the long run. If $v_0>0$, it decreases through zero at the real index

$$
\tau=\frac{\ln(-D/(v_0-D))}{\ln r}.
$$

The first nonpositive step starts at $m=\lceil\tau\rceil$, so the highest sampled position is $P_y(m)$. If $\tau$ is exactly an integer, the step at $m$ is zero and $P_y(m+1)$ ties for the maximum. If $v_0\le0$, the initial height is already a maximum. For example, $v_0=0.42$, $h=0.08$ and $r=0.98$ give $v_5>0$ and $v_6<0$, hence a peak at tick 6.

To find when the player passes a particular height $B$, write $K=(v_0-D)/(1-r)$. Then $B-P_y(0)-K=-Kr^t+Dt$. This is the [Lambert W equation](fixed.md#inverting-with-lambert-w) with base $r$.

[`CSAlgorithmY.tracePlayerPosY`](../../src/main/java/welomehandmeloweh/superinstinct/CSAlgorithmY.java) uses [`PCons`](../../src/main/java/welomehandmeloweh/superinstinct/PCons.java). Despite the field names, `GRAVITY_PLAYER` supplies $r\approx0.98$ and `AIR_RESISTANCE_PLAYER` supplies $h=0.08$. The arrow constants also differ slightly between `PCons.J` (`0.99d`) and `AIR_RESISTANZ` (`0.99f`). Use one consistent set when comparing the algebra with a simulation.

[Next — Heading, drift, and changes of surface](drift.md)
