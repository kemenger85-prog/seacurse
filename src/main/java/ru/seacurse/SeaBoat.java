package ru.seacurse;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SeaBoat extends Boat implements SeaVessel {
    private static final EntityDataAccessor<Integer> FUEL =
            SynchedEntityData.defineId(SeaBoat.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> BANNER =
            SynchedEntityData.defineId(SeaBoat.class, EntityDataSerializers.ITEM_STACK);

    public SeaBoat(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    public boolean isFurnace() { return getType() == SeaCurse.FURNACE_BOAT.get(); }
    public boolean isBig() { return getType() == SeaCurse.BIG_BOAT.get(); }
    public boolean isLit() { return entityData.get(FUEL) > 0; }
    public boolean isPlain() { return getType() == SeaCurse.SEA_BOAT.get(); }
    public ItemStack getBanner() { return entityData.get(BANNER); }
    public void setBanner(ItemStack stack) { entityData.set(BANNER, stack); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(FUEL, 0);
        entityData.define(BANNER, ItemStack.EMPTY);
    }

    @Override
    protected int getMaxPassengers() {
        return isBig() ? 4 : isPlain() ? 2 : 1;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < getMaxPassengers() && !isEyeInFluid(FluidTags.WATER);
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        if (!hasPassenger(passenger)) return;
        if (isPlain()) {
            super.positionRider(passenger, move);
            return;
        }
        float forward = 0.2F;
        if (isBig()) forward = 1.0F - 0.65F * getPassengers().indexOf(passenger);
        Vec3 offset = new Vec3(forward, 0, 0)
                .yRot(-getYRot() * ((float) Math.PI / 180F) - ((float) Math.PI / 2F));
        move.accept(passenger, getX() + offset.x,
                getY() + getPassengersRidingOffset() + passenger.getMyRidingOffset(), getZ() + offset.z);
        clampRotation(passenger);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (isFurnace() && held.is(ItemTags.COALS)) {
            if (!level().isClientSide) {
                entityData.set(FUEL, entityData.get(FUEL) + 1600);
                if (!player.getAbilities().instabuild) held.shrink(1);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.interact(player, hand);
    }

    @Override
    public void tick() {
        super.tick();
        if (!isFurnace() || entityData.get(FUEL) <= 0 || getControllingPassenger() == null) return;
        float rad = getYRot() * ((float) Math.PI / 180F);
        if (isControlledByLocalInstance() && isInWater()) {
            setDeltaMovement(getDeltaMovement().add(-Math.sin(rad) * 0.035, 0, Math.cos(rad) * 0.035));
        }
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.LARGE_SMOKE,
                    getX() + Math.sin(rad) * 0.6, getY() + 1.1, getZ() - Math.cos(rad) * 0.6, 0, 0.02, 0);
        } else {
            entityData.set(FUEL, entityData.get(FUEL) - 1);
        }
    }

    @Override
    public Item getDropItem() {
        if (isPlain()) return SeaCurse.SEA_BOAT_ITEM.get();
        if (isFurnace()) return SeaCurse.FURNACE_BOAT_ITEM.get();
        if (isBig()) return SeaCurse.BIG_BOAT_ITEM.get();
        return SeaCurse.BANNER_BOAT_ITEM.get();
    }

    private ItemStack asItem() {
        ItemStack stack = new ItemStack(getDropItem());
        if (!getBanner().isEmpty()) {
            stack.getOrCreateTag().put("Banner", getBanner().save(new CompoundTag()));
        }
        return stack;
    }

    @Override
    protected void destroy(DamageSource source) {
        if (level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) spawnAtLocation(asItem());
    }

    @Override
    public ItemStack getPickResult() {
        return asItem();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fuel", entityData.get(FUEL));
        tag.put("Banner", getBanner().save(new CompoundTag()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(FUEL, tag.getInt("Fuel"));
        setBanner(ItemStack.of(tag.getCompound("Banner")));
    }
}
