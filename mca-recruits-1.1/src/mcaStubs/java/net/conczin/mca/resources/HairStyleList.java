package net.conczin.mca.resources;

import net.conczin.mca.entity.ai.relationship.Gender;
import net.conczin.mca.resources.data.skin.HairStyle;

/** Compile-only outline of MCA's HairStyleList. */
public class HairStyleList {
    public static HairStyleList getInstance() {
        throw new UnsupportedOperationException("stub");
    }

    public HairStyle get(String identifier) {
        throw new UnsupportedOperationException("stub");
    }

    public WeightedPool<String> getPool(Gender gender) {
        throw new UnsupportedOperationException("stub");
    }
}
