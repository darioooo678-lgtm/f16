package de.f16;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.sounds.SoundEvent;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class F16Mod implements ModInitializer {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("f16", "f16");
    public static EntityType<F16Entity> JET;
    public static Item ITEM;
    public static EntityType<MissileEntity> MISSILE;
    public static final SoundEvent ENGINE = sound("engine"), LAUNCH = sound("missile");

    private static SoundEvent sound(String name) {
        Identifier id = Identifier.fromNamespaceAndPath("f16", name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    @Override
    public void onInitialize() {
        ResourceKey<EntityType<?>> ek = ResourceKey.create(Registries.ENTITY_TYPE, ID);
        JET = Registry.register(BuiltInRegistries.ENTITY_TYPE, ek,
                EntityType.Builder.of(F16Entity::new, MobCategory.MISC)
                        .sized(3.0f, 2.2f).clientTrackingRange(10).updateInterval(1).build(ek));
        ResourceKey<Item> ik = ResourceKey.create(Registries.ITEM, ID);
        ITEM = Registry.register(BuiltInRegistries.ITEM, ik,
                new F16Item(new Item.Properties().setId(ik).stacksTo(1)));
        ResourceKey<EntityType<?>> mk = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("f16", "missile"));
        MISSILE = Registry.register(BuiltInRegistries.ENTITY_TYPE, mk,
                EntityType.Builder.<MissileEntity>of(MissileEntity::new, MobCategory.MISC)
                        .sized(0.4f, 0.4f).clientTrackingRange(10).updateInterval(1).build(mk));
        PayloadTypeRegistry.playC2S().register(FirePayload.TYPE, FirePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(FirePayload.TYPE, (payload, context) -> {
            if (context.player().getVehicle() instanceof F16Entity jet) jet.fire(context.player());
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(t -> t.accept(ITEM));
    }
}
