package net.minecraft.world.entity.decoration;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.Validate;

public class ItemFrame extends HangingEntity {
   private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(ItemFrame.class, EntityDataSerializers.ITEM_STACK);
   private static final EntityDataAccessor<Integer> DATA_ROTATION = SynchedEntityData.defineId(ItemFrame.class, EntityDataSerializers.INT);
   public static final int NUM_ROTATIONS = 8;
   private static final float DEPTH = 0.0625F;
   private static final float WIDTH = 0.75F;
   private static final float HEIGHT = 0.75F;
   private float dropChance = 1.0F;
   private boolean fixed;

   @Override
   protected void setDirection(Direction arg0_m6ebe2bd7a953ff86) {
      Validate.notNull(arg0_m6ebe2bd7a953ff86);
      this.direction = arg0_m6ebe2bd7a953ff86;
      if (arg0_m6ebe2bd7a953ff86.getAxis().isHorizontal()) {
         this.setXRot(0.0F);
         this.setYRot(this.direction.get2DDataValue() * 90);
      } else {
         this.setXRot(-90 * arg0_m6ebe2bd7a953ff86.getAxisDirection().getStep());
         this.setYRot(0.0F);
      }

      this.xRotO = this.getXRot();
      this.yRotO = this.getYRot();
      this.recalculateBoundingBox();
   }

   public void setRotation(int arg0_m2a4abf7ceb878788) {
      this.setRotation(arg0_m2a4abf7ceb878788, true);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_me8ad255365334183) {
      if (arg0_me8ad255365334183.equals(DATA_ITEM)) {
         this.onItemChanged(this.getItem());
      }
   }

   @Override
   public void dropItem(ServerLevel arg0_mcee085e9960e36b7, @Nullable Entity arg1_mcee085e9960e36b7) {
      this.playSound(this.getBreakSound(), 1.0F, 1.0F);
      this.dropItem(arg0_mcee085e9960e36b7, arg1_mcee085e9960e36b7, true);
      this.gameEvent(GameEvent.BLOCK_CHANGE, arg1_mcee085e9960e36b7);
   }

   @Override
   public void move(MoverType arg0_m9148ded28759dd2c, Vec3 arg1_m9148ded28759dd2c) {
      if (!this.fixed) {
         super.move(arg0_m9148ded28759dd2c, arg1_m9148ded28759dd2c);
      }
   }

   @Override
   public void push(double arg0_m901f8538f5615143, double arg1_m901f8538f5615143, double arg2_m901f8538f5615143) {
      if (!this.fixed) {
         super.push(arg0_m901f8538f5615143, arg1_m901f8538f5615143, arg2_m901f8538f5615143);
      }
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_m84a293f715201627) {
      super.recreateFromPacket(arg0_m84a293f715201627);
      this.setDirection(Direction.from3DDataValue(arg0_m84a293f715201627.getData()));
   }

   private void setRotation(int arg0_m585b2ab1c025f3c4, boolean arg1_m585b2ab1c025f3c4) {
      this.getEntityData().set(DATA_ROTATION, arg0_m585b2ab1c025f3c4 % 8);
      if (arg1_m585b2ab1c025f3c4 && this.pos != null) {
         this.level().updateNeighbourForOutputSignal(this.pos, Blocks.AIR);
      }
   }

   public SoundEvent getAddItemSound() {
      return SoundEvents.ITEM_FRAME_ADD_ITEM;
   }

   @Override
   public boolean survives() {
      if (this.fixed) {
         return true;
      }

      if (!this.level().noCollision(this)) {
         return false;
      }

      BlockState local1_3_mece398d8e50b98b0 = this.level().getBlockState(this.pos.relative(this.direction.getOpposite()));
      return !local1_3_mece398d8e50b98b0.isSolid() && (!this.direction.getAxis().isHorizontal() || !DiodeBlock.isDiode(local1_3_mece398d8e50b98b0))
         ? false
         : this.level().getEntities(this, this.getBoundingBox(), HANGING_ENTITY).isEmpty();
   }

