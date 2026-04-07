package com.lek.modmc.entity;

import com.lek.modmc.ModMc;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final EntityType<UnicornEntity> UNICORN = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(ModMc.MOD_ID, "unicorn"),
            EntityType.Builder.of(UnicornEntity::new, MobCategory.CREATURE)
                    .sized(1.4f, 1.6f)
                    .clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(ModMc.MOD_ID, "unicorn")))
    );

    public static void register() {
        ModMc.LOGGER.info("Enregistrement des entités modmc");
    }
}
