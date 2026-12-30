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

package welomehandmeloweh.superinstinct;

import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.*;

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
public final class BowArrowIntersectionTracer {
    public final static double AIR_RESISTANZ = 0.99f;
    public final static double ARROW_GRAVITY = 0.05000000074505806d;

    public static double[] getIntersectionY(double velInit, double yInit, double yCollision) {
        final double a = (yCollision-yInit) * ((1 - AIR_RESISTANZ) * (1 - AIR_RESISTANZ)) - velInit + velInit * AIR_RESISTANZ - ARROW_GRAVITY;
        final double b = -velInit + velInit * AIR_RESISTANZ - ARROW_GRAVITY;
        final double c = ARROW_GRAVITY * AIR_RESISTANZ - ARROW_GRAVITY;
        final Optional<double[]> result = approxTicks(a, b, c);
        if (result.isEmpty()) {
            return new double[] {Double.NaN, Double.NaN};
        }
        return result.get();
    }

    /**
     * Löse eine Gleichung der Form a = (j^t) * b + t * c nach t auf
     * @return approximierte beide t in Ticks
     */
    private static Optional<double[]> approxTicks(final double a, final double b, final double c) {
        final double lamb_arg = (b * Math.pow(AIR_RESISTANZ, a/c) * Math.log(AIR_RESISTANZ)) / c;
        // DebugPrint.println("a: " + a);
        // DebugPrint.println("b: " + b);
        // DebugPrint.println("c: " + c);
        DebugPrint.println("lamb_arg: " + lamb_arg);
        //return new double[] {0, 0};
        if (Double.isNaN(lamb_arg) || Double.isInfinite(lamb_arg)) return Optional.empty();
        final double t_z_0 = a * Math.log(AIR_RESISTANZ) - c * LambertW.branch0(lamb_arg);
        final double t_n = c * Math.log(AIR_RESISTANZ);
        final double t_0 = t_z_0 / t_n;
        // Wenn lamb_arg > 0 ist, dann brauchen wir nur t_0 auszugeben, weil beide Branches das selbe zurückgeben.
        if (Double.compare(lamb_arg, 0) > 0) return Optional.of(new double[] {t_0});
        final double t_z_minus1 = a * Math.log(AIR_RESISTANZ) - c * LambertW.branchNeg1(lamb_arg);
        final double t_minus1 = t_z_minus1 / t_n;
        return Optional.of(new double[] {t_minus1, t_0});
    }

    public static double getIntersectionX(final double velInit, final double xInit, final double xCollision) {
        // With no motion on this axis there is no isolated plane crossing.
        // calculateCollisionXZ tests whether the constant coordinate lies inside.
        if (velInit == 0) return Double.NaN;
        DebugPrint.println("vel: " + velInit + " pos: " + xInit + " col: " + xCollision);
        //final Complex complex = new Complex((((xCollision - xInit) * (AIR_RESISTANZ - 1)) / (velInit)) + 1);
        //final Complex complexLog = complex.log();
        DebugPrint.println("RESULT OF INTERSX: " + Math.log((((xCollision - xInit) * (AIR_RESISTANZ - 1)) / (velInit)) + 1));
        //DebugPrint.println("RESULT OF INTERSX (complex): " + complexLog.getReal());
        //DebugPrint.println("Total result of intersx (complex): " + (complexLog.getReal() / Math.log(AIR_RESISTANZ)));
        return Math.log((((xCollision - xInit) * (AIR_RESISTANZ - 1)) / (velInit)) + 1) / Math.log(AIR_RESISTANZ);
        //return complexLog.getReal() / Math.log(AIR_RESISTANZ);
    }

    public static double getIntersectionZ(final double velInit, final  double zInit, final double zCollision) {
        return getIntersectionX(velInit, zInit, zCollision);
    }

    public static double tracePosY(final double currentVelY, final double currentPosY, final double t) {
        //return             currentPosY * ((1 - Math.pow(AIR_RESISTANZ, t)) / (1 - AIR_RESISTANZ))   - ARROW_GRAVITY * (Math.pow(AIR_RESISTANZ, t) - AIR_RESISTANZ * t + t - 1) / (Math.pow(AIR_RESISTANZ - 1, 2));
        return currentPosY + currentVelY * ((Math.pow(AIR_RESISTANZ, t) - 1)  / (AIR_RESISTANZ  - 1))
                - ARROW_GRAVITY * ((Math.pow(AIR_RESISTANZ, t) - AIR_RESISTANZ * t + t - 1 ) / (Math.pow(AIR_RESISTANZ - 1, 2)));
    }

