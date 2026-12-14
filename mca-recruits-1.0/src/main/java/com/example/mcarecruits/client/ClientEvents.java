package com.example.mcarecruits.client;

import com.example.mcarecruits.McaRecruits;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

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
    }
}
