package net.conczin.mca.entity;

import net.minecraft.nbt.CompoundTag;

/** Compile-only outline of MCA's VillagerLike. Only the methods MCA Recruits calls. */
public interface VillagerLike<E> {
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
}
