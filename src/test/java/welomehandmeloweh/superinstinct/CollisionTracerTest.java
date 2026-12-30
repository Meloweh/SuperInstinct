package welomehandmeloweh.superinstinct;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.Test;

import java.util.List;
import java.util.Random;

import static org.junit.Assert.*;

public class CollisionTracerTest {
    private static final Box PLAYER = new Box(-0.3, 64, -0.3, 0.3, 65.8, 0.3).expand(0.45f);
    private static final Box CENTERED = new Box(-0.3, 63.1, -0.3, 0.3, 64.9, 0.3).expand(0.45f);
    private static final double END = 20 + 70 / BowArrowIntersectionTracer.APPROX_WALKING_DIST;
    private static final double EPS = 1e-8;

    private static List<Interval<Double>> moving(double start, double end, double arrowY, double arrowVelocity,
                                                 double playerVelocity, Box box, boolean optimized) {
        return CSAlgorithmY.calculateCollisionY(start, end, arrowVelocity, arrowY, playerVelocity, 64,
                box, optimized).toList().orElseThrow();
    }

    private static void assertVisit(Interval<Double> hit, int firstTick, int lastTick, Direction face) {
        assertEquals(firstTick, Math.floor(hit.getMin()), 0);
        assertEquals(lastTick, Math.floor(hit.getMax()), 0);
        assertEquals(face, hit.getEnteringPlaneName());
    }

    @Test
    public void preservesFirstTickExitAndBothLaterVisits() {
        // Original crash. The lower face is crossed three times, first between ticks 0 and 1.
        for (boolean optimized : new boolean[]{true, false}) {
            List<Interval<Double>> hits = moving(0, END, 63, -0.2, 0.42, CENTERED, optimized);
            assertEquals(3, hits.size());
            assertVisit(hits.get(0), 0, 0, null);
            assertEquals(0, hits.get(0).getMin(), 0);
            assertTrue(hits.get(0).getMax() > 0);
            assertVisit(hits.get(1), 58, 68, Direction.DOWN);
            assertVisit(hits.get(2), 160, 169, Direction.UP);
        }
    }

    @Test
    public void usesActualBoxBoundsWhenPlayerPositionIsAtTheFeet() {
        List<Interval<Double>> hits = moving(0, END, 63, -0.2, 0.42, PLAYER, true);
        assertEquals(2, hits.size());
        assertVisit(hits.get(0), 61, 72, Direction.DOWN);
        assertVisit(hits.get(1), 157, 166, Direction.UP);
    }

    @Test
    public void handlesThreeLowerCrossingsWithNoUpperCrossing() {
        List<Interval<Double>> hits = moving(0, END, 65, -0.35, 0.42, CENTERED, true);
        assertEquals(2, hits.size());
        assertVisit(hits.get(0), 0, 3, null);
        assertVisit(hits.get(1), 88, 127, Direction.DOWN);
    }

    @Test
    public void handlesThreeUpperCrossingsWithNoLowerCrossing() {
        List<Interval<Double>> hits = moving(0, 124, 70, -1, -0.5, CENTERED, false);
        assertEquals(2, hits.size());
        assertEquals(Direction.UP, hits.get(0).getEnteringPlaneName());
        assertEquals(Direction.UP, hits.get(1).getEnteringPlaneName());
        assertEquals(124, hits.get(1).getMax(), 0);
    }

    @Test
    public void shortWindowWithOnlyOneVelocityPiece() {
        List<Interval<Double>> hits = moving(0, 20, 65, -0.5, 0.42, CENTERED, true);
        assertEquals(1, hits.size());
        assertVisit(hits.get(0), 0, 2, null);
    }

