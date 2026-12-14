package com.example.mcarecruits.client;

import com.example.mcarecruits.LookPayload;
import com.example.mcarecruits.McaLook;
import com.example.mcarecruits.McaRecruits;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.conczin.mca.entity.VillagerLike;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Client side store of recruit looks. For each recruit with a look, a hidden MCA villager that is
 * never added to the world holds the look, so MCA's own skin, face, clothing and hair layers can
 * draw it.
 */
public final class ClientLooks {
    private static final Map<UUID, CompoundTag> LOOKS = new HashMap<>();
    private static final Map<UUID, VillagerLike<?>> STAND_INS = new HashMap<>();
    private static final Set<UUID> FAILED = new HashSet<>();

    @Nullable
    static McaRecruitRenderer renderer;

    private ClientLooks() {
    }

    public static void receive(LookPayload payload) {
        UUID id = payload.recruit();
        STAND_INS.remove(id);
        FAILED.remove(id);
        if (payload.look().isEmpty()) {
            LOOKS.remove(id);
        } else {
            LOOKS.put(id, payload.look());
        }
    }

    static void clear() {
        LOOKS.clear();
        STAND_INS.clear();
        FAILED.clear();
    }

    public static boolean hasLook(AbstractRecruitEntity recruit) {
        return LOOKS.containsKey(recruit.getUUID());
    }

    /** The MCA renderer if this entity is a recruit with a working MCA look, otherwise null. */
    @Nullable
    public static McaRecruitRenderer rendererFor(Entity entity) {
        if (renderer != null && entity instanceof AbstractRecruitEntity recruit && standInFor(recruit) != null) {
            return renderer;
        }
        return null;
    }

    @Nullable
    static VillagerLike<?> standInFor(AbstractRecruitEntity recruit) {
        UUID id = recruit.getUUID();
        VillagerLike<?> standIn = STAND_INS.get(id);
        if (standIn != null) return standIn;

        CompoundTag look = LOOKS.get(id);
        if (look == null || FAILED.contains(id)) return null;

        try {
            VillagerLike<?> villager = McaLook.standIn(recruit.level(), look);
            if (villager != null) {
                STAND_INS.put(id, villager);
                return villager;
            }
        } catch (Exception e) {
            McaRecruits.LOGGER.error("Could not build the MCA look for recruit {}", id, e);
        }
        FAILED.add(id);
        return null;
    }
}
