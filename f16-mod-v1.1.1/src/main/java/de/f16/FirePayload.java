package de.f16;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record FirePayload() implements CustomPacketPayload {
    public static final Type<FirePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("f16", "fire"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FirePayload> CODEC = StreamCodec.unit(new FirePayload());
    @Override public Type<FirePayload> type() { return TYPE; }
}
