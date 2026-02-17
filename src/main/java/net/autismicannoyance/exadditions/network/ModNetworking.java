package net.autismicannoyance.exadditions.network;

import net.autismicannoyance.exadditions.ExAdditions;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Central networking registration for ExAdditions
 * Handles all server-client communication for visual effects and gameplay mechanics
 */
public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(ExAdditions.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int nextId = 0;
    private static int id() { return nextId++; }

    /**
     * Call this during your mod common setup (FMLCommonSetupEvent).
     * Registers all network packets for client-server communication.
     */
    public static void register() {
        // Existing packets
        CHANNEL.registerMessage(id(), CocoonEffectPacket.class,
                CocoonEffectPacket::encode, CocoonEffectPacket::decode, CocoonEffectPacket::handle);

        CHANNEL.registerMessage(id(), ChaosCrystalPacket.class,
                ChaosCrystalPacket::encode, ChaosCrystalPacket::decode, ChaosCrystalPacket::handle);

        CHANNEL.registerMessage(id(), EyeRenderPacket.class,
                EyeRenderPacket::encode, EyeRenderPacket::decode, EyeRenderPacket::handle);

        // Eye effect packet - send from server to clients to spawn the visual eyes
        CHANNEL.registerMessage(id(), EyeEffectPacket.class,
                EyeEffectPacket::encode, EyeEffectPacket::decode, EyeEffectPacket::handle);

        // Black hole effect packet - send from server to clients to spawn black hole visuals
        CHANNEL.registerMessage(id(), BlackHoleEffectPacket.class,
                BlackHoleEffectPacket::encode, BlackHoleEffectPacket::decode, BlackHoleEffectPacket::handle);

        // Laser attack packet - send from server to clients for bouncing laser effects
        CHANNEL.registerMessage(id(), LaserAttackPacket.class,
                LaserAttackPacket::encode, LaserAttackPacket::decode, LaserAttackPacket::handle);

        // Pulsar attack packet - send from server to clients for ultimate pulsar cannon effects
        CHANNEL.registerMessage(id(), PulsarAttackPacket.class,
                PulsarAttackPacket::encode, PulsarAttackPacket::decode, PulsarAttackPacket::handle);

        // Echo beam packet - send from server to clients for echo rifle beam effects
        CHANNEL.registerMessage(id(), EchoBeamPacket.class,
                EchoBeamPacket::encode, EchoBeamPacket::decode, EchoBeamPacket::handle);

        // Meteorite packet
        CHANNEL.registerMessage(id(), MeteoriteEffectPacket.class,
                MeteoriteEffectPacket::encode, MeteoriteEffectPacket::decode, MeteoriteEffectPacket::handle);

        // Flame jet packet - send from server to clients for flame wand effects
        CHANNEL.registerMessage(id(), FlameJetPacket.class,
                FlameJetPacket::encode, FlameJetPacket::decode, FlameJetPacket::handle);

        // Electric packet
        CHANNEL.registerMessage(id(), ElectricityPacket.class,
                ElectricityPacket::encode, ElectricityPacket::decode, ElectricityPacket::handle);

        // Adaptation wheel packet - send from server to clients for wheel rotation effects
        CHANNEL.registerMessage(id(), AdaptationWheelPacket.class,
                AdaptationWheelPacket::encode, AdaptationWheelPacket::decode, AdaptationWheelPacket::handle);

        CHANNEL.registerMessage(id(), WorldSlashPacket.class,
                WorldSlashPacket::encode, WorldSlashPacket::decode, WorldSlashPacket::handle);

        // Pouch entity sync packet - send from server to clients for real-time pouch dimension view
        CHANNEL.registerMessage(id(), PouchEntitySyncPacket.class,
                PouchEntitySyncPacket::encode, PouchEntitySyncPacket::decode, PouchEntitySyncPacket::handle);
    }
}