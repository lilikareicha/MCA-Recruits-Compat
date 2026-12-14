package com.example.mcarecruits;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.conczin.mca.entity.VillagerLike;
import net.conczin.mca.entity.ai.relationship.EntityRelationship;
import net.conczin.mca.entity.ai.relationship.RelationshipType;
import net.conczin.mca.server.world.data.FamilyTree;
import net.conczin.mca.server.world.data.FamilyTreeNode;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Keeps MCA family links by letting the recruit take over the villager's UUID. MCA's family tree,
 * marriages (with players and villagers) and children all point at that UUID, so they now point
 * at the recruit.
 */
public final class FamilyLinks {
    /** Recruit waiting to be added to the world, and the MCA villager it replaces. */
    private static final Map<AbstractRecruitEntity, Villager> PENDING = Collections.synchronizedMap(new WeakHashMap<>());

    private FamilyLinks() {
    }

    /**
     * Called from applyVariantFromVillager, before Recruits hires the recruit or adds it to a group,
     * so everything Recruits stores about the recruit uses the villager's UUID from the start.
     */
    public static void takeOverIdentity(AbstractRecruitEntity recruit, Villager villager) {
        if (!(villager instanceof VillagerLike<?>) || villager.level().isClientSide()) return;
        recruit.setUUID(villager.getUUID());
        PENDING.put(recruit, villager);
    }

    /**
     * Called just before Recruits adds the recruit to the world. Two entities can't share a UUID in
     * a world, so the villager is removed now instead of right after (Recruits removes it anyway).
     */
    public static void beforeAdd(AbstractRecruitEntity recruit) {
        Villager villager = PENDING.remove(recruit);
        if (villager != null && !villager.isRemoved() && villager.getUUID().equals(recruit.getUUID())) {
            villager.discard();
        }
    }

    /** When a recruit with an MCA family dies, MCA's family tree and relatives hear about it. */
    public static void onDeath(LivingDeathEvent event) {
        if (event.isCanceled()
                || !(event.getEntity() instanceof AbstractRecruitEntity recruit)
                || !(recruit.level() instanceof ServerLevel level)
                || McaLook.get(recruit) == null) {
            return;
        }
        try {
            Optional<FamilyTreeNode> node = FamilyTree.get(level).getOrEmpty(recruit.getUUID());
            if (node.isEmpty()) return; // hired before family links existed, or not in the tree
            node.get().setDeceased(true);
            new RecruitRelationship(level, recruit.getUUID(), node.get())
                    .onTragedy(event.getSource(), null, RelationshipType.SELF, recruit);
        } catch (Exception e) {
            McaRecruits.LOGGER.error("Could not tell MCA about the death of recruit {}", recruit.getUUID(), e);
        }
    }

    /**
     * Lets MCA's own death logic run for a recruit: tells parents, siblings and spouse (players
     * included) and ends the marriage (the spouse becomes a widow or widower).
     */
    private record RecruitRelationship(ServerLevel world, UUID id, FamilyTreeNode node) implements EntityRelationship {
        @Override
        public ServerLevel getWorld() {
            return world;
        }

        @Override
        public UUID getUUID() {
            return id;
        }

        @Override
        public FamilyTreeNode getFamilyEntry() {
            return node;
        }
    }
}