   public SoundEvent getRemoveItemSound() {
      return SoundEvents.ITEM_FRAME_REMOVE_ITEM;
   }

   @Override
   protected AABB calculateBoundingBox(BlockPos arg0_m3bc2f4f80be6b048, Direction arg1_m3bc2f4f80be6b048) {
      float local3_1_m3bc2f4f80be6b048 = 0.46875F;
      Vec3 local4_2_m3bc2f4f80be6b048 = Vec3.atCenterOf(arg0_m3bc2f4f80be6b048).relative(arg1_m3bc2f4f80be6b048, -0.46875);
      Direction.Axis local5_3_m3bc2f4f80be6b048 = arg1_m3bc2f4f80be6b048.getAxis();
      double local6_6_m3bc2f4f80be6b048 = local5_3_m3bc2f4f80be6b048 == Direction.Axis.X ? 0.0625 : 0.75;
      double local8_9_m3bc2f4f80be6b048 = local5_3_m3bc2f4f80be6b048 == Direction.Axis.Y ? 0.0625 : 0.75;
      double local10_12_m3bc2f4f80be6b048 = local5_3_m3bc2f4f80be6b048 == Direction.Axis.Z ? 0.0625 : 0.75;
      return AABB.ofSize(local4_2_m3bc2f4f80be6b048, local6_6_m3bc2f4f80be6b048, local8_9_m3bc2f4f80be6b048, local10_12_m3bc2f4f80be6b048);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m9adadc5684a1deb7) {
      super.addAdditionalSaveData(arg0_m9adadc5684a1deb7);
      if (!this.getItem().isEmpty()) {
         arg0_m9adadc5684a1deb7.put("Item", this.getItem().save(this.registryAccess()));
         arg0_m9adadc5684a1deb7.putByte("ItemRotation", (byte)this.getRotation());
         arg0_m9adadc5684a1deb7.putFloat("ItemDropChance", this.dropChance);
      }

      arg0_m9adadc5684a1deb7.putByte("Facing", (byte)this.direction.get3DDataValue());
      arg0_m9adadc5684a1deb7.putBoolean("Invisible", this.isInvisible());
      arg0_m9adadc5684a1deb7.putBoolean("Fixed", this.fixed);
   }

   public ItemFrame(
      EntityType<? extends ItemFrame> arg0_m6470ac96c94866fc, Level arg1_m6470ac96c94866fc, BlockPos arg2_m6470ac96c94866fc, Direction arg3_m6470ac96c94866fc
   ) {
      super(arg0_m6470ac96c94866fc, arg1_m6470ac96c94866fc, arg2_m6470ac96c94866fc);
      this.setDirection(arg3_m6470ac96c94866fc);
   }

   @Override
   public void playPlacementSound() {
      this.playSound(this.getPlaceSound(), 1.0F, 1.0F);
   }

   private void onItemChanged(ItemStack arg0_m52024e88442a823f) {
      if (!arg0_m52024e88442a823f.isEmpty() && arg0_m52024e88442a823f.getFrame() != this) {
         arg0_m52024e88442a823f.setEntityRepresentation(this);
      }

      this.recalculateBoundingBox();
   }

   public void setItem(ItemStack arg0_m0b9ae987dfcb893e, boolean arg1_m0b9ae987dfcb893e) {
      if (!arg0_m0b9ae987dfcb893e.isEmpty()) {
         arg0_m0b9ae987dfcb893e = arg0_m0b9ae987dfcb893e.copyWithCount(1);
      }

      this.onItemChanged(arg0_m0b9ae987dfcb893e);
      this.getEntityData().set(DATA_ITEM, arg0_m0b9ae987dfcb893e);
      if (!arg0_m0b9ae987dfcb893e.isEmpty()) {
         this.playSound(this.getAddItemSound(), 1.0F, 1.0F);
      }

      if (arg1_m0b9ae987dfcb893e && this.pos != null) {
         this.level().updateNeighbourForOutputSignal(this.pos, Blocks.AIR);
      }
   }

