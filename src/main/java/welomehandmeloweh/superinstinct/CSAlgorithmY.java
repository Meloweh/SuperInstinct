/**
 * @author Welomeh, Meloweh
 */

package welomehandmeloweh.superinstinct;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * SuperInstinct is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * SuperInstinct is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with SuperInstinct.  If not, see <https://www.gnu.org/licenses/>.
 *
 * Copyright (C) 2023 MelowehAndWelomeh
 */
public class CSAlgorithmY {
    private static final double J = BowArrowIntersectionTracer.AIR_RESISTANZ;
    private static final double R = PCons.GRAVITY_PLAYER;
    private static final double LOG_J = Math.log(J);
    private static final double LOG_R = Math.log(R);
    private static final double ARROW_TERMINAL = -BowArrowIntersectionTracer.ARROW_GRAVITY / (1 - J);
    private static final double PLAYER_TERMINAL = -R * PCons.AIR_RESISTANCE_PLAYER / (1 - R);
    private static final double FACE_EPSILON = 1e-10; // blocks, for roundoff at a turning point
    private static final double TICK_EPSILON = 1e-10;

    public static double tracePlayerPosY(double currentVelY, double currentPosY, double deltaTick) {
        return currentPosY + PLAYER_TERMINAL * deltaTick
                - (currentVelY - PLAYER_TERMINAL) * Math.expm1(LOG_R * deltaTick) / (1 - R);
    }

    /**
     * Positions and box bounds are observed at startTick. Return absolute, closed time intervals.
     * Both values of the legacy optimized flag now use the same search.
     */
    public static CollisionFeedback calculateCollisionY(double startTick, double endTick, double arrowVel,
                                                        double arrowPos, double playerVel, double playerStartPos,
                                                        Box playerAABB, boolean optimized) {
        // The entity position can be at the feet. Preserve the actual offsets of both faces.
        Motion motion = new Motion(arrowPos - playerStartPos, ARROW_TERMINAL - PLAYER_TERMINAL,
                (arrowVel - ARROW_TERMINAL) / (1 - J), (playerVel - PLAYER_TERMINAL) / (1 - R));
        return motion.intervals(startTick, endTick, playerAABB.minY - playerStartPos, playerAABB.maxY - playerStartPos);
    }

    static CollisionFeedback stationary(double arrowVel, double arrowPos, Box box, double endTick) {
        Motion motion = new Motion(arrowPos, ARROW_TERMINAL, (arrowVel - ARROW_TERMINAL) / (1 - J), 0);
        return motion.intervals(0, endTick, box.minY, box.maxY);
    }

    // Relative height from the two geometric sums. See docs/math/moving.md.
    private record Motion(double initial, double slope, double arrow, double player) {
        double height(double t) {
            return initial + slope * t - arrow * Math.expm1(LOG_J * t) + player * Math.expm1(LOG_R * t);
        }

        double derivative(double t) {
            return slope - arrow * LOG_J * Math.exp(LOG_J * t) + player * LOG_R * Math.exp(LOG_R * t);
        }

        CollisionFeedback intervals(double start, double end, double lower, double upper) {
            // Each (1 - retention^t) lies in [0,1]. Once even this upper bound is below
            // the box, the arrow cannot return. This also handles the unbounded stationary API.
            double lastPossible = (initial - lower + Math.max(arrow, 0) + Math.max(-player, 0)) / -slope;
            double duration = Math.min(end - start, lastPossible);
            if (!Double.isFinite(start) || !Double.isFinite(duration) || duration < 0) {
                return new CollisionFeedback();
            }

            // The second derivative has at most one zero. On either side the first
            // derivative is monotone, so at most one turning point lies in each part.
            List<Double> cuts = new ArrayList<>(4);
            cuts.add(0.0);
            double split = 0;
            if (arrow != 0 && Math.signum(arrow) == Math.signum(player)) {
                double ratio = (player * LOG_R * LOG_R) / (arrow * LOG_J * LOG_J);
                double inflection = Math.log(ratio) / (LOG_J - LOG_R);
                if (inflection > 0 && inflection < duration) {
                    addTurningPoint(cuts, 0, inflection);
                    split = inflection;
                }
            }
            addTurningPoint(cuts, split, duration);
            cuts.add(duration);

            List<Interval<Double>> hits = new ArrayList<>(3);
            for (int i = 1; i < cuts.size(); i++) {
                clip(hits, start, end, cuts.get(i - 1), cuts.get(i), lower, upper);
            }
            return CollisionFeedback.ofList(hits);
        }

        private void addTurningPoint(List<Double> cuts, double a, double b) {
            double left = derivative(a);
            double right = derivative(b);
            if ((left < 0 && right > 0) || (left > 0 && right < 0)) {
                cuts.add(bisect(this::derivative, 0, a, b, left < right));
            }
        }

        // A monotone piece can visit the closed slab only once, including a single-point touch.
        private void clip(List<Interval<Double>> hits, double start, double end,
                          double a, double b, double lower, double upper) {
            double from = snapToFace(height(a), lower, upper);
            double to = snapToFace(height(b), lower, upper);
            if (Math.max(from, to) < lower || Math.min(from, to) > upper) return;

            double enter = a;
            double exit = b;
            Direction face = null;
            if (from < lower) {
                enter = to == lower ? b : bisect(this::height, lower, a, b, true);
                face = Direction.DOWN;
            } else if (from > upper) {
                enter = to == upper ? b : bisect(this::height, upper, a, b, false);
                face = Direction.UP;
            }
            if (to < lower) {
                exit = from == lower ? a : bisect(this::height, lower, a, b, false);
            } else if (to > upper) {
                exit = from == upper ? a : bisect(this::height, upper, a, b, true);
            }

            // Adjacent pieces can share an extremum inside the box. Keep the original entry face.
            double entryTime = absoluteTick(start, end, enter);
            double exitTime = absoluteTick(start, end, exit);
            if (!hits.isEmpty() && hits.get(hits.size() - 1).getMax() >= entryTime) {
                Interval<Double> previous = hits.remove(hits.size() - 1);
                entryTime = previous.getMin();
                face = previous.getEnteringPlaneName();
            }
            hits.add(new Interval<>(entryTime, exitTime, face));
        }
    }

    // An exact tick can evaluate to e.g. 0.9999999999999991. Truncating that would
    // move contact a whole tick earlier. Preserve fractional window endpoints.
    private static double absoluteTick(double start, double end, double elapsed) {
        if (elapsed == 0) return start;
        if (elapsed == end - start) return end;
        double tick = start + elapsed;
        double nearest = Math.rint(tick);
        if (Math.abs(tick - nearest) <= TICK_EPSILON) tick = nearest;
        return Math.max(start, Math.min(end, tick));
    }

    private static double snapToFace(double value, double lower, double upper) {
        if (Math.abs(value - lower) <= FACE_EPSILON) return lower;
        if (Math.abs(value - upper) <= FACE_EPSILON) return upper;
        return value;
    }

    // Only called on a bracketed, monotone piece. Retain the fraction of a tick until
    // IntersectionHelper converts all axes to tick periods.
    private static double bisect(DoubleUnaryOperator function, double target, double lo, double hi, boolean increasing) {
        for (int i = 0; i < 64; i++) {
            double mid = lo + (hi - lo) / 2;
            if (mid == lo || mid == hi) break;
            double value = function.applyAsDouble(mid);
            if (value == target) return mid;
            if ((value < target) == increasing) lo = mid;
            else hi = mid;
        }
        return lo + (hi - lo) / 2;
    }
}
