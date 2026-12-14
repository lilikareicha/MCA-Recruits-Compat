package com.example.mcarecruits.client;

import com.example.mcarecruits.McaRecruits;
import com.talhanation.recruits.client.gui.RecruitInventoryScreen;
import net.conczin.mca.client.gui.InteractScreen;
import net.conczin.mca.client.gui.VillagerEditorScreen;
import net.conczin.mca.entity.VillagerLike;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

public final class ClientEvents {
    private ClientEvents() {
    }

    @EventBusSubscriber(modid = McaRecruits.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        /** Built whenever resources reload, after all entity models are baked. */
        @SubscribeEvent
        public static void buildRenderer(EntityRenderersEvent.AddLayers event) {
            try {
                ClientLooks.renderer = new McaRecruitRenderer(event.getContext());
            } catch (Exception e) {
                ClientLooks.renderer = null;
                McaRecruits.LOGGER.error("Could not build the MCA recruit renderer; recruits keep the Recruits look", e);
            }
        }
    }

    @EventBusSubscriber(modid = McaRecruits.MOD_ID, value = Dist.CLIENT)
    public static final class GameBus {
        @SubscribeEvent
        public static void loggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
            ClientLooks.clear();
        }

        /**
         * Adds an "Appearance" button to the recruit inventory screen of MCA recruits, under the
         * right-hand column of command buttons. It opens MCA's own villager editor on the recruit;
         * the editor's Library button opens MCA's Skin Library for custom outfits and hair. Below it,
         * "Interact" opens MCA's interaction screen.
         */
        @SubscribeEvent
        public static void addAppearanceButton(ScreenEvent.Init.Post event) {
            if (!(event.getScreen() instanceof RecruitInventoryScreen screen)) return;
            AbstractRecruitEntity recruit = screen.getMenu().getRecruit();
            Minecraft minecraft = Minecraft.getInstance();
            if (recruit == null || minecraft.player == null || !ClientLooks.hasLook(recruit)) return;
            boolean canEdit = minecraft.player.getUUID().equals(recruit.getOwnerUUID()) || minecraft.player.hasPermissions(2);

            int x = screen.getGuiLeft() + 180;
            int y = screen.getGuiTop() + 10 + 25 * 7;

            if (canEdit) {
                event.addListener(Button.builder(Component.translatable("mcarecruits.appearance.button"), b -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null) return;
                    mc.player.closeContainer();
                    mc.setScreen(new VillagerEditorScreen(recruit.getUUID(), mc.player.getUUID()));
                }).bounds(x, y, 80, 20).build());
            }

            // MCA's interaction screen: talk, dialogue, gifts, hearts and mood.
            event.addListener(Button.builder(Component.translatable("mcarecruits.interact.button"), b -> {
                Minecraft mc = Minecraft.getInstance();
                VillagerLike<?> villager = ClientLooks.interactionTarget(recruit);
                if (mc.player == null || villager == null) return;
                mc.player.closeContainer();
                mc.setScreen(new InteractScreen(villager));
            }).bounds(x, y + 25, 80, 20).build());
        }
    }
}
