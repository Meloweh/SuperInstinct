[Mathematics](README.md) / Moving faces

# How to find a crossing that a sign test misses

A single sign test at the beginning and end of a flight can miss **two crossings**. The July notes on moving planes and the October XZ case sketches address this problem. A useful way to organize the cases is to study the difference between the two positions.

## An arrow that overtakes the player and falls behind

Take one horizontal face starting at zero. Use the [walk from rest](motion.md#a-two-tick-check-from-rest) with $u=0.098$ and $q=0.546$. An arrow starts $0.06$ blocks behind the face and travels along the same axis with $w=0.18$ and $j=0.99$.

| Tick | Arrow | Face | Arrow minus face |
| ---: | ---: | ---: | ---: |
| 0 | −0.060000 | 0.000000 | −0.060000 |
| 1 | 0.120000 | 0.098000 | +0.022000 |
| 2 | 0.298200 | 0.249508 | +0.048692 |
| 4 | 0.649272 | 0.626906 | +0.022365 |
| 5 | 0.822179 | 0.832291 | −0.010112 |
| 6 | 0.993357 | 1.042431 | −0.049073 |

The difference is negative at ticks 0 and 6. Yet it crosses zero between 0 and 1, then again between 4 and 5. The smooth interpolation places the crossings at approximately $0.6313$ and $4.7131$ ticks. The maximum separation occurs at $t\approx2.2988$. Splitting there gives two intervals with opposite signs at their endpoints.

## Why two derivatives suffice

On a segment with constant parameters, each [position formula](motion.md) has the form

$$
p(t)=p_0+Dt+(d_0-D)\frac{1-r^t}{1-r}.
$$

Let $A(t)$ denote the arrow coordinate and $B(t)$ one face of the player's box, including its fixed offset from the player. Use $j$ for the arrow's retention and $r$ for the player's retention on this axis. Define

$$
K_A=\frac{d_{A,0}-D_A}{1-j},\qquad
K_B=\frac{d_{B,0}-D_B}{1-r}.
$$

Expanding the two positions gives the signed difference

$$
\begin{aligned}
F(t)&=A(t)-B(t)=C+Lt+Uj^t+Vr^t,\\
C&=A_0-B_0+K_A-K_B,\quad L=D_A-D_B,\\
U&=-K_A,\quad V=K_B.
\end{aligned}
$$

The linear term disappears after two differentiations.

$$
\begin{aligned}
F'(t)&=L+U\ln(j)j^t+V\ln(r)r^t,\\
F''(t)&=U(\ln j)^2j^t+V(\ln r)^2r^t.
\end{aligned}
$$

**Claim.** For $0<j,r<1$ with $j\ne r$ and $UV\ne0$, $F''$ has at most one real zero. Consequently $F'$ has at most two distinct zeros and $F$ at most three.

**Proof.** Divide $F''(t)=0$ by $U(\ln j)^2r^t$ to obtain

$$
\left(\frac{j}{r}\right)^t=-\frac{V(\ln r)^2}{U(\ln j)^2}=R.
$$

The left side is positive and strictly monotone. If $R\le0$ there is no solution. Otherwise its only solution is

$$
t_\ast=\frac{\ln R}{\ln j-\ln r}.
$$

By Rolle's theorem, three distinct zeros of $F'$ would force at least two distinct zeros of $F''$. Four distinct zeros of $F$ would in turn force at least three zeros of $F'$. Both are impossible.

This bound applies **per face and per segment**. A surface change starts another segment. A crossing of one face alone does not establish a collision with the whole box.

### Why the terminal-speed case has at most two crossings

The September page *Schnittpunkte XZ* asks for a sharper bound when the player has reached maximum speed. For constant forward input on one surface, interpret this as the steady state $v_0=qu/(1-q)$. Then $d_{B,0}=v_0+u=u/(1-q)=D_B$. The player's exponential coefficient $K_B$ vanishes.

The difference simplifies to $F(t)=C+Lt+Uj^t$. For nonzero horizontal arrow speed, $F''(t)=U(\ln j)^2j^t$ has a fixed nonzero sign. Thus $F'$ is strictly monotone and can vanish at most once. Three crossings would require two zeros of $F'$ by Rolle's theorem, proving the two-crossing bound. With zero horizontal arrow speed the difference is linear, possibly constant.

This conclusion also holds before steady state whenever the two nonzero coefficients $U$ and $V$ have the same sign. Both terms in $F''$ then have that sign. The example above is one such case.

## Finding all candidate times

1. Restrict the search to the segment $[a,b]$. Split it at $t_\ast$ only if $a<t_\ast<b$.
2. On each resulting piece, $F'$ is monotone. Record zeros at endpoints. Where the signs at the two ends are opposite, bisect $F'$ to find its unique interior zero.
3. Split the original segment at those zeros of $F'$. On each new piece $F$ is monotone. Repeat the endpoint checks and bisection with $F$.
4. Sort and deduplicate the results. A zero at a shared endpoint belongs to both neighboring pieces. A tangency can occur at an extremum without a change of sign.

Bisection keeps the half whose endpoints bracket a root. After $k$ halvings a bracket of width $b-a$ has width $(b-a)/2^k$. For a flat segment, handle a constant zero as an entire interval of contact.

If $j=r$, first combine the exponential coefficients. If either exponential drops out, the second derivative has constant sign unless it vanishes identically. In the latter case $F$ is linear or constant and can be handled directly.

## Two meanings of velocity in the notes

The August sheet *Rekursion richtig* differentiates a formula for the **per-tick displacement**. For a player the displacement on the tick numbered $t=1,2,\ldots$ is

$$
d_{t-1}=v_0q^{t-1}+u\frac{1-q^t}{1-q}.
$$

Differentiating its smooth extension gives

$$
\frac{d}{dt}d_{t-1}=q^t\ln(q)\left(\frac{v_0}{q}-\frac{u}{1-q}\right).
$$

For an arrow displacement indexed as $wj^t$, the corresponding derivative is $wj^t\ln j$. Equating those derivatives gives the logarithmic ratio on the sheet. Shifting the arrow's index to $t-1$ changes the coefficient from $w$ to $w/j$. Align both clocks before comparing them.

For the **smooth position curve**, differentiation instead gives

$$
p'(t)=D-(d_0-D)\frac{\ln r}{1-r}r^t.
$$

At integer $n$, $p(n+1)-p(n)=d_n$ exactly, while $p'(n)$ generally differs from $d_n$. The proof above uses derivatives of the same smooth position curve at every stage. A useful alternative for discrete samples is $F(n+1)-F(n)=d_{A,n}-d_{B,n}$.

## Counting crossings at tick resolution

The proof on [sheet 40](sources.md#moving-planes-and-case-tables) marks a one-tick offset in the step from velocity to position. We can make that step exact using forward differences. Index both displacements by the **start** of their tick and put $\alpha=d_{A,0}-D_A$ and $\beta=d_{B,0}-D_B$. Then

$$
\begin{aligned}
G_n &= F(n+1)-F(n)=L+\alpha j^n-\beta r^n,\\
G_{n+1}-G_n &= \alpha(j-1)j^n-\beta(r-1)r^n.
\end{aligned}
$$

Dividing the second line by the positive number $r^n$ leaves a constant plus a multiple of $(j/r)^n$. This sequence changes sign at most once. Thus $G_n$ has at most two monotone runs, and its nonzero values can change sign at most twice. The sampled positions $F(n)$ have at most three monotone runs.

The straight segments joining successive samples can therefore meet zero in at most three **separate visits**. Count a run of samples at zero as one contact interval. A zero of $G_n$ means the positions have the same separation at $n$ and $n+1$. Only a zero of $F$ itself means contact.

To find a split, solve $G_{t+1}-G_t=0$. For distinct retentions, nonzero $\alpha$ and a positive ratio, the candidate is

$$
t=\frac{\ln\left(\beta(1-r)/(\alpha(1-j))\right)}{\ln j-\ln r}.
$$

Check the neighboring integers within the segment. For example, if the second difference changes sign between indices 6 and 7, $G_7$ is the extremum shared by the two runs. Likewise, opposite signs of $G_6$ and $G_7$ indicate an extremum of $F$ at tick 7. Keep shared endpoints in both searches and deduplicate contacts. If the second difference is identically zero, $G$ is constant.

### Can all three crossings occur?

Yes. Consider a long free fall with the arrow initially one block above a horizontal face. Use $w_y=-0.6$, $v_0=0$, $j=0.99$, $r=0.98$, $g=0.05$ and $h=0.08$. The [two gravity updates](motion.md#vertical-player-movement) give limiting displacements of $-5$ for the arrow and $-3.92$ for the player. Subtraction gives

$$
F(t)=1-1.08t+440(1-0.99^t)-196(1-0.98^t).
$$

| Tick pair | Separation at first tick | Separation at second tick | Arrow crosses |
| --- | ---: | ---: | --- |
| 1–2 | +0.4000 | −0.1656 | Downward |
| 74–75 | −0.1169 | +0.0155 | Upward relative to the falling face |
| 127–128 | +0.1264 | −0.0271 | Downward |

These disjoint brackets prove the bound is attainable for both the smooth curve and straight segments. This is a stress test of the free-flight equations. A landing would end the segment, and an actual hit could end the flight at the first encounter.

The notes also ask which object ends up lower. With these drag and gravity constants, changing the initial heights and velocities changes $C,U,V$ but leaves $L=-1.08$. Since both exponentials tend to zero, $F(t)/t$ tends to $-1.08$. Given uninterrupted free fall, the arrow eventually stays below the face for any finite initial conditions.

## The vertical solver

[`CSAlgorithmY`](../../src/main/java/welomehandmeloweh/superinstinct/CSAlgorithmY.java) splits the relative height at its turning points using the [smooth derivatives](#why-two-derivatives-suffice). It clips each monotone piece to the two Y faces using the [interval rule](intervals.md#turn-roots-into-intervals-on-one-axis). Two pieces that meet inside the box form one visit. A face touched only at an extremum contributes a single instant. Both faces retain their offsets from the supplied player position, which can be at the feet.

For example, consider the [regression test](../../src/test/java/welomehandmeloweh/superinstinct/CollisionTracerTest.java) with a box centered at height 64, half-height about 1.35, initial player velocity 0.42 and an arrow at height 63 moving at −0.2. The arrow starts inside, crosses the lower face during the first tick and visits the box twice more. The old search recorded the first exit as tick 0 and removed it before looking up the third lower-face crossing. The interval search keeps all three visits and their fractional endpoints.

The solver uses elapsed time from the supplied start tick. It converts the resulting spans back to the caller's clock and leaves tick conversion to [`IntersectionHelper`](../../src/main/java/welomehandmeloweh/superinstinct/IntersectionHelper.java). This keeps the search independent of the number of whole ticks in the prediction window.

## Horizontal implementation notes

- [`CSAlgorithm`](../../src/main/java/welomehandmeloweh/superinstinct/CSAlgorithm.java) searches for a turning point of the derivative in `getWendepunktForNormalCase` and then brackets extrema. Its expression `playerVel / q-1` evaluates as $(v/q)-1$. Compare that grouping with the coefficient in the position formula when checking the implementation.
- [`Bisection`](../../src/main/java/welomehandmeloweh/superinstinct/Bisection.java) stops at tick resolution. The fractional roots in the example are reference values for the smooth curve.

[Next — From crossings to hit intervals](intervals.md)
