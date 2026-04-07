package com.lek.modmc.item;

import com.lek.modmc.entity.ModEntities;
import com.lek.modmc.entity.UnicornEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class UnicornSpawnEggItem extends Item {
    public UnicornSpawnEggItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        ItemStack itemstack = context.getItemInHand();
        BlockPos pos = context.getClickedPos().above();

        UnicornEntity unicorn = new UnicornEntity(ModEntities.UNICORN, serverLevel);
        unicorn.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        serverLevel.addFreshEntity(unicorn);
        itemstack.shrink(1);

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        ItemStack itemstack = player.getItemInHand(hand);
        Vec3 pos = player.position().add(player.getLookAngle().scale(2));

        UnicornEntity unicorn = new UnicornEntity(ModEntities.UNICORN, serverLevel);
        unicorn.setPos(pos.x, pos.y, pos.z);
        serverLevel.addFreshEntity(unicorn);
        itemstack.shrink(1);

        return InteractionResult.SUCCESS;
    }
}
