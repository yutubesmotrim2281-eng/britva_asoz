package net.minecraft.world.entity.item;

import com.mojang.logging.LogUtils;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class FallingBlockEntity extends Entity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private BlockState blockState = Blocks.SAND.defaultBlockState();
   public int time;
   public boolean dropItem = true;
   private boolean cancelDrop;
   private boolean hurtEntities;
   private int fallDamageMax = 40;
   private float fallDamagePerDistance;
   @Nullable
   public CompoundTag blockData;
   public boolean forceTickAfterTeleportToDuplicate;
   protected static final EntityDataAccessor<BlockPos> DATA_START_POS = SynchedEntityData.defineId(FallingBlockEntity.class, EntityDataSerializers.BLOCK_POS);

   @Override
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_md1f79f3fc7946efe) {
      return new ClientboundAddEntityPacket(this, arg0_md1f79f3fc7946efe, Block.getId(this.getBlockState()));
   }

   public void callOnBrokenAfterFall(Block arg0_m86c1f519750d80b3, BlockPos arg1_m86c1f519750d80b3) {
      if (arg0_m86c1f519750d80b3 instanceof Fallable) {
         ((Fallable)arg0_m86c1f519750d80b3).onBrokenAfterFall(this.level(), arg1_m86c1f519750d80b3, this);
      }
   }

   @Override
   public boolean causeFallDamage(float arg0_m6c367bcf7c764ab4, float arg1_m6c367bcf7c764ab4, DamageSource arg2_m6c367bcf7c764ab4) {
      if (!this.hurtEntities) {
         return false;
      }

      int local4_2_m6c367bcf7c764ab4 = Mth.ceil(arg0_m6c367bcf7c764ab4 - 1.0F);
      if (local4_2_m6c367bcf7c764ab4 < 0) {
         return false;
      }

      Predicate<Entity> local5_4_m6c367bcf7c764ab4 = EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(EntitySelector.LIVING_ENTITY_STILL_ALIVE);
      DamageSource local6_8_m6c367bcf7c764ab4 = this.blockState.getBlock() instanceof Fallable local7_5_m6c367bcf7c764ab4
         ? local7_5_m6c367bcf7c764ab4.getFallDamageSource(this)
         : this.damageSources().fallingBlock(this);
      float local7_9_m6c367bcf7c764ab4 = Math.min(Mth.floor(local4_2_m6c367bcf7c764ab4 * this.fallDamagePerDistance), this.fallDamageMax);
      this.level()
         .getEntities(this, this.getBoundingBox(), local5_4_m6c367bcf7c764ab4)
         .forEach(arg2_m777f5fa45c0e5226 -> arg2_m777f5fa45c0e5226.hurt(local6_8_m6c367bcf7c764ab4, local7_9_m6c367bcf7c764ab4));
      boolean local8_10_m6c367bcf7c764ab4 = this.blockState.is(BlockTags.ANVIL);
      if (local8_10_m6c367bcf7c764ab4 && local7_9_m6c367bcf7c764ab4 > 0.0F && this.random.nextFloat() < 0.05F + local4_2_m6c367bcf7c764ab4 * 0.05F) {
         BlockState local9_11_m6c367bcf7c764ab4 = AnvilBlock.damage(this.blockState);
         if (local9_11_m6c367bcf7c764ab4 == null) {
            this.cancelDrop = true;
         } else {
            this.blockState = local9_11_m6c367bcf7c764ab4;
         }
      }

      return false;
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_m2bf02a0db7f3522b, DamageSource arg1_m2bf02a0db7f3522b, float arg2_m2bf02a0db7f3522b) {
      if (!this.isInvulnerableToBase(arg1_m2bf02a0db7f3522b)) {
         this.markHurt();
      }

      return false;
   }

   @Override
   public boolean isAttackable() {
      return false;
   }

   @Override
   public boolean isPickable() {
      return !this.isRemoved();
   }

   @Override
   protected double getDefaultGravity() {
      return 0.04;
   }

   public FallingBlockEntity(EntityType<? extends FallingBlockEntity> arg0_m25fd05980e431396, Level arg1_m25fd05980e431396) {
      super(arg0_m25fd05980e431396, arg1_m25fd05980e431396);
   }

   @Override
   public void tick() {
      if (this.blockState.isAir()) {
         this.discard();
      } else {
         Block local1_2_mf96f720da3f0b65d = this.blockState.getBlock();
         this.time++;
         this.applyGravity();
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.applyEffectsFromBlocks();
         this.handlePortal();
         if (this.level() instanceof ServerLevel local2_3_mf96f720da3f0b65d && (this.isAlive() || this.forceTickAfterTeleportToDuplicate)) {
            BlockPos local3_5_mf96f720da3f0b65d = this.blockPosition();
            boolean local4_6_mf96f720da3f0b65d = this.blockState.getBlock() instanceof ConcretePowderBlock;
            boolean local5_9_mf96f720da3f0b65d = local4_6_mf96f720da3f0b65d && this.level().getFluidState(local3_5_mf96f720da3f0b65d).is(FluidTags.WATER);
            double local6_10_mf96f720da3f0b65d = this.getDeltaMovement().lengthSqr();
            if (local4_6_mf96f720da3f0b65d && local6_10_mf96f720da3f0b65d > 1.0) {
               BlockHitResult local8_11_mf96f720da3f0b65d = this.level()
                  .clip(new ClipContext(new Vec3(this.xo, this.yo, this.zo), this.position(), ClipContext.Block.COLLIDER, ClipContext.Fluid.SOURCE_ONLY, this));
               if (local8_11_mf96f720da3f0b65d.getType() != HitResult.Type.MISS
                  && this.level().getFluidState(local8_11_mf96f720da3f0b65d.getBlockPos()).is(FluidTags.WATER)) {
                  local3_5_mf96f720da3f0b65d = local8_11_mf96f720da3f0b65d.getBlockPos();
                  local5_9_mf96f720da3f0b65d = true;
               }
            }

            if (!this.onGround() && !local5_9_mf96f720da3f0b65d) {
               if (this.time > 100
                     && (local3_5_mf96f720da3f0b65d.getY() <= this.level().getMinY() || local3_5_mf96f720da3f0b65d.getY() > this.level().getMaxY())
                  || this.time > 600) {
                  if (this.dropItem && local2_3_mf96f720da3f0b65d.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                     this.spawnAtLocation(local2_3_mf96f720da3f0b65d, local1_2_mf96f720da3f0b65d);
                  }

                  this.discard();
               }
            } else {
               BlockState local8_17_mf96f720da3f0b65d = this.level().getBlockState(local3_5_mf96f720da3f0b65d);
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));
               if (!local8_17_mf96f720da3f0b65d.is(Blocks.MOVING_PISTON)) {
                  if (this.cancelDrop) {
                     this.discard();
                     this.callOnBrokenAfterFall(local1_2_mf96f720da3f0b65d, local3_5_mf96f720da3f0b65d);
                  } else {
                     boolean local9_18_mf96f720da3f0b65d = local8_17_mf96f720da3f0b65d.canBeReplaced(
                        new DirectionalPlaceContext(this.level(), local3_5_mf96f720da3f0b65d, Direction.DOWN, ItemStack.EMPTY, Direction.UP)
                     );
                     boolean local10_22_mf96f720da3f0b65d = FallingBlock.isFree(this.level().getBlockState(local3_5_mf96f720da3f0b65d.below()))
                        && (!local4_6_mf96f720da3f0b65d || !local5_9_mf96f720da3f0b65d);
                     boolean local11_25_mf96f720da3f0b65d = this.blockState.canSurvive(this.level(), local3_5_mf96f720da3f0b65d)
                        && !local10_22_mf96f720da3f0b65d;
                     if (local9_18_mf96f720da3f0b65d && local11_25_mf96f720da3f0b65d) {
                        if (this.blockState.hasProperty(BlockStateProperties.WATERLOGGED)
                           && this.level().getFluidState(local3_5_mf96f720da3f0b65d).getType() == Fluids.WATER) {
                           this.blockState = this.blockState.setValue(BlockStateProperties.WATERLOGGED, true);
                        }

                        if (this.level().setBlock(local3_5_mf96f720da3f0b65d, this.blockState, 3)) {
                           ((ServerLevel)this.level())
                              .getChunkSource()
                              .chunkMap
                              .broadcast(
                                 this, new ClientboundBlockUpdatePacket(local3_5_mf96f720da3f0b65d, this.level().getBlockState(local3_5_mf96f720da3f0b65d))
                              );
                           this.discard();
                           if (local1_2_mf96f720da3f0b65d instanceof Fallable) {
                              ((Fallable)local1_2_mf96f720da3f0b65d)
                                 .onLand(this.level(), local3_5_mf96f720da3f0b65d, this.blockState, local8_17_mf96f720da3f0b65d, this);
                           }

                           if (this.blockData != null && this.blockState.hasBlockEntity()) {
                              BlockEntity local12_28_mf96f720da3f0b65d = this.level().getBlockEntity(local3_5_mf96f720da3f0b65d);
                              if (local12_28_mf96f720da3f0b65d != null) {
                                 CompoundTag local13_29_mf96f720da3f0b65d = local12_28_mf96f720da3f0b65d.saveWithoutMetadata(this.level().registryAccess());

                                 for (String local15_31_mf96f720da3f0b65d : this.blockData.getAllKeys()) {
                                    local13_29_mf96f720da3f0b65d.put(local15_31_mf96f720da3f0b65d, this.blockData.get(local15_31_mf96f720da3f0b65d).copy());
                                 }

                                 try {
                                    local12_28_mf96f720da3f0b65d.loadWithComponents(local13_29_mf96f720da3f0b65d, this.level().registryAccess());
                                 } catch (Exception local14_36_mf96f720da3f0b65d) {
                                    LOGGER.error("Failed to load block entity from falling block", local14_36_mf96f720da3f0b65d);
                                 }

                                 local12_28_mf96f720da3f0b65d.setChanged();
                              }
                           }
                        } else if (this.dropItem && local2_3_mf96f720da3f0b65d.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                           this.discard();
                           this.callOnBrokenAfterFall(local1_2_mf96f720da3f0b65d, local3_5_mf96f720da3f0b65d);
                           this.spawnAtLocation(local2_3_mf96f720da3f0b65d, local1_2_mf96f720da3f0b65d);
                        }
                     } else {
                        this.discard();
                        if (this.dropItem && local2_3_mf96f720da3f0b65d.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                           this.callOnBrokenAfterFall(local1_2_mf96f720da3f0b65d, local3_5_mf96f720da3f0b65d);
                           this.spawnAtLocation(local2_3_mf96f720da3f0b65d, local1_2_mf96f720da3f0b65d);
                        }
                     }
                  }
               }
            }
         }

         this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m6d983c1f1feb09ff) {
      arg0_m6d983c1f1feb09ff.define(DATA_START_POS, BlockPos.ZERO);
   }

   @Override
   protected Component getTypeName() {
      return Component.translatable("entity.minecraft.falling_block_type", this.blockState.getBlock().getName());
   }

   public static FallingBlockEntity fall(Level arg0_m27e52a23f4fe2e4e, BlockPos arg1_m27e52a23f4fe2e4e, BlockState arg2_m27e52a23f4fe2e4e) {
      FallingBlockEntity local3_3_m27e52a23f4fe2e4e = new FallingBlockEntity(
         arg0_m27e52a23f4fe2e4e,
         arg1_m27e52a23f4fe2e4e.getX() + 0.5,
         arg1_m27e52a23f4fe2e4e.getY(),
         arg1_m27e52a23f4fe2e4e.getZ() + 0.5,
         arg2_m27e52a23f4fe2e4e.hasProperty(BlockStateProperties.WATERLOGGED)
            ? arg2_m27e52a23f4fe2e4e.setValue(BlockStateProperties.WATERLOGGED, false)
            : arg2_m27e52a23f4fe2e4e
      );
      arg0_m27e52a23f4fe2e4e.setBlock(arg1_m27e52a23f4fe2e4e, arg2_m27e52a23f4fe2e4e.getFluidState().createLegacyBlock(), 3);
      arg0_m27e52a23f4fe2e4e.addFreshEntity(local3_3_m27e52a23f4fe2e4e);
      return local3_3_m27e52a23f4fe2e4e;
   }

   public void setStartPos(BlockPos arg0_m03cd3bf4d117c0a5) {
      this.entityData.set(DATA_START_POS, arg0_m03cd3bf4d117c0a5);
   }

   @Override
   public boolean displayFireAnimation() {
      return false;
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_mc432f8352123f976) {
      super.recreateFromPacket(arg0_mc432f8352123f976);
      this.blockState = Block.stateById(arg0_mc432f8352123f976.getData());
      this.blocksBuilding = true;
      double local2_1_mc432f8352123f976 = arg0_mc432f8352123f976.getX();
      double local4_2_mc432f8352123f976 = arg0_mc432f8352123f976.getY();
      double local6_3_mc432f8352123f976 = arg0_mc432f8352123f976.getZ();
      this.setPos(local2_1_mc432f8352123f976, local4_2_mc432f8352123f976, local6_3_mc432f8352123f976);
      this.setStartPos(this.blockPosition());
   }

   @Nullable
   @Override
   public Entity teleport(TeleportTransition arg0_m7355e58f0affa2bc) {
      ResourceKey<Level> local2_1_m7355e58f0affa2bc = arg0_m7355e58f0affa2bc.newLevel().dimension();
      ResourceKey<Level> local3_2_m7355e58f0affa2bc = this.level().dimension();
      boolean local4_6_m7355e58f0affa2bc = (local3_2_m7355e58f0affa2bc == Level.END || local2_1_m7355e58f0affa2bc == Level.END)
         && local3_2_m7355e58f0affa2bc != local2_1_m7355e58f0affa2bc;
      Entity local5_7_m7355e58f0affa2bc = super.teleport(arg0_m7355e58f0affa2bc);
      this.forceTickAfterTeleportToDuplicate = local5_7_m7355e58f0affa2bc != null && local4_6_m7355e58f0affa2bc;
      return local5_7_m7355e58f0affa2bc;
   }

   public BlockState getBlockState() {
      return this.blockState;
   }

   @Override
   public void fillCrashReportCategory(CrashReportCategory arg0_me4055d37a334cb52) {
      super.fillCrashReportCategory(arg0_me4055d37a334cb52);
      arg0_me4055d37a334cb52.setDetail("Immitating BlockState", this.blockState.toString());
   }

   private FallingBlockEntity(
      Level arg0_m545968935e57e8c9,
      double arg1_m545968935e57e8c9,
      double arg2_m545968935e57e8c9,
      double arg3_m545968935e57e8c9,
      BlockState arg4_m545968935e57e8c9
   ) {
      this(EntityType.FALLING_BLOCK, arg0_m545968935e57e8c9);
      this.blockState = arg4_m545968935e57e8c9;
      this.blocksBuilding = true;
      this.setPos(arg1_m545968935e57e8c9, arg2_m545968935e57e8c9, arg3_m545968935e57e8c9);
      this.setDeltaMovement(Vec3.ZERO);
      this.xo = arg1_m545968935e57e8c9;
      this.yo = arg2_m545968935e57e8c9;
      this.zo = arg3_m545968935e57e8c9;
      this.setStartPos(this.blockPosition());
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m47b09ae5bd6e60b3) {
      arg0_m47b09ae5bd6e60b3.put("BlockState", NbtUtils.writeBlockState(this.blockState));
      arg0_m47b09ae5bd6e60b3.putInt("Time", this.time);
      arg0_m47b09ae5bd6e60b3.putBoolean("DropItem", this.dropItem);
      arg0_m47b09ae5bd6e60b3.putBoolean("HurtEntities", this.hurtEntities);
      arg0_m47b09ae5bd6e60b3.putFloat("FallHurtAmount", this.fallDamagePerDistance);
      arg0_m47b09ae5bd6e60b3.putInt("FallHurtMax", this.fallDamageMax);
      if (this.blockData != null) {
         arg0_m47b09ae5bd6e60b3.put("TileEntityData", this.blockData);
      }

      arg0_m47b09ae5bd6e60b3.putBoolean("CancelDrop", this.cancelDrop);
   }

   public void setHurtsEntities(float arg0_m43768b82376cd249, int arg1_m43768b82376cd249) {
      this.hurtEntities = true;
      this.fallDamagePerDistance = arg0_m43768b82376cd249;
      this.fallDamageMax = arg1_m43768b82376cd249;
   }

   public void disableDrop() {
      this.cancelDrop = true;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m632ae6763030a0c7) {
      this.blockState = NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), arg0_m632ae6763030a0c7.getCompound("BlockState"));
      this.time = arg0_m632ae6763030a0c7.getInt("Time");
      if (arg0_m632ae6763030a0c7.contains("HurtEntities", 99)) {
         this.hurtEntities = arg0_m632ae6763030a0c7.getBoolean("HurtEntities");
         this.fallDamagePerDistance = arg0_m632ae6763030a0c7.getFloat("FallHurtAmount");
         this.fallDamageMax = arg0_m632ae6763030a0c7.getInt("FallHurtMax");
      } else if (this.blockState.is(BlockTags.ANVIL)) {
         this.hurtEntities = true;
      }

      if (arg0_m632ae6763030a0c7.contains("DropItem", 99)) {
         this.dropItem = arg0_m632ae6763030a0c7.getBoolean("DropItem");
      }

      if (arg0_m632ae6763030a0c7.contains("TileEntityData", 10)) {
         this.blockData = arg0_m632ae6763030a0c7.getCompound("TileEntityData").copy();
      }

      this.cancelDrop = arg0_m632ae6763030a0c7.getBoolean("CancelDrop");
      if (this.blockState.isAir()) {
         this.blockState = Blocks.SAND.defaultBlockState();
      }
   }

   public BlockPos getStartPos() {
      return this.entityData.get(DATA_START_POS);
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.NONE;
   }
}
