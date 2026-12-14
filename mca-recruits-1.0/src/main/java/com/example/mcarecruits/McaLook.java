package com.example.mcarecruits;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.conczin.mca.entity.VillagerLike;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.npc.Villager;
import org.jetbrains.annotations.Nullable;

/**
 * The MCA look (genes, traits, skin, clothes, hair, eye colour...) is stored on the recruit in
 * NeoForge's persistent entity data, so it is saved with the recruit and survives restarts.
 */
public final class McaLook {
    public static final String KEY = "mcarecruits:look";

    private McaLook() {
    }

    /** Called while Recruits turns a villager into a recruit. */
    public static void copyFromVillager(AbstractRecruitEntity recruit, Villager villager) {
        if (!(villager instanceof VillagerLike<?> mcaVillager)) return;
        try {
            CompoundTag look = mcaVillager.toNbtForConversion();
            if (look != null && !look.isEmpty()) {
                recruit.getPersistentData().put(KEY, look);
            }
        } catch (Exception e) {
            McaRecruits.LOGGER.error("Could not copy the MCA look of {}", villager, e);
        }
    }

    @Nullable
    public static CompoundTag get(AbstractRecruitEntity recruit) {
        CompoundTag data = recruit.getPersistentData();
        return data.contains(KEY, Tag.TAG_COMPOUND) ? data.getCompound(KEY) : null;
    }
}
