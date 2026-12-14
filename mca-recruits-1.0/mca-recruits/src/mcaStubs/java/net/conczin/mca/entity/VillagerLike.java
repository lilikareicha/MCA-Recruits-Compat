package net.conczin.mca.entity;

import net.conczin.mca.entity.ai.Genetics;
import net.conczin.mca.resources.data.skin.HairStyle;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;

/** Compile-only outline of MCA's VillagerLike. Only the methods MCA Recruits calls. */
public interface VillagerLike<E> {
    Genetics getGenetics();

    default CompoundTag toNbtForConversion() {
        throw new UnsupportedOperationException("stub");
    }

    default void readNbtForConversion(CompoundTag input) {
        throw new UnsupportedOperationException("stub");
    }

    default float getRawHorizontalScaleFactor() {
        throw new UnsupportedOperationException("stub");
    }

    default float getRawVerticalScaleFactor() {
        throw new UnsupportedOperationException("stub");
    }

    default String getClothes() {
        throw new UnsupportedOperationException("stub");
    }

    default void setClothes(String clothes) {
        throw new UnsupportedOperationException("stub");
    }

    default void forceRandomizeClothes() {
        throw new UnsupportedOperationException("stub");
    }

    default String getHairStyleId() {
        throw new UnsupportedOperationException("stub");
    }

    default void setHairStyle(HairStyle style) {
        throw new UnsupportedOperationException("stub");
    }

    default void randomizeHair() {
        throw new UnsupportedOperationException("stub");
    }

    default void setHairDye(DyeColor color) {
        throw new UnsupportedOperationException("stub");
    }

    default void clearHairDye() {
        throw new UnsupportedOperationException("stub");
    }
}
