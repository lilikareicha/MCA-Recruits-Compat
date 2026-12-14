package com.example.mcarecruits;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.conczin.mca.entity.VillagerLike;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Lets MCA's interaction screen (talking, dialogue, gifts...) work on recruits. When one of MCA's
 * interaction messages looks up a recruit, it gets a hidden MCA villager with the recruit's look,
 * UUID and name instead. After the message is handled, any change (hearts, mood, memories) is
 * saved back onto the recruit.
 */
public final class McaInteractions {
    private static final double MAX_DISTANCE_SQR = 32 * 32;

    /**
     * Interaction buttons that work on recruits. Everything else would move or control the villager
     * (follow, stay, chores, go home, trade, inventory, ride...) and is left to Recruits' commands.
     * Talking and dialogue choices go through their own messages and always work.
     */
    private static final Set<String> ALLOWED_COMMANDS = Set.of("gift", "adopt", "divorcePapers", "divorceConfirm");

    private record Active(AbstractRecruitEntity recruit, Entity standIn, CompoundTag oldLook) {
    }

    /** Stand-ins handed out while the current MCA message is handled (server thread only). */
    private static final List<Active> ACTIVE = new ArrayList<>();

    private McaInteractions() {
    }

    public static boolean isAllowed(String command) {
        return ALLOWED_COMMANDS.contains(command);
    }

    public static boolean isMcaRecruit(Entity entity) {
        return entity instanceof AbstractRecruitEntity recruit && McaLook.get(recruit) != null;
    }

    /** Replaces a looked-up recruit with its hidden MCA villager; anything else is returned as is. */
    public static Entity swap(Entity found, ServerPlayer player) {
        if (!(found instanceof AbstractRecruitEntity recruit)) return found;
        CompoundTag look = McaLook.get(recruit);
        if (look == null || player.distanceToSqr(recruit) > MAX_DISTANCE_SQR) return found;
        try {
            Entity standIn = McaEditing.standInFor(recruit);
            if (standIn == null) return found;
            ACTIVE.add(new Active(recruit, standIn, look.copy()));
            return standIn;
        } catch (Exception e) {
            McaRecruits.LOGGER.error("Could not prepare MCA interaction for recruit {}", recruit.getUUID(), e);
            return found;
        }
    }

    /** Saves what the handled message changed back onto the recruits. */
    public static void saveAll() {
        if (ACTIVE.isEmpty()) return;
        List<Active> done = new ArrayList<>(ACTIVE);
        ACTIVE.clear();
        for (Active active : done) {
            try {
                CompoundTag newLook = ((VillagerLike<?>) active.standIn()).toNbtForConversion();
                if (newLook.equals(active.oldLook()) || active.recruit().isRemoved()) continue;
                McaLook.set(active.recruit(), newLook);
                PacketDistributor.sendToPlayersTrackingEntity(active.recruit(),
                        new LookPayload(active.recruit().getUUID(), newLook));
            } catch (Exception e) {
                McaRecruits.LOGGER.error("Could not save MCA interaction for recruit {}", active.recruit().getUUID(), e);
            }
        }
    }
}