    // TODO: check that everywhere tracePos X, Y, Z is used correctly with deltaTicks, not absolute ticks
    public static double tracePosX(final double currentVelX, final double currentPosX, final double deltaTick) {
        return currentPosX + currentVelX * ((Math.pow(AIR_RESISTANZ, deltaTick) - 1) / (AIR_RESISTANZ - 1));
    }

    public static double tracePosZ(final double currentVelZ, final double currentPosZ, final double t) {
        return tracePosX(currentVelZ, currentPosZ, t);
    }

    public static CollisionFeedback calculateCollisionY(ArrowEntity arrow, Box playerAABB) {
        return CSAlgorithmY.stationary(arrow.getVelocity().getY(), arrow.getBoundingBox().getCenter().getY(),
                playerAABB, Double.POSITIVE_INFINITY);
    }

    public enum DirXZ {
        X,
        Z
    }

    public static CollisionFeedback calculateCollisionXZ(final double x1, final double x2, final ArrowEntity arrow, final Box playerAABB, final DirXZ dir) {
        double position = dir == DirXZ.X ? arrow.getX() : arrow.getZ();
        return calculateCollisionXZ(x1, x2, position, playerAABB, dir);
    }

    private static CollisionFeedback calculateCollisionXZ(double x1, double x2, double arrowPos, Box playerAABB, DirXZ dir) {
        // order points of time
        // special cases: arrow does not collide with planes --> result either negative number or NaN
        double xmin = Double.NaN;
        double xmax = Double.NaN;
        final CollisionFeedback feedback = new CollisionFeedback();
        Direction enteringPlane = null;
        final double minPos = dir.equals(DirXZ.X) ? playerAABB.minX : playerAABB.minZ;
        final double maxPos = dir.equals(DirXZ.X) ? playerAABB.maxX : playerAABB.maxZ;
        if (Double.isNaN(x1) && Double.isNaN(x2)) {
            if (minPos <= arrowPos && arrowPos <= maxPos) {
                xmin = 0d;
                xmax = Double.POSITIVE_INFINITY;
                DebugPrint.println("Pfeil bewegt sich zwischen minPos und maxPos von " + dir.name() + " ||xmin: " + xmin + "xmax: " + xmax);
            } else {
                DebugPrint.println("Pfeil bewegt sich zwischen nichts" + " ||xmin: " + xmin + "xmax: " + xmax);
            }
        } else if (Double.isNaN(x1) && Double.compare(x2, 0) >= 0) {
            xmin = x2;
            xmax = Double.POSITIVE_INFINITY;
            enteringPlane = dir.equals(DirXZ.X) ? Direction.EAST : Direction.SOUTH;
            DebugPrint.println("Pfeil bewegt sich Richtung max und tauchte innen auf" + " ||xmin: " + xmin + "xmax: " + xmax);
        } else if (Double.isNaN(x1) && Double.compare(x2, 0) < 0) {
            xmin = 0;
            xmax = Double.POSITIVE_INFINITY;
            enteringPlane = null;
            DebugPrint.println("Pfeil taucht in der Mitte auf und bleibt dort" + " ||xmin: " + xmin + "xmax: " + xmax);
        } else if (Double.compare(x1, 0) >= 0 && Double.isNaN(x2)) {
            xmin = x1;
            xmax = Double.POSITIVE_INFINITY;
            enteringPlane = dir.equals(DirXZ.X) ? Direction.WEST : Direction.NORTH;
            DebugPrint.println("Pfeil bewegt sich Richtung min und tauchte innen auf" + " || xmin: " + xmin + "xmax: " + xmax);
        } else if (Double.compare(x1, 0) < 0 && Double.isNaN(x2)) {
            xmin = 0;
            xmax = Double.POSITIVE_INFINITY;
            enteringPlane = null;
            DebugPrint.println("Pfeil taucht in der Mitte auf und bleibt dort" + " || xmin: " + xmin + "xmax: " + xmax);
        } else if (Double.compare(x1, 0) >= 0 && Double.compare(x2, 0) >= 0) {
            DebugPrint.println("Min und max stehen noch vor Pfeil" + " ||xmin: " + xmin + "xmax: " + xmax);
            if (Double.compare(x1, x2) <= 0) {
                xmin = x1;
                xmax = x2;
                enteringPlane = dir.equals(DirXZ.X) ? Direction.WEST : Direction.NORTH;
                DebugPrint.println("Min ist aber näher" + " ||xmin: " + xmin + "xmax: " + xmax);
            } else {
                xmin = x2;
                xmax = x1;
                enteringPlane = dir.equals(DirXZ.X) ? Direction.EAST : Direction.SOUTH;
                DebugPrint.println("Max ist aber näher" + " ||xmin: " + xmin + "xmax: " + xmax);
            }
        } else if (Double.compare(x1, 0) < 0 && Double.compare(x2, 0) < 0) {
            //xmin = Double.NaN; //Already assigned
            //xmax = Double.NaN;
            DebugPrint.println("Alles liegt hinter Pfeil" + " ||xmin: " + xmin + "xmax: " + xmax);
        } else if (Double.compare(x1, 0) < 0 && Double.compare(x2, 0) >= 0) {
            // komisches Bild, oder wir stehen vorm Dispenser
            xmin = 0d;
            xmax = x2;
            DebugPrint.println("Pfeil fliegt auf max zu, hat aber min hinter sich" + " ||xmin: " + xmin + "xmax: " + xmax);
        } else if (Double.compare(x1, 0) >= 0 && Double.compare(x2, 0) < 0) {
            // komisches Bild oder wir stehen vorm Dispenser
            xmin = 0d;
            xmax = x1;
            DebugPrint.println("Pfeil fliegt auf min zu, hat aber max hinter sich" + " ||xmin: " + xmin + "xmax: " + xmax);
        } else if ((Double.compare(x1, 0) < 0 && Double.isNaN(x2)) || (Double.compare(x2, 0) < 0 && Double.isNaN(x1))) {
            xmin = 0d;
            xmax = Double.POSITIVE_INFINITY;
            DebugPrint.println("Pfeil hat alles hinter sich und ist plötzlich aufgetaucht oder verschwunden" + " ||xmin: " + xmin + "xmax: " + xmax);
        }

        if(!Double.isNaN(xmin) && !Double.isNaN(xmax)) {
            feedback.setFirst(new Interval<>(Math.floor(xmin), Math.floor(xmax), enteringPlane));
        }

        DebugPrint.println(dir + " feedback: " + feedback);
        return feedback;
    }

