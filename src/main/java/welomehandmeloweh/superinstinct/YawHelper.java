/**
 * @author Welomeh, Meloweh
 */
package welomehandmeloweh.superinstinct;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class YawHelper {
    private static final double RAD_TO_DEG = 180.0 / Math.PI;

    /**
     * @author Brady, Welomeh, Meloweh
     */
    public static float vecToYaw(Vec3 orig, Vec3 dest) {
        double[] delta = {orig.x - dest.x, orig.y - dest.y, orig.z - dest.z};
        double yaw = Math.atan2(delta[0], -delta[2]);
        return (float) (yaw * RAD_TO_DEG);
    }

    public static Vec3 yawToVec(final float yaw) {
        float f = Mth.cos(-yaw * 0.017453292F - 3.1415927F);
        float f1 = Mth.sin(-yaw * 0.017453292F - 3.1415927F);
        float f2 = -Mth.cos(0);
        float f3 = Mth.sin(0);
        return new Vec3(f1 * f2, f3, f * f2);
    }
}