    @Test
    public void includesWholeWindowWhenAlreadyInsideAndHandlesDegenerateWindows() {
        for (double end : new double[]{7.25, 7.75, 9.5}) {
            List<Interval<Double>> hits = moving(7.25, end, 64, 0.3, 0.3, PLAYER, true);
            assertEquals(1, hits.size());
            assertEquals(7.25, hits.get(0).getMin(), 0);
            assertEquals(end, hits.get(0).getMax(), 0);
            assertNull(hits.get(0).getEnteringPlaneName());
        }
        assertTrue(moving(5, 4, 64, 0.3, 0.3, PLAYER, true).isEmpty());
        assertTrue(moving(5, 5, 68, 0.3, 0.3, PLAYER, true).isEmpty());
    }

    @Test
    public void exactEndpointContactsSurviveWithNonzeroStartTick() {
        Box box = new Box(0, 64, 0, 1, 66, 1);
        Interval<Double> departure = moving(12, 13, 66, 1.5, 0.5, box, true).get(0);
        assertEquals(12, departure.getMin(), 0);
        assertEquals(12, departure.getMax(), 0);
        assertNull(departure.getEnteringPlaneName());

        Interval<Double> arrival = moving(12, 13, 63, 1.5, 0.5, box, true).get(0);
        assertEquals(13, arrival.getMin(), 0);
        assertEquals(13, arrival.getMax(), 0);
        assertEquals(Direction.DOWN, arrival.getEnteringPlaneName());
    }

    @Test
    public void integerCrossingIsNotTruncatedIntoThePreviousTick() {
        Box box = new Box(0, -1.2, 0, 1, -0.2, 1);
        Interval<Double> hit = CSAlgorithmY.stationary(-0.2, 0, box, 50).getFirst();
        // The first step is exactly -0.2, so the first overlap is tick 1.
        assertEquals(1, hit.getMin().longValue());
        assertEquals(1.0, hit.getMin(), EPS);
    }

    @Test
    public void crossingEntireBoxWithinOneTickStillCounts() {
        Box box = new Box(0, 64, 0, 1, 64.25, 1);
        Interval<Double> hit = moving(7, 8, 65, -1.5, 0.5, box, true).get(0);
        assertTrue(7 < hit.getMin() && hit.getMin() < hit.getMax() && hit.getMax() < 8);
        assertEquals(Direction.UP, hit.getEnteringPlaneName());
    }

    @Test
    public void keepsTangentContactAndJoinsAtAnInteriorApex() {
        double j = BowArrowIntersectionTracer.AIR_RESISTANZ;
        double terminal = -BowArrowIntersectionTracer.ARROW_GRAVITY / (1 - j);
        double velocity = 0.3;
        double peakTick = Math.log(terminal * (1 - j) / ((velocity - terminal) * Math.log(j))) / Math.log(j);
        double peak = BowArrowIntersectionTracer.tracePosY(velocity, 0, peakTick);
        Box touches = new Box(0, peak, 0, 1, peak + 1, 1);
        CollisionFeedback touch = CSAlgorithmY.stationary(velocity, 0, touches, 20);
        assertEquals(peakTick, touch.getFirst().getMin(), EPS);
        assertEquals(peakTick, touch.getFirst().getMax(), EPS);
        assertEquals(Direction.DOWN, touch.getFirst().getEnteringPlaneName());
        assertNull(touch.getSecond());

        Box contains = new Box(0, 0.75, 0, 1, peak + 1, 1);
        CollisionFeedback span = CSAlgorithmY.stationary(velocity, 0, contains, 20);
        assertEquals(3.05, span.getFirst().getMin(), 0.01);
        assertEquals(9.58, span.getFirst().getMax(), 0.01);
        assertNull(span.getSecond());
    }