    public static CollisionFeedback calculateCollisionX(ArrowEntity arrow, Box box) {
        return calculateCollisionX(arrow.getVelocity().getX(), arrow.getX(), box);
    }

    public static CollisionFeedback calculateCollisionZ(ArrowEntity arrow, Box box) {
        return calculateCollisionZ(arrow.getVelocity().getZ(), arrow.getZ(), box);
    }

    static CollisionFeedbackXZ calculateStationaryXZ(Vec3d velocity, Vec3d position, Box box) {
        return new CollisionFeedbackXZ(
                calculateCollisionX(velocity.getX(), position.getX(), box),
                calculateCollisionZ(velocity.getZ(), position.getZ(), box));
    }

    private static CollisionFeedback calculateCollisionX(double velocity, double position, Box box) {
        double x1 = getIntersectionX(velocity, position, box.minX);
        double x2 = getIntersectionX(velocity, position, box.maxX);
        return calculateCollisionXZ(x1, x2, position, box, DirXZ.X);
    }

    private static CollisionFeedback calculateCollisionZ(double velocity, double position, Box box) {
        double z1 = getIntersectionZ(velocity, position, box.minZ);
        double z2 = getIntersectionZ(velocity, position, box.maxZ);
        return calculateCollisionXZ(z1, z2, position, box, DirXZ.Z);
    }

    /*private static Interval<Long> calcIntervalIntersection(final Interval<Double> first, final Interval<Double> second) {
        final long min = ((Double)Math.max(first.getMin(), second.getMin())).longValue();
        final long max = ((Double)Math.min(first.getMax(), second.getMax())).longValue();
        final Direction enteringPlane = Double.compare(first.getMin(), second.getMin()) >= 0 ? first.getEnteringPlaneName() : second.getEnteringPlaneName();
        return max < min ? null : new Interval<>(min, max, enteringPlane);
    }

    private static Interval<Long> calcFinalCollisionInterval(final FeedbackXYZ feedback, final boolean firstInterval) {
        final Interval<Double> yInterval = (firstInterval ? feedback.getY().getFirst() : feedback.getY().getSecond());
        if (feedback.getX().getFirst() == null || yInterval == null || feedback.getZ().getFirst() == null) {
            return null;
        } else {
            final Interval<Long> i1 = calcIntervalIntersection(feedback.getX().getFirst(), yInterval);
            return (i1 == null) ? null : calcIntervalIntersection(new Interval<>(i1.getMin().doubleValue(),
                    i1.getMax().doubleValue(), i1.getEnteringPlaneName()), feedback.getZ().getFirst());
        }
    }*/

