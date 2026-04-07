package com.lek.modmc.entity;

import com.lek.modmc.ModMc;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class UnicornEntity extends Animal {
    private static final EntityDataAccessor<Boolean> DATA_SADDLED = SynchedEntityData.defineId(UnicornEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_FLYING = SynchedEntityData.defineId(UnicornEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_JUMPING = SynchedEntityData.defineId(UnicornEntity.class, EntityDataSerializers.BOOLEAN);
    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.GOLDEN_CARROT, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE);

    private int flyingTicks = 0;

    public UnicornEntity(EntityType<? extends UnicornEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SADDLED, false);
        builder.define(DATA_FLYING, false);
        builder.define(DATA_JUMPING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.2D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0D, FOOD_ITEMS, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FLYING_SPEED, 0.4D);
    }

    public boolean isSaddleable() {
        return this.isAlive() && !this.isBaby();
    }

    public void equipSaddle(ItemStack saddle, SoundEvent sound) {
        this.entityData.set(DATA_SADDLED, true);
        if (sound != null) {
            this.level().playSound(null, this, sound, this.getSoundSource(), 1.0F, 1.0F);
        }
    }

    public boolean isSaddled() {
        return this.entityData.get(DATA_SADDLED);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
        super.addAdditionalSaveData(valueOutput);
        valueOutput.putBoolean("Saddle", this.entityData.get(DATA_SADDLED));
        valueOutput.putBoolean("Flying", this.entityData.get(DATA_FLYING));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
        super.readAdditionalSaveData(valueInput);
        this.entityData.set(DATA_SADDLED, valueInput.getBooleanOr("Saddle", false));
        this.entityData.set(DATA_FLYING, valueInput.getBooleanOr("Flying", false));
    }

    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.HORSE_AMBIENT;
    }

    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.HORSE_DEATH;
    }

    @Override
    public SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.HORSE_HURT;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.HORSE_GALLOP, 0.15F, 1.0F);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return FOOD_ITEMS.test(stack);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        UnicornEntity baby = ModEntities.UNICORN.create(level, EntitySpawnReason.BREEDING);
        return baby;
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        // Détecter si le joueur saute (touche espace)
        boolean jumping = travelVector.y > 0 || player.getDeltaMovement().y > 0.1;
        
        if (this.onGround() && jumping) {
            this.entityData.set(DATA_FLYING, true);
            this.setDeltaMovement(this.getDeltaMovement().add(0, 0.6, 0));
        }

        if (this.entityData.get(DATA_FLYING)) {
            Vec3 movement = super.getRiddenInput(player, travelVector);
            
            if (jumping) {
                movement = movement.add(0, 0.2, 0);
            } else if (player.isCrouching()) {
                movement = movement.add(0, -0.2, 0);
            }

            movement = movement.multiply(0.6, 1.0, 0.6);
            
            if (this.onGround()) {
                this.entityData.set(DATA_FLYING, false);
            }
            
            return movement;
        }

        return super.getRiddenInput(player, travelVector);
    }

    @Override
    public void tick() {
        super.tick();
        
        if (this.entityData.get(DATA_FLYING)) {
            this.setNoGravity(true);
            this.flyingTicks++;
            
            if (this.level().isClientSide() && this.flyingTicks % 5 == 0) {
                double x = this.getX() + (this.random.nextDouble() - 0.5) * 1.0;
                double y = this.getY() + 0.5;
                double z = this.getZ() + (this.random.nextDouble() - 0.5) * 1.0;
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 0.1, 0);
            }
        } else {
            this.setNoGravity(false);
            this.flyingTicks = 0;
        }
    }

    public boolean isFlying() {
        return this.entityData.get(DATA_FLYING);
    }

    public boolean isSaddle(ItemStack stack) {
        return stack.is(Items.SADDLE);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);

        if (!this.isBaby()) {
            if (this.isSaddle(itemstack) && !this.isSaddled()) {
                this.equipSaddle(itemstack, SoundEvents.HORSE_SADDLE.value());
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
                return InteractionResult.SUCCESS;
            }

            if (this.isSaddled() && !player.isSecondaryUseActive() && !player.isPassenger()) {
                if (!this.level().isClientSide()) {
                    player.startRiding(this);
                }
                return InteractionResult.SUCCESS;
            }
        }

        return super.mobInteract(player, hand);
    }
}
