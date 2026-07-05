package welomehandmeloweh.superinstinct;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = SuperInstinctMod.MOD_ID, value = Dist.CLIENT)
final class SuperInstinctClientEvents {
    private static int tickCounter;

    private SuperInstinctClientEvents() {
    }

    @SubscribeEvent
    static void onClientTick(final ClientTickEvent.Post event) {
        final Minecraft minecraft = Minecraft.getInstance();
        final ClientLevel level = minecraft.level;
        final LocalPlayer player = minecraft.player;
        if (level == null || player == null || ++tickCounter % 5 != 0) {
            return;
        }

        for (final Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof Arrow arrow) || arrow.isNoPhysics()) {
                continue;
            }

            final TraceResult result = BowArrowIntersectionTracer.calculateCollision(
                    arrow,
                    player.getBoundingBox(),
                    Vec3.ZERO,
                    200.0d,
                    player.getYRot(),
                    player.position(),
                    level,
                    SimMovementState.SIM_STAND,
                    player.position()
            );
            if (result != null && result.willPiercePlayer()) {
                SuperInstinctMod.LOGGER.info(result.toAlertMsg(0));
                player.connection.sendChat("ouch!");
            }
        }
    }
}
