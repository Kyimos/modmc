package com.lek.modmc.item;

import com.lek.modmc.ModMc;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public final class ModItems {
	public static Item CEREAL_BOX;
	public static Item KAWAII_SWORD;
	public static Item UNICORN_SPAWN_EGG;

	private ModItems() {}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
		Identifier id = Identifier.fromNamespaceAndPath(ModMc.MOD_ID, name);
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
		Item item = factory.apply(settings.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void register() {
		CEREAL_BOX =
				register(
						"cereal_box",
						Item::new,
						new Item.Properties()
								.food(
										new FoodProperties.Builder()
												.nutrition(3)
												.saturationModifier(0.35f)
												.build()));

		KAWAII_SWORD =
				register(
						"kawaii_sword",
						KawaiiSwordItem::new,
						new Item.Properties().sword(ToolMaterial.IRON, 3f, -2.4f));

		UNICORN_SPAWN_EGG =
				register(
						"unicorn_spawn_egg",
						UnicornSpawnEggItem::new,
						new Item.Properties());

		ModMc.LOGGER.info("Enregistrement des objets modmc");
	}
}