   protected ItemStack getFrameItemStack() {
      return new ItemStack(Items.ITEM_FRAME);
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_mfeaed2fb2c474bea) {
      double local3_1_mfeaed2fb2c474bea = 16.0;
      local3_1_mfeaed2fb2c474bea *= 64.0 * getViewScale();
      return arg0_mfeaed2fb2c474bea < local3_1_mfeaed2fb2c474bea * local3_1_mfeaed2fb2c474bea;
   }

   public void setItem(ItemStack arg0_mb984a7f8d6dc2930) {
      this.setItem(arg0_mb984a7f8d6dc2930, true);
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_maf500108bab45e4e, DamageSource arg1_maf500108bab45e4e, float arg2_maf500108bab45e4e) {
      if (!this.fixed) {
         if (this.isInvulnerableToBase(arg1_maf500108bab45e4e)) {
            return false;
         } else if (this.shouldDamageDropItem(arg1_maf500108bab45e4e)) {
            this.dropItem(arg0_maf500108bab45e4e, arg1_maf500108bab45e4e.getEntity(), false);
            this.gameEvent(GameEvent.BLOCK_CHANGE, arg1_maf500108bab45e4e.getEntity());
            this.playSound(this.getRemoveItemSound(), 1.0F, 1.0F);
            return true;
         } else {
            return super.hurtServer(arg0_maf500108bab45e4e, arg1_maf500108bab45e4e, arg2_maf500108bab45e4e);
         }
      } else {
         return canHurtWhenFixed(arg1_maf500108bab45e4e) && super.hurtServer(arg0_maf500108bab45e4e, arg1_maf500108bab45e4e, arg2_maf500108bab45e4e);
      }
   }

   public SoundEvent getPlaceSound() {
      return SoundEvents.ITEM_FRAME_PLACE;
   }

   public SoundEvent getBreakSound() {
      return SoundEvents.ITEM_FRAME_BREAK;
   }

   @Override
   public ItemStack getPickResult() {
      ItemStack local1_1_m4f8e628234f57315 = this.getItem();
      return local1_1_m4f8e628234f57315.isEmpty() ? this.getFrameItemStack() : local1_1_m4f8e628234f57315.copy();
   }

   public boolean hasFramedMap() {
      return this.getItem().has(DataComponents.MAP_ID);
   }

   @Nullable
   public MapId getFramedMapId(ItemStack arg0_mf9bedf9fa2a847dd) {
      return arg0_mf9bedf9fa2a847dd.get(DataComponents.MAP_ID);
   }

   private static boolean canHurtWhenFixed(DamageSource arg0_m4c6a2b463eb752b4) {
      return arg0_m4c6a2b463eb752b4.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || arg0_m4c6a2b463eb752b4.isCreativePlayer();
   }

   @Override
   public void kill(ServerLevel arg0_m1743f7e63c968d61) {
      this.removeFramedMap(this.getItem());
      super.kill(arg0_m1743f7e63c968d61);
   }

   public int getRotation() {
      return this.getEntityData().get(DATA_ROTATION);
   }

   @Override
   public float getVisualRotationYInDegrees() {
      Direction local1_1_mec01c5c39fc90e7e = this.getDirection();
      int local2_4_mec01c5c39fc90e7e = local1_1_mec01c5c39fc90e7e.getAxis().isVertical() ? 90 * local1_1_mec01c5c39fc90e7e.getAxisDirection().getStep() : 0;
      return Mth.wrapDegrees(180 + local1_1_mec01c5c39fc90e7e.get2DDataValue() * 90 + this.getRotation() * 45 + local2_4_mec01c5c39fc90e7e);
   }

   public SoundEvent getRotateItemSound() {
      return SoundEvents.ITEM_FRAME_ROTATE_ITEM;
   }

