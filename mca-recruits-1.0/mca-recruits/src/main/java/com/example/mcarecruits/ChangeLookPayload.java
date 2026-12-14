package com.example.mcarecruits;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: change one part of a recruit's MCA look.
 * step -1 / +1 = previous / next, 0 = random (clothes, hair) or natural colour (hair colour).
 */
public record ChangeLookPayload(int recruitId, int part, int step) implements CustomPacketPayload {
    public static final int CLOTHES = 0;
    public static final int HAIR = 1;
    public static final int HAIR_COLOR = 2;

    public static final Type<ChangeLookPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(McaRecruits.MOD_ID, "change_look"));

    public static final StreamCodec<ByteBuf, ChangeLookPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ChangeLookPayload::recruitId,
            ByteBufCodecs.VAR_INT, ChangeLookPayload::part,
            ByteBufCodecs.VAR_INT, ChangeLookPayload::step,
            ChangeLookPayload::new);

    @Override
    public Type<ChangeLookPayload> type() {
        return TYPE;
    }
}
