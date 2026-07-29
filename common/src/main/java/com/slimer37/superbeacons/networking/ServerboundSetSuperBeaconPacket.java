package com.slimer37.superbeacons.networking;

import com.slimer37.superbeacons.SuperBeacons;
import com.slimer37.superbeacons.menu.SuperBeaconMenu;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;

import java.util.Optional;

import static com.slimer37.superbeacons.SuperBeacons.id;

public record ServerboundSetSuperBeaconPacket(Optional<Holder<MobEffect>> primary, Optional<Holder<MobEffect>> secondary) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundSetSuperBeaconPacket> TYPE = new CustomPacketPayload.Type<>(id("serverbound_set_superbeacon"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundSetSuperBeaconPacket> STREAM_CODEC = StreamCodec.composite(
            MobEffect.STREAM_CODEC.apply(ByteBufCodecs::optional),
            ServerboundSetSuperBeaconPacket::primary,
            MobEffect.STREAM_CODEC.apply(ByteBufCodecs::optional),
            ServerboundSetSuperBeaconPacket::secondary,
            ServerboundSetSuperBeaconPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerPlayer player, ServerboundSetSuperBeaconPacket packet) {
        if (player.containerMenu instanceof SuperBeaconMenu beaconMenu) {
            if (!player.containerMenu.stillValid(player)) {
                SuperBeacons.logger.debug("Player {} interacted with invalid menu {}", player, player.containerMenu);
                return;
            }

            beaconMenu.updateEffects(packet.primary(), packet.secondary());
        }
    }
}
