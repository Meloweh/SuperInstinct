[Mathematics](README.md) / Geometry between ticks

# Can an arrow hit between two ticks?

Yes. In this example both sampled positions are outside the target. During the tick the arrow spends **40% of the step inside** its horizontal footprint. To decide whether it hits, we still need its height during that same interval.

![Top view of a segment from (0.5, 0.25) to (3.5, 1.75). It enters the box at 30% of the step, touches a grid corner halfway through and exits at 70%.](figures/segment.svg)

The January notes separate two questions. Which objects could the arrow reach during this step? At what fraction of the step does it first meet one of them?

## Test a whole step

Let $A_0,A_1$ be the two arrow positions and $P_0,P_1$ the two player positions for **one tick**. Assume straight motion between samples and fixed box dimensions. Subtract the player's motion to make the box stationary. At fraction $s$ of the step the relative position is

$$
R(s)=R_0+s d,\qquad
R_0=A_0-P_0,\qquad d=(A_1-A_0)-(P_1-P_0),\qquad 0\le s\le1.
$$

On an axis with box limits $l,h$, the arrow can only visit coordinates from $R_0+\min(0,d)$ to $R_0+\max(0,d)$. If this range misses $[l,h]$ on any axis, reject the box. This is the directional expansion drawn on [sheet 28](sources.md#flight-and-geometry). For a moving box with initial limits $l,h$ and translation $d$, the corresponding swept bounds are $l+\min(0,d)$ and $h+\max(0,d)$.

For candidates that survive, solve $l\le R_0+sd\le h$ on each axis.

- When $d\ne0$, sort $(l-R_0)/d$ and $(h-R_0)/d$ to get the entry and exit fractions. Sorting handles travel in either direction.
- When $d=0$, keep the entire step if $R_0$ lies inside the slab. Otherwise the shot misses.
- [Intersect the three intervals](intervals.md#intersect-the-three-axes) with $[0,1]$. The first surviving fraction gives the first contact.

In the figure, $X(s)=0.5+3s$ and $Z(s)=0.25+1.5s$ in the target frame.

| Axis | Box limits | Fractions inside |
| --- | --- | --- |
| X | $[1.4,2.6]$ | $[0.3,0.7]$ |
| Z | $[0.4,1.6]$ | $[0.1,0.9]$ |

If Y overlaps on $[0.5,0.8]$, the hit lasts from $0.5$ to $0.7$. If Y overlaps only on $[0.75,1]$, every axis passes the initial range test but the shot misses.

For a fixed arrow size, expand the target by the arrow's half-extents on each axis and test the arrow center. This is exact for two axis-aligned boxes. For several targets, compare entry fractions. Along a single nonzero world-space segment the squared distance to contact is $s^2\Vert A_1-A_0\Vert^2$, which gives the same ordering.

## Why the top view is a line

Both horizontal components of the [arrow motion](motion.md#arrow-flight) share the same factor.

$$
(X(t),Z(t))=(X_0,Z_0)+S_j(t)(w_x,w_z),\qquad
0\le S_j(t)<\frac1{1-j}.
$$

Eliminating $S_j(t)$ gives $w_x(Z-Z_0)=w_z(X-X_0)$. This form also works for a vertical line in the XZ plot. With both velocities zero the projection is a point. Drag limits the reachable part of the ray. A point on the infinite line can be behind the arrow or beyond its limiting position.

A straight top view lets us list candidate blocks without computing flight time for each one. The player can [drift off a straight line](drift.md), so the argument for the arrow does not automatically apply to the player.

### Which grid cells does the line touch?

For a segment of horizontal length $L$ and displacement $(\Delta x,\Delta z)$, the distances **along the line** between successive grid planes are

$$
\delta_X=\frac{L}{|\Delta x|},\qquad \delta_Z=\frac{L}{|\Delta z|}.
$$

One block of X travel takes $1/|\Delta x|$ of the segment, which proves the first expression. The second follows by exchanging the axes. Ignore an axis with zero displacement when looking for the next crossing.

Start in the cell containing the initial point. Multiply each stride by the distance on its axis to the first grid plane ahead. Step across the nearer plane, add that axis's stride to its next crossing distance and repeat until the end. In the figure the segment crosses $X=1$, then passes exactly through $(2,1)$, then crosses $X=3$.

At a tie, step across **both** planes. If touching a corner counts, include the two side neighbors as well as the diagonal cell. A segment that follows a grid line also touches both sides under this convention. Choosing a single representative cell per column can lose candidates. These are useful checks for [`FloatingPointBresenham`](../../src/main/java/welomehandmeloweh/superinstinct/FloatingPointBresenham.java), whose two methods use different stepping rules.

### Rotating around the target

The rotation sketches on sheets 34 and 35 use the XZ plane with X to the right and Z up. To rotate a point $p$ counterclockwise about $c$, use

$$
p'=c+R_\theta(p-c),\qquad
R_\theta=\begin{pmatrix}\cos\theta&-\sin\theta \\ \sin\theta&\cos\theta\end{pmatrix}.
$$

At $45^\circ$, $(2.5,1.5)$ relative to the center becomes $(1/\sqrt2,4/\sqrt2)$. The inverse is $R_{-\theta}=R_\theta^\mathsf{T}$. Rotate by the negative of a box's orientation to test the segment in the box's local axes. Rotating a ray alone while leaving the original world-axis bounds unchanged can change the answer.

The short coordinate swap on sheet 42 is the special case $R_{-90^\circ}(x,z)=(z,-x)$. Its dot product with $(x,z)$ is zero, so it also gives a perpendicular direction for the [drift proof](drift.md#a-monotonicity-proof).

## How far does the smooth curve stray from the segment?

The June interpolation sheet starts this calculation. We can finish it by factoring out the only nonlinear term in the [flight equation](motion.md#arrow-flight). For initial velocity vector $w$, set

$$
D=(0,-g/(1-j),0),\qquad K=\frac{w-D}{1-j},\qquad
A(t)=A(0)+Dt+K(1-j^t).
$$

For $a\le t\le b$ with $a<b$, put $u=(t-a)/(b-a)$ and join the two endpoint positions by $C(t)=(1-u)A(a)+uA(b)$. The constant and linear terms cancel exactly.

$$
A(t)-C(t)=K E(t),\qquad E(t)=(1-u)j^a+uj^b-j^t.
$$

The function $j^t$ is convex, so its chord lies above it and $E(t)\ge0$. At the maximum, $E'(t)=0$ gives

$$
t_\ast=\frac{\ln\left((j^b-j^a)/((b-a)\ln j)\right)}{\ln j}.
$$

For a bound that avoids finding $t_\ast$, let $M=j^a(\ln j)^2$. The function $M(t-a)(b-t)/2-E(t)$ has second derivative $-M+j^t(\ln j)^2\le0$ and vanishes at both ends. Concavity makes it nonnegative throughout. The quadratic attains its maximum at the midpoint, so

$$
\Vert A(t)-C(t)\Vert \le\frac{\Vert K\Vert j^a(\ln j)^2}{8}(b-a)^2.
$$

Halving the step length reduces this bound by at least a factor of four. It bounds the difference between two interpolation choices. The tick recurrence determines the endpoints, and the collision test determines which path to use between them.

[Return to the mathematical guide](README.md) · [Legacy source index](sources.md)
