package com.example.mcarecruits;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.conczin.mca.entity.VillagerLike;
import net.conczin.mca.entity.ai.relationship.Gender;
import net.conczin.mca.resources.ClothingList;
import net.conczin.mca.resources.HairStyleList;
import net.conczin.mca.resources.data.skin.HairStyle;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side: changes a recruit's clothes, hair style or hair colour using MCA's own lists. */
public final class LookEditing {
    private static final String HAIR_DYE_KEY = "mcarecruits:hairDye";
    private static final double MAX_DISTANCE_SQR = 16 * 16;

    private LookEditing() {
    }

    public static void handle(ChangeLookPayload payload, ServerPlayer player) {
        Entity entity = player.serverLevel().getEntity(payload.recruitId());
        if (!(entity instanceof AbstractRecruitEntity recruit)) return;
        if (!canEdit(player, recruit)) return;

        CompoundTag look = McaLook.get(recruit);
        if (look == null) return;

        try {
            VillagerLike<?> villager = McaLook.standIn(recruit.level(), look);
            if (villager == null) return;

            switch (payload.part()) {
                case ChangeLookPayload.CLOTHES -> changeClothes(villager, payload.step());
                case ChangeLookPayload.HAIR -> changeHair(villager, payload.step());
                case ChangeLookPayload.HAIR_COLOR -> changeHairColor(recruit, villager, payload.step());
                default -> {
                    return;
                }
            }

            CompoundTag newLook = villager.toNbtForConversion();
            McaLook.set(recruit, newLook);
            PacketDistributor.sendToPlayersTrackingEntity(recruit, new LookPayload(recruit.getUUID(), newLook));
        } catch (Exception e) {
            McaRecruits.LOGGER.error("Could not change the look of recruit {}", recruit.getUUID(), e);
        }
    }

    /** The owner, or an operator, standing close by. */
    private static boolean canEdit(ServerPlayer player, AbstractRecruitEntity recruit) {
        if (player.distanceToSqr(recruit) > MAX_DISTANCE_SQR) return false;
        return recruit.isOwnedBy(player) || player.hasPermissions(2);
    }

    private static void changeClothes(VillagerLike<?> villager, int step) {
        if (step == 0) {
            villager.forceRandomizeClothes();
            return;
        }
        Gender gender = villager.getGenetics().getGender();
        String next = ClothingList.getInstance().getEditorPool(gender).pickNext(villager.getClothes(), step);
        if (next != null) villager.setClothes(next);
    }

    private static void changeHair(VillagerLike<?> villager, int step) {
        if (step == 0) {
            villager.randomizeHair();
            return;
        }
        HairStyleList styles = HairStyleList.getInstance();
        if (styles == null) return;
        Gender gender = villager.getGenetics().getGender();
        String next = styles.getPool(gender).pickNext(villager.getHairStyleId(), step);
        HairStyle style = next == null ? null : styles.get(next);
        if (style != null) villager.setHairStyle(style);
    }

    /** Cycles natural colour, then the 16 dye colours. The position is kept on the recruit. */
    private static void changeHairColor(AbstractRecruitEntity recruit, VillagerLike<?> villager, int step) {
        CompoundTag data = recruit.getPersistentData();
        int index = data.contains(HAIR_DYE_KEY) ? data.getInt(HAIR_DYE_KEY) : -1; // -1 = natural
        index = step == 0 ? -1 : Math.floorMod(index + 1 + step, 17) - 1;
        data.putInt(HAIR_DYE_KEY, index);

        if (index < 0) {
            villager.clearHairDye();
        } else {
            villager.setHairDye(DyeColor.byId(index));
        }
    }
}
