package com.lek.modmc.item;



import net.minecraft.world.item.Item;

import net.minecraft.world.item.ItemStack;



/**

 * Épée avec {@link Item.Properties#sword}. La brillance animée vient de la texture

 * {@code kawaii_sword.png} + {@code kawaii_sword.png.mcmeta} (bande verticale).

 */

public class KawaiiSwordItem extends Item {

	public KawaiiSwordItem(Item.Properties properties) {

		super(properties);

	}



	@Override

	public boolean isFoil(ItemStack stack) {

		// Pas de surcouche « enchantement » violet : l’animation rose est sur la texture.

		return false;

	}

}