   private void dropItem(ServerLevel arg0_mc4de244b10358a95, @Nullable Entity arg1_mc4de244b10358a95, boolean arg2_mc4de244b10358a95) {
      if (!this.fixed) {
         ItemStack local4_1_mc4de244b10358a95 = this.getItem();
         this.setItem(ItemStack.EMPTY);
         if (!arg0_mc4de244b10358a95.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            if (arg1_mc4de244b10358a95 == null) {
               this.removeFramedMap(local4_1_mc4de244b10358a95);
            }
         } else {
            if (arg1_mc4de244b10358a95 instanceof Player local5_3_mc4de244b10358a95 && local5_3_mc4de244b10358a95.hasInfiniteMaterials()) {
               this.removeFramedMap(local4_1_mc4de244b10358a95);
               return;
            }

            if (arg2_mc4de244b10358a95) {
               this.spawnAtLocation(arg0_mc4de244b10358a95, this.getFrameItemStack());
            }

            if (!local4_1_mc4de244b10358a95.isEmpty()) {
               local4_1_mc4de244b10358a95 = local4_1_mc4de244b10358a95.copy();
               this.removeFramedMap(local4_1_mc4de244b10358a95);
               if (this.random.nextFloat() < this.dropChance) {
                  this.spawnAtLocation(arg0_mc4de244b10358a95, local4_1_mc4de244b10358a95);
               }
            }
         }
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m086fe9567aae0e39) {
      arg0_m086fe9567aae0e39.define(DATA_ITEM, ItemStack.EMPTY);
      arg0_m086fe9567aae0e39.define(DATA_ROTATION, 0);
   }

   public ItemStack getItem() {
      return this.getEntityData().get(DATA_ITEM);
   }

   @Override
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_m90ccac49e3b1a265) {
      return new ClientboundAddEntityPacket(this, this.direction.get3DDataValue(), this.getPos());
   }

   private void removeFramedMap(ItemStack arg0_m3eaffe51817a53d6) {
      MapId local2_1_m3eaffe51817a53d6 = this.getFramedMapId(arg0_m3eaffe51817a53d6);
      if (local2_1_m3eaffe51817a53d6 != null) {
         MapItemSavedData local3_2_m3eaffe51817a53d6 = MapItem.getSavedData(local2_1_m3eaffe51817a53d6, this.level());
         if (local3_2_m3eaffe51817a53d6 != null) {
            local3_2_m3eaffe51817a53d6.removedFromFrame(this.pos, this.getId());
         }
      }

      arg0_m3eaffe51817a53d6.setEntityRepresentation(null);
   }

   public int getAnalogOutput() {
      return this.getItem().isEmpty() ? 0 : this.getRotation() % 8 + 1;
   }

   @Override
   public boolean hurtClient(DamageSource arg0_mbba4b5550259fe29) {
      return this.fixed && !canHurtWhenFixed(arg0_mbba4b5550259fe29) ? false : !this.isInvulnerableToBase(arg0_mbba4b5550259fe29);
   }

   private boolean shouldDamageDropItem(DamageSource arg0_m36c6e1b7e3e0bc74) {
      return !arg0_m36c6e1b7e3e0bc74.is(DamageTypeTags.IS_EXPLOSION) && !this.getItem().isEmpty();
   }

   @Override
   public SlotAccess getSlot(int arg0_mf45c360d0607c35f) {
      return arg0_mf45c360d0607c35f == 0 ? SlotAccess.of(this::getItem, this::setItem) : super.getSlot(arg0_mf45c360d0607c35f);
   }

   public ItemFrame(EntityType<? extends ItemFrame> arg0_m038e54f8e91e543f, Level arg1_m038e54f8e91e543f) {
      super(arg0_m038e54f8e91e543f, arg1_m038e54f8e91e543f);
   }

