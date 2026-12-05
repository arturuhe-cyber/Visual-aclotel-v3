package dev.aclotel.visual.module.helper;

import dev.aclotel.visual.module.Category;
import dev.aclotel.visual.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class AutoSprintModule extends Module {
    public AutoSprintModule() {
        super("auto_sprint", "AutoSprint", "Автоматический спринт", Category.HELPER);
    }

    @Override
    public void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.currentScreen != null) {
            return;
        }
        boolean canSprint = client.options.forwardKey.isPressed()
                && !client.options.backKey.isPressed()
                && !player.isSneaking()
                && !player.isUsingItem()
                && !player.horizontalCollision
                && (player.getHungerManager().getFoodLevel() > 6 || player.getAbilities().allowFlying);
        if (canSprint) {
            player.setSprinting(true);
        }
    }
}
