package net.poob22.normaldm.common.server.movement;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.poob22.normaldm.NormalDungeonMod;

import java.util.UUID;

public class MovementController {
    private static final UUID SPRINT_MODIFIER_ID = UUID.fromString("70e10d16-c9e8-4b1e-9f02-a5c64821d027");

    private static final double SPRINT_BONUS = 0.40D;
    private static final double KICK_STRENGTH = 0.54D;
    private static final double KICK_MAX_SPEED = 0.86D;

    public static void updateSprintSpeed(Player player) {
        AttributeInstance attributeInstance = player.getAttribute(Attributes.MOVEMENT_SPEED);

        if(attributeInstance == null) return;

        AttributeModifier attributeModifier = attributeInstance.getModifier(SPRINT_MODIFIER_ID);

        if(player.isSprinting()) {
            if(attributeModifier == null) {
                attributeInstance.addTransientModifier(new AttributeModifier(SPRINT_MODIFIER_ID, "NDM Dungeon Sprint", SPRINT_BONUS, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
        else if (attributeModifier != null) {
            attributeInstance.removeModifier(SPRINT_MODIFIER_ID);
        }
    }

    public static void applySprintKickOff(Player player, Vec3 inputDirection) {
        if(!player.onGround() || player.isPassenger() || player.getAbilities().flying || player.isInWaterOrBubble() || inputDirection.lengthSqr() == 0) return;

        Vec3 velocity = player.getDeltaMovement();
        Vec3 horizontalDirection = new Vec3(velocity.x, 0, velocity.z);

        if(horizontalDirection.length() > KICK_MAX_SPEED) return;

        Vec3 impulse = inputDirection.normalize().scale(KICK_STRENGTH);
        player.setDeltaMovement(velocity.add(impulse));
        NormalDungeonMod.LOGGER.info(String.format("Applied kickoff [%.2f -> %.2f]", velocity.length(), velocity.add(impulse).length()));
    }


}