    private static void printFeed(FeedbackXYZ feedback) {
        CollisionFeedback cx = feedback.getX();
        CollisionFeedback cy = feedback.getY();
        CollisionFeedback cz = feedback.getZ();

        if (cx != null) {
            if (cx.getFirst() != null) {
                DebugPrint.println("////cx first////");
                DebugPrint.println(cx.getFirst().getMin());
                DebugPrint.println(cx.getFirst().getMax());
                DebugPrint.println(cx.getFirst().getEnteringPlaneName());
                DebugPrint.println("////cx////");
            }
            if (cx.getSecond() != null) {
                DebugPrint.println("////cx second////");
                DebugPrint.println(cx.getSecond().getMin());
                DebugPrint.println(cx.getSecond().getMax());
                DebugPrint.println(cx.getSecond().getEnteringPlaneName());
                DebugPrint.println("////cx////");
            }
        }

        if (cy != null) {
            if (cy.getFirst() != null) {
                DebugPrint.println("////cy first////");
                DebugPrint.println(cy.getFirst().getMin());
                DebugPrint.println(cy.getFirst().getMax());
                DebugPrint.println(cy.getFirst().getEnteringPlaneName());
                DebugPrint.println("////cy////");
            }
            if (cy.getSecond() != null) {
                DebugPrint.println("////cy second////");
                DebugPrint.println(cy.getSecond().getMin());
                DebugPrint.println(cy.getSecond().getMax());
                DebugPrint.println(cy.getSecond().getEnteringPlaneName());
                DebugPrint.println("////cy////");
            }
        }

        if (cz != null) {
            if (cz.getFirst() != null) {
                DebugPrint.println("////cz first////");
                DebugPrint.println(cz.getFirst().getMin());
                DebugPrint.println(cz.getFirst().getMax());
                DebugPrint.println(cz.getFirst().getEnteringPlaneName());
                DebugPrint.println("////cz////");
            }
            if (cz.getSecond() != null) {
                DebugPrint.println("////cz second////");
                DebugPrint.println(cz.getSecond().getMin());
                DebugPrint.println(cz.getSecond().getMax());
                DebugPrint.println(cz.getSecond().getEnteringPlaneName());
                DebugPrint.println("////cz////");
            }
        }
    }

    public static TraceResult getTraceResultFromFeedback(final CollisionFeedback feedbackX,
                                                          final CollisionFeedback feedbackY,
                                                          final CollisionFeedback feedbackZ,
                                                          final ArrowEntity arrow,
                                                          final Box box,
                                                          final double startTick, final double endTick) {
        //final FeedbackXYZ feedback = new FeedbackXYZ(feedbackX, feedbackY, feedbackZ);
        //final Interval<Long> first = calcFinalCollisionInterval(feedback, true);
        //final Interval<Long> second = calcFinalCollisionInterval(feedback, false);
        //return new TraceResult(first, second, arrow, box);
        if (feedbackX.isEmpty() || feedbackY.isEmpty() || feedbackZ.isEmpty()) {
            DebugPrint.println("NO INTERSECTION WITH X AND Y AND Z.");
            if (feedbackX.isEmpty()) DebugPrint.println("feedbackX is empty"); else DebugPrint.println("feedbackX: " + feedbackX.toString());
            if (feedbackY.isEmpty()) DebugPrint.println("feedbackY is empty"); else DebugPrint.println("feedbackY: " + feedbackY.toString());
            if (feedbackZ.isEmpty()) DebugPrint.println("feedbackZ is empty"); else DebugPrint.println("feedbackZ: " + feedbackZ.toString());
            return new TraceResult(null, null, arrow, box);
        } else {
            if (feedbackX.isEmpty()) DebugPrint.println("feedbackX is empty"); else DebugPrint.println("feedbackX: " + feedbackX.toString());
            if (feedbackY.isEmpty()) DebugPrint.println("feedbackY is empty"); else DebugPrint.println("feedbackY: " + feedbackY.toString());
            if (feedbackZ.isEmpty()) DebugPrint.println("feedbackZ is empty"); else DebugPrint.println("feedbackZ: " + feedbackZ.toString());
        }

        final Interval<Long>[] res = IntersectionHelper.calcIntervalIntersection(
                feedbackX.toArray().get(),//TODO: ERROR: No value present
                feedbackY.toArray().get(),//TODO: ERROR: No value present
                feedbackZ.toArray().get(), startTick, endTick); //TODO: ERROR: java.util.NoSuchElementException: No value present # ERROR: Pfeil fliegt auf max zu, hat aber min hinter sich ||xmin: 0.0xmax: NaN
        DebugPrint.println("Len of res: " + res.length);
        if (res.length > 3) throw new IllegalStateException("more than 3 intervals??");
        DebugPrint.println("<= 3");
        if (res.length > 2) return new TraceResult(res[0], res[1], res[2], arrow, box);
        DebugPrint.println("<= 2");
        if (res.length > 1) return new TraceResult(res[0], res[1], arrow, box);
        DebugPrint.println("<= 1");
        if (res.length > 0) return new TraceResult(res[0], null, arrow, box);
        DebugPrint.println("= 0");
        return new TraceResult(null, null, arrow, box);
        //TODO essential: abrunden der Intervalle erst nach bestimmen der entering plane (sonst wissen wir bei gleichem gerundeten Eintrittstick nicht, wo wir den Blockier-Block setzen müssen)
    }