    @Test
    public void stationaryTargetCanHaveZeroOneOrTwoVisits() {
        Box box = new Box(0, 0.25, 0, 1, 0.5, 1);
        assertTrue(CSAlgorithmY.stationary(-0.1, 0, box, 20).isEmpty());
        CollisionFeedback down = CSAlgorithmY.stationary(-6, 1, box, Double.POSITIVE_INFINITY);
        assertVisit(down.getFirst(), 0, 0, Direction.UP);
        assertNull(down.getSecond());
        CollisionFeedback both = CSAlgorithmY.stationary(0.3, 0, box, 20);
        assertEquals(Direction.DOWN, both.getFirst().getEnteringPlaneName());
        assertEquals(Direction.UP, both.getSecond().getEnteringPlaneName());
        assertTrue(both.getFirst().getMax() < both.getSecond().getMin());
    }

    @Test
    public void stationaryPlayerNeedsOverlapOnZEvenWhenXAndYHit() {
        Vec3d velocity = new Vec3d(1, 0.1, 0.1);
        CollisionFeedback y = CSAlgorithmY.stationary(velocity.y, 65, PLAYER, END);
        for (double z : new double[]{5, -0.4}) {
            CollisionFeedbackXZ xz = BowArrowIntersectionTracer.calculateStationaryXZ(
                    velocity, new Vec3d(-4, 65, z), PLAYER);
            assertVisit(xz.getX().getFirst(), 3, 4, Direction.WEST);
            Interval<Long>[] hits = IntersectionHelper.calcIntervalIntersection(
                    xz.getX().toArray().orElseThrow(), y.toArray().orElseThrow(),
                    xz.getZ().toArray().orElseThrow(), 0d, END);
            assertEquals(z == 5 ? 0 : 1, hits.length);
            if (hits.length == 1) assertEquals(3L, hits[0].getMin().longValue());
        }
    }

    @Test
    public void stationaryAxisAndNegativeZMotionUseTheirOwnBounds() {
        Vec3d velocity = new Vec3d(0, 0, -1);
        CollisionFeedbackXZ xz = BowArrowIntersectionTracer.calculateStationaryXZ(
                velocity, new Vec3d(0, 65, 4), PLAYER);
        assertEquals(Double.POSITIVE_INFINITY, xz.getX().getFirst().getMax(), 0);
        assertVisit(xz.getZ().getFirst(), 3, 4, Direction.SOUTH);
        assertTrue(BowArrowIntersectionTracer.calculateStationaryXZ(
                velocity, new Vec3d(3, 65, 4), PLAYER).getX().isEmpty());
    }

    @Test
    public void predictedIntervalsAgreeWithIndependentTickUpdates() {
        Random random = new Random(151122);
        for (int i = 0; i < 500; i++) {
            double arrowY = 44 + 40 * random.nextDouble();
            double arrowV = -2 + 4 * random.nextDouble();
            double playerV = -2 + 2.5 * random.nextDouble();
            double bottom = PLAYER.minY;
            double top = PLAYER.maxY;
            List<Interval<Double>> hits = moving(0, 350, arrowY, arrowV, playerV, PLAYER, true);
            assertTrue(hits.size() <= 3);
            double previousExit = -1;
            for (Interval<Double> hit : hits) {
                assertTrue(previousExit < hit.getMin());
                assertTrue(hit.getMin() >= 0 && hit.getMax() <= 350 && hit.getMin() <= hit.getMax());
                previousExit = hit.getMax();
            }

            for (int tick = 0; tick <= 350; tick++) {
                boolean predicted = false;
                for (Interval<Double> hit : hits) {
                    if (tick >= hit.getMin() && tick <= hit.getMax()) predicted = true;
                }
                if (predicted != (bottom <= arrowY && arrowY <= top)) {
                    fail("Mismatch on trajectory " + i + " at tick " + tick + " with " + hits);
                }
                arrowY += arrowV;
                arrowV = BowArrowIntersectionTracer.AIR_RESISTANZ * arrowV - BowArrowIntersectionTracer.ARROW_GRAVITY;
                bottom += playerV;
                top += playerV;
                playerV = PCons.GRAVITY_PLAYER * (playerV - PCons.AIR_RESISTANCE_PLAYER);
            }
        }
    }
}
