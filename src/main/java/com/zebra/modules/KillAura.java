package com.zebra.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.Comparator;
import java.util.List;

public final class KillAura {
    public static boolean enabled = false;
    public static double range = 3.0;        // дистанция удара
    public static boolean playersOnly = false;
    public static boolean wallCheck = true;  // не бить сквозь стены
    public static float rotateSpeed = 40f;   // градусов за тик (плавность)
    public static float angleTolerance = 8f; // допуск прицела перед ударом

    private KillAura() {}

    public static void tick(MinecraftClient mc) {
        if (!enabled || mc.player == null || mc.world == null || mc.interactionManager == null) return;
        ClientPlayerEntity player = mc.player;
        if (player.isSpectator() || !player.isAlive() || player.isUsingItem()) return;

        // Поиск ближайшей живой цели
        List<LivingEntity> list = mc.world.getEntitiesByClass(LivingEntity.class,
            player.getBoundingBox().expand(range + 1),
            e -> e != player && e.isAlive() && !e.isSpectator()
                && !(e instanceof ArmorStandEntity)
                && (!playersOnly || e instanceof PlayerEntity)
                && player.distanceTo(e) <= range);
        if (list.isEmpty()) return;
        list.sort(Comparator.comparingDouble(player::distanceTo));
        LivingEntity target = list.get(0);

        // Плавный довод прицела к центру цели
        Vec3d eyes = player.getEyePos();
        Vec3d aim = new Vec3d(target.getX(), target.getY() + target.getHeight() * 0.5, target.getZ());
        float[] rot = rotations(eyes, aim);
        player.setYaw(step(player.getYaw(), rot[0]));
        player.setPitch(MathHelper.clamp(step(player.getPitch(), rot[1]), -90f, 90f));

        // Условия «легит» удара
        if (player.getAttackCooldownProgress(0.5f) < 1.0f) return; // полный кулдаун
        if (player.distanceTo(target) > range) return;
        if (angle(eyes, aim, player) > angleTolerance) return;     // реально смотрим на цель
        if (wallCheck && !visible(mc, player, eyes, aim)) return;  // нет стены между

        mc.interactionManager.attackEntity(player, target);
        player.swingHand(Hand.MAIN_HAND);
    }

    private static float[] rotations(Vec3d from, Vec3d to) {
        double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, h));
        return new float[]{yaw, pitch};
    }

    private static float step(float from, float to) {
        float d = MathHelper.wrapDegrees(to - from);
        return from + MathHelper.clamp(d, -rotateSpeed, rotateSpeed);
    }

    private static float angle(Vec3d eyes, Vec3d aim, ClientPlayerEntity player) {
        Vec3d look = player.getRotationVec(1f);
        Vec3d dir = aim.subtract(eyes).normalize();
        double dot = MathHelper.clamp(look.dotProduct(dir), -1.0, 1.0);
        return (float) Math.toDegrees(Math.acos(dot));
    }

    private static boolean visible(MinecraftClient mc, ClientPlayerEntity player, Vec3d from, Vec3d to) {
        RaycastContext ctx = new RaycastContext(from, to,
            RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player);
        return mc.world.raycast(ctx).getType() == HitResult.Type.MISS;
    }
}