    public static TraceResult calculateCollision(final ArrowEntity arrow, final BlockPos pos, final CollisionFeedback feedbackY) {
        Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
        return getTraceResultFromFeedback(calculateCollisionX(arrow, box), feedbackY, calculateCollisionZ(arrow, box), arrow, box, 0d, 200d);
        /*final FeedbackXYZ feedback = new FeedbackXYZ(calculateCollisionX(arrow, box), feedbackY, calculateCollisionZ(arrow, box));
        final Interval<Long> first = calcFinalCollisionInterval(feedback, true);
        final Interval<Long> second = calcFinalCollisionInterval(feedback, false);
        return new TraceResult(first, second, arrow, box);*/
    }

    public static final double APPROX_WALKING_DIST = 0.21585d;

    public static TraceResult calculateCollision(final ArrowEntity arrow, final Box playerAABB, final Vec3d manualPlayerVel, final Vec3d playerStartPos, final Vec3d target, final World world, final SimMovementState sms) {
        try {
            DebugPrint.println("playerStartPos: " + playerStartPos.toString());
            final float yaw = YawHelper.vecToYaw(playerStartPos, target);
            DebugPrint.println("Target: " + target.toString());
            DebugPrint.println("yaw:" + yaw);

            final double dist = playerStartPos.distanceTo(target);
            final double endTick = dist / APPROX_WALKING_DIST + 20;

            DebugPrint.println("dist: " + dist);
            DebugPrint.println("endTick: " + endTick);

            return calculateCollision(arrow, playerAABB, manualPlayerVel, endTick, yaw, playerStartPos, world, sms, target);
        } catch (IllegalStateException e) {
            DebugPrint.println(e);
        }
        return null;
    }

    public static TraceResult calculateCollision(final ArrowEntity arrow, final Box playerAABB, final Vec3d manualPlayerVel,
                                                 final double endTick, final float yaw, final Vec3d playerStartPos,
                                                 final World world, final SimMovementState sms, final Vec3d target) {
        final Box expandedPlayerAABB = playerAABB.expand(0.45f);
        final Vec3d arrowVelocity = arrow.getVelocity();
        final Vec3d arrowPosition = arrow.getPos();
        final Vec3d arrowCenter = arrow.getBoundingBox().getCenter();

        final boolean movingY = sms != SimMovementState.SIM_STAND && Math.abs(manualPlayerVel.getY()) > 0.1;
        final CollisionFeedback y = movingY
                ? CSAlgorithm.calculateCollisionsY(0, endTick, arrowVelocity, arrowCenter,
                        manualPlayerVel, playerStartPos, expandedPlayerAABB, true)
                : CSAlgorithmY.stationary(arrowVelocity.getY(), arrowCenter.getY(), expandedPlayerAABB, endTick);

        final boolean movingXZ = sms == SimMovementState.SIM_MOVE || (sms != SimMovementState.SIM_STAND
                && (Math.abs(manualPlayerVel.getX()) >= 0.003 || Math.abs(manualPlayerVel.getZ()) >= 0.003));
        final CollisionFeedbackXZ xz = movingXZ
                ? CSAlgorithm.calculateCollisionsXZ(endTick, new VecXZ(arrowVelocity), new VecXZ(arrowPosition),
                        Optional.of(new VecXZ(manualPlayerVel)), playerStartPos, expandedPlayerAABB, yaw, world, target)
                : calculateStationaryXZ(arrowVelocity, arrowPosition, expandedPlayerAABB);

        return getTraceResultFromFeedback(xz.getX(), y, xz.getZ(), arrow, playerAABB, 0, endTick);
    }
}
