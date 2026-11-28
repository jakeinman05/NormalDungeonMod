package net.poob22.normaldm.common.client.events;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.poob22.normaldm.common.server.movement.MovementController;

import static net.poob22.normaldm.NormalDungeonMod.MODID;

@Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
public class ClientMovementEvents {
    private static boolean wasSprinting = false;

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        LocalPlayer player = Minecraft.getInstance().player;

        if(player == null) {
            wasSprinting = false;
            return;
        }

        boolean sprinting = player.isSprinting();

        if(sprinting && !wasSprinting) {
            Vec3 direction = getInputDirection(player);

            MovementController.applySprintKickOff(player, direction);
        }

        wasSprinting = sprinting;
    }

    private static Vec3 getInputDirection(LocalPlayer player) {
        float forward = player.input.forwardImpulse;
        float left = player.input.leftImpulse;

        double yaw = Math.toRadians(player.getYRot());

        double x = -Math.sin(yaw) * forward + Math.cos(yaw) * left;
        double z = Math.cos(yaw) * forward + Math.sin(yaw) * left;

        Vec3 direction = new Vec3(x, 0, z);

        return direction.lengthSqr() > 0 ? direction : Vec3.ZERO;
    }
}
