package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;
import dev.suspicion.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AimAssist extends Module {
    private final DoubleSetting range = add(new DoubleSetting("Range", "Zasieg", 4.5, 2.0, 8.0));
    private final DoubleSetting speed = add(new DoubleSetting("Speed", "Stopien obrotu na tick", 30.0, 5.0, 180.0));

    public AimAssist() {
        super("AimAssist", Category.COMBAT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null || client.currentScreen != null) {
            return;
        }

        LivingEntity target = TargetUtil.findNearest(client, player, range.getValue());
        if (target == null) {
            return;
        }

        Vec3d eyes = player.getEyePos();
        Vec3d targetPoint = target.getEyePos().add(0.0, -0.15, 0.0);
        double dx = targetPoint.x - eyes.x;
        double dy = targetPoint.y - eyes.y;
        double dz = targetPoint.z - eyes.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, horizontal)));
        float maxStep = speed.getValue().floatValue();

        float yawDelta = MathHelper.wrapDegrees(targetYaw - player.getYaw());
        player.setYaw(player.getYaw() + MathHelper.clamp(yawDelta, -maxStep, maxStep));

        float pitchDelta = targetPitch - player.getPitch();
        player.setPitch(MathHelper.clamp(player.getPitch() + MathHelper.clamp(pitchDelta, -maxStep, maxStep), -90.0f, 90.0f));
    }
}