   @Override
   public InteractionResult interact(Player arg0_m4de358f8deca8016, InteractionHand arg1_m4de358f8deca8016) {
      ItemStack local3_1_m4de358f8deca8016 = arg0_m4de358f8deca8016.getItemInHand(arg1_m4de358f8deca8016);
      boolean local4_4_m4de358f8deca8016 = !this.getItem().isEmpty();
      boolean local5_7_m4de358f8deca8016 = !local3_1_m4de358f8deca8016.isEmpty();
      if (this.fixed) {
         return InteractionResult.PASS;
      }

      if (!arg0_m4de358f8deca8016.level().isClientSide) {
         if (!local4_4_m4de358f8deca8016) {
            if (local5_7_m4de358f8deca8016 && !this.isRemoved()) {
               MapItemSavedData local6_9_m4de358f8deca8016 = MapItem.getSavedData(local3_1_m4de358f8deca8016, this.level());
               if (local6_9_m4de358f8deca8016 != null && local6_9_m4de358f8deca8016.isTrackedCountOverLimit(256)) {
                  return InteractionResult.FAIL;
               }

               this.setItem(local3_1_m4de358f8deca8016);
               this.gameEvent(GameEvent.BLOCK_CHANGE, arg0_m4de358f8deca8016);
               local3_1_m4de358f8deca8016.consume(1, arg0_m4de358f8deca8016);
               return InteractionResult.SUCCESS;
            } else {
               return InteractionResult.PASS;
            }
         } else {
            this.playSound(this.getRotateItemSound(), 1.0F, 1.0F);
            this.setRotation(this.getRotation() + 1);
            this.gameEvent(GameEvent.BLOCK_CHANGE, arg0_m4de358f8deca8016);
            return InteractionResult.SUCCESS;
         }
      } else {
         return (InteractionResult)(!local4_4_m4de358f8deca8016 && !local5_7_m4de358f8deca8016 ? InteractionResult.PASS : InteractionResult.SUCCESS);
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m46fc34a2b45d0ff8) {
      super.readAdditionalSaveData(arg0_m46fc34a2b45d0ff8);
      ItemStack local2_2_m46fc34a2b45d0ff8;
      if (arg0_m46fc34a2b45d0ff8.contains("Item", 10)) {
         CompoundTag local3_1_m46fc34a2b45d0ff8 = arg0_m46fc34a2b45d0ff8.getCompound("Item");
         local2_2_m46fc34a2b45d0ff8 = ItemStack.parse(this.registryAccess(), local3_1_m46fc34a2b45d0ff8).orElse(ItemStack.EMPTY);
      } else {
         local2_2_m46fc34a2b45d0ff8 = ItemStack.EMPTY;
      }

      ItemStack local3_5_m46fc34a2b45d0ff8 = this.getItem();
      if (!local3_5_m46fc34a2b45d0ff8.isEmpty() && !ItemStack.matches(local2_2_m46fc34a2b45d0ff8, local3_5_m46fc34a2b45d0ff8)) {
         this.removeFramedMap(local3_5_m46fc34a2b45d0ff8);
      }

      this.setItem(local2_2_m46fc34a2b45d0ff8, false);
      if (!local2_2_m46fc34a2b45d0ff8.isEmpty()) {
         this.setRotation(arg0_m46fc34a2b45d0ff8.getByte("ItemRotation"), false);
         if (arg0_m46fc34a2b45d0ff8.contains("ItemDropChance", 99)) {
            this.dropChance = arg0_m46fc34a2b45d0ff8.getFloat("ItemDropChance");
         }
      }

      this.setDirection(Direction.from3DDataValue(arg0_m46fc34a2b45d0ff8.getByte("Facing")));
      this.setInvisible(arg0_m46fc34a2b45d0ff8.getBoolean("Invisible"));
      this.fixed = arg0_m46fc34a2b45d0ff8.getBoolean("Fixed");
   }

   public ItemFrame(Level arg0_m957b5a93c4623f8d, BlockPos arg1_m957b5a93c4623f8d, Direction arg2_m957b5a93c4623f8d) {
      this(EntityType.ITEM_FRAME, arg0_m957b5a93c4623f8d, arg1_m957b5a93c4623f8d, arg2_m957b5a93c4623f8d);
   }
}
