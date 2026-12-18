package dev.visualclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Мгновенно поворачивает прицел на ближайшую цель выбранного типа. */
public final class Killer {
    public static void tick(MinecraftClient mc) {
        if (!Module.KILLER.enabled || mc.player == null || mc.world == null || mc.currentScreen != null) return;
        ClientPlayerEntity me = mc.player;

        Entity best = null;
        double bestDist = Config.KILLER_RANGE * Config.KILLER_RANGE;
        for (Entity e : mc.world.getEntities()) {
            if (e == me || !e.isAlive() || !matches(e)) continue;
            double d = me.squaredDistanceTo(e);
            if (d < bestDist && me.canSee(e)) {
                bestDist = d;
                best = e;
            }
        }
        if (best == null) return;

        Vec3d eye = me.getEyePos();
        Vec3d to = best.getBoundingBox().getCenter();
        double dx = to.x - eye.x, dy = to.y - eye.y, dz = to.z - eye.z;
        float yaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90f;
        float pitch = (float) -(MathHelper.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI);
        me.setYaw(yaw);
        me.setPitch(MathHelper.clamp(pitch, -90f, 90f));
    }

    private static boolean matches(Entity e) {
        boolean player = e instanceof PlayerEntity p && !p.isSpectator();
        boolean animal = e instanceof AnimalEntity;
        return switch (Config.killerMode) {
            case 0 -> player;
            case 1 -> animal;
            default -> player || animal;
        };
    }
}
