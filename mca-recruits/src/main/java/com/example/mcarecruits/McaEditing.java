package com.example.mcarecruits;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.conczin.mca.entity.VillagerLike;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Lets MCA's own villager editor (and the Skin Library it opens) work on recruits. MCA's editor
 * code runs unchanged on a hidden MCA villager that has the recruit's look, UUID and name; the
 * result is then copied back onto the recruit. Because MCA's own code reads and writes the data,
 * this keeps working when MCA changes its editor data format between versions.
 */
public final class McaEditing {
    private static final double MAX_DISTANCE_SQR = 32 * 32;

    private McaEditing() {
    }

    /** A hidden MCA villager standing in for this recruit, or null if the recruit has no MCA look. */
    @Nullable
    public static Entity standInFor(AbstractRecruitEntity recruit) {
        CompoundTag look = McaLook.get(recruit);
        if (look == null) return null;
        VillagerLike<?> villager = McaLook.standIn(recruit.level(), look);
        if (!(villager instanceof Entity entity)) return null;

        // Same UUID: MCA's editor reads and writes this recruit's own family tree entry.
        entity.setUUID(recruit.getUUID());
        entity.setCustomName(recruit.getCustomName());
        entity.moveTo(recruit.getX(), recruit.getY(), recruit.getZ(), recruit.getYRot(), recruit.getXRot());
        return entity;
    }

    /** The owner, or an operator, nearby. */
    public static boolean canEdit(ServerPlayer player, AbstractRecruitEntity recruit) {
        return player.distanceToSqr(recruit) <= MAX_DISTANCE_SQR
                && (player.getUUID().equals(recruit.getOwnerUUID()) || player.hasPermissions(2));
    }

    /**
     * Runs MCA's save on the stand-in, then keeps the result on the recruit and shows it to
     * everyone nearby.
     */
    public static void edit(AbstractRecruitEntity recruit, ServerPlayer player, Consumer<Entity> mcaSave) {
        if (!canEdit(player, recruit)) return;
        try {
            Entity standIn = standInFor(recruit);
            if (standIn == null) return;

            mcaSave.accept(standIn);

            CompoundTag newLook = ((VillagerLike<?>) standIn).toNbtForConversion();
            McaLook.set(recruit, newLook);

            Component name = standIn.getCustomName();
            if (name != null && !name.getString().isBlank() && !Objects.equals(name, recruit.getCustomName())) {
                recruit.setCustomName(name);
            }

            PacketDistributor.sendToPlayersTrackingEntity(recruit, new LookPayload(recruit.getUUID(), newLook));
        } catch (Exception e) {
            McaRecruits.LOGGER.error("Could not save MCA editor changes for recruit {}", recruit.getUUID(), e);
        }
    }
}
