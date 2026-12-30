[Mathematics](README.md) / Face crossings

# When does the arrow cross a plane?

The December 2021 notes start with the parabola of an ideal projectile. In that model horizontal speed is constant. In the game's tick model each step retains a fraction $j$ of the preceding horizontal speed. That change turns the horizontal crossing calculation into a logarithm and the vertical one into a two-branch problem.

We use the [motion formulas](motion.md) with $0<j<1$. Extending $j^n$ to $j^t=\exp(t\ln j)$ gives a smooth curve through the tick positions. A fractional time locates a crossing on that curve. The recurrence itself specifies only the integer samples.

## A fixed X or Z face

Let $A_0$ be the initial coordinate, $w$ the arrow's velocity on this axis, and $B$ the coordinate of the face. Equating the positions gives

$$
A_0+w\frac{1-j^t}{1-j}=B
\quad\Longrightarrow\quad
j^t=1+\frac{(j-1)(B-A_0)}{w}.
$$

Call the right side $R$. For $w\ne0$, a finite crossing at $t\ge0$ exists exactly when $0<R\le1$. Then

$$
t=\frac{\ln R}{\ln j}.
$$

The solution is unique because $j^t$ strictly decreases. At $R=0$ the arrow approaches the face asymptotically. At $R=1$ it starts on the face. If $w=0$, test $A_0=B$ directly. The coordinate either stays on the face or never meets it.

For $A_0=0$, $w=2$ and $j=0.99$, the face at $B=3.98$ is reached after two ticks. The face at $B=200$ is the limiting position.

## A fixed Y face

An arrow can cross the same horizontal plane on ascent and descent. Take the [three-tick example](motion.md#arrow-flight) and put the plane $0.75$ blocks above launch.

![The height curve crosses 0.75 blocks at 3.05 and 9.58 ticks. Whole-tick samples straddle both crossings.](figures/height.svg)

The arrow is above the plane at integer ticks 4 through 9. The two crossings bracket that time span. Keeping just the first root would lose the exit.

### Reducing the equation

Let $k=1-j$, $g>0$ be the gravity magnitude, $w$ the initial vertical velocity, and $\Delta=B-A_y(0)$. Multiply the vertical displacement formula by $k^2$.

$$
\begin{aligned}
k^2\Delta
&=wk(1-j^t)-g(kt-1+j^t)\\
&=(wk+g)(1-j^t)-gkt.
\end{aligned}
$$

The *Y-Richtung* sheet arranges the result as $a=bj^t+ct$. In the notation of [`getIntersectionY`](../../src/main/java/welomehandmeloweh/superinstinct/BowArrowIntersectionTracer.java),

$$
a=k^2\Delta-wk-g,\qquad b=-wk-g,\qquad c=-gk.
$$

### Inverting with Lambert W

By definition, $W(z)e^{W(z)}=z$. To get that form, write $\lambda=\ln j$ and $s=\lambda(a/c-t)$. Then

$$
\begin{aligned}
a-ct &= b e^{\lambda t},\\
s &= \frac{b\lambda}{c} e^{\lambda a/c-s},\\
s e^s &= \frac{b\lambda}{c} e^{\lambda a/c}=z.
\end{aligned}
$$

Every real solution therefore has the form

$$
t=\frac{a}{c}-\frac{W(z)}{\lambda}.
$$

The number of answers follows by differentiating $s e^s$. Its derivative is $(1+s)e^s$, so the function decreases to $-1/e$ at $s=-1$ and increases thereafter. On the left it approaches zero from below.

| Argument | Finite real solutions before filtering by time |
| --- | --- |
| $z<-1/e$ | None |
| $z=-1/e$ | One repeated root where the two branches meet |
| $-1/e<z<0$ | Two roots, from $W_{-1}$ and $W_0$ |
| $z\ge0$ | One root, from $W_0$ |

Discard roots outside the prediction window, sort the remaining times, and count a repeated root once. A tangency touches the plane without changing sides. For the plotted example the roots are approximately $3.050672$ and $9.579606$ ticks. Substituting either into the height formula gives $0.75$.

## The same equation for a moving face

The January notes also consider a player moving at constant speed. Let the horizontal face start at $B_0$ and move at signed speed $U$. Substitution gives

$$
A_0+\frac{w}{k}(1-j^t)=B_0+Ut
\quad\Longleftrightarrow\quad
B_0-A_0-\frac{w}{k}=-\frac{w}{k}j^t-Ut.
$$

Here $a=B_0-A_0-w/k$, $b=-w/k$ and $c=-U$. The same inversion works for $U\ne0$. At $U=0$ the direct logarithm avoids division by zero. A player accelerating under friction introduces a second exponential, which motivates the [moving-face method](moving.md).

## When does the player reach a block edge?

The inverse problem on [sheet 55](sources.md#player-motion-and-drift) is useful for detecting a change of surface. The player moves under constant input $u$ until reaching a fixed coordinate $B$. Take $u$ with its sign on the chosen axis. Write the [horizontal position](motion.md#horizontal-player-movement) as

$$
P(t)=P_0+Dt+K(1-q^t),\qquad
D=\frac{u}{1-q},\qquad K=\frac{v_0+u-D}{1-q}.
$$

Then $P(t)=B$ is $a=bq^t+ct$ with $a=B-P_0-K$, $b=-K$ and $c=D$. Use the same Lambert W formula with $\lambda=\ln q$. If the player starts by sliding against the input, **both roots can matter**.

For example, set $P_0=0$, $q=0.5$, $u=0.1$ and $v_0=-0.3$. The first three displacements are $-0.2$, $0$ and $0.1$. The smooth curve reaches $B=-0.2$ at both $t=1$ and $t=2$. A straight segment between these two tick positions lies on the boundary for the entire tick. Check the [surface rules](drift.md#what-changes-on-a-new-surface) at the first encounter before predicting any further.

For $D=0$, use the horizontal logarithm with $w=v_0$ and retention $q$. For $K=0$, the player moves at constant speed $D$. If both vanish, compare $P_0$ with $B$ directly.

## Implementation notes

[`LambertW`](../../src/main/java/welomehandmeloweh/superinstinct/LambertW.java) provides the two real branches for `BowArrowIntersectionTracer.getIntersectionY`. The defense code uses this helper for individual planes. For a whole box, [`CSAlgorithmY.stationary`](../../src/main/java/welomehandmeloweh/superinstinct/CSAlgorithmY.java) uses the [same interval search](moving.md#the-vertical-solver) as a moving target, with the player displacement set to zero. A fast descending arrow can have just one crossing per face.

For a stationary player, [`calculateStationaryXZ`](../../src/main/java/welomehandmeloweh/superinstinct/BowArrowIntersectionTracer.java) applies the horizontal proof separately using each coordinate's position, velocity and bounds. If the arrow has zero velocity on one axis, it stays inside or outside that slab for the whole window.

[Next — Moving faces and bisection](moving.md)
