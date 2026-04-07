package com.lek.modmc;



import com.lek.modmc.entity.ModEntities;
import com.lek.modmc.entity.UnicornEntity;
import com.lek.modmc.item.ModItems;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



public class ModMc implements ModInitializer {

	public static final String MOD_ID = "modmc";



	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);



	@Override

	public void onInitialize() {

		ModItems.register();

		// Enregistrer les attributs de la licorne
		FabricDefaultAttributeRegistry.register(ModEntities.UNICORN, UnicornEntity.createAttributes());

		// modifyEntriesEvent(CreativeModeTabs...) peut planter au runtime avec les mappings Mojang
		// (incompatibilité de type de clé avec Fabric). On cible l’onglet nourriture via MODIFY_ENTRIES_ALL.
		ItemGroupEvents.MODIFY_ENTRIES_ALL.register(
				(group, entries) ->
						BuiltInRegistries.CREATIVE_MODE_TAB
								.getResourceKey(group)
								.ifPresent(
										key -> {
											if (key.equals(CreativeModeTabs.FOOD_AND_DRINKS)) {
												entries.prepend(ModItems.CEREAL_BOX);
											}
											if (key.equals(CreativeModeTabs.COMBAT)) {
												entries.prepend(ModItems.KAWAII_SWORD);
											}
											if (key.equals(CreativeModeTabs.SPAWN_EGGS)) {
												entries.prepend(ModItems.UNICORN_SPAWN_EGG);
											}
										}));

		LOGGER.info("Mod MC chargé — Bonjour Fabric !");

	}

}

