package net.minecraft.world.entity.decoration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.PaintingVariantTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Painting extends HangingEntity implements VariantHolder<Holder<PaintingVariant>> {
   private static final EntityDataAccessor<Holder<PaintingVariant>> DATA_PAINTING_VARIANT_ID = SynchedEntityData.defineId(
      Painting.class, EntityDataSerializers.PAINTING_VARIANT
   );
   public static final MapCodec<Holder<PaintingVariant>> VARIANT_MAP_CODEC = PaintingVariant.CODEC.fieldOf("variant");
   public static final Codec<Holder<PaintingVariant>> VARIANT_CODEC = VARIANT_MAP_CODEC.codec();
   public static final float DEPTH = 0.0625F;

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m5f2d4db76005019e) {
      VARIANT_CODEC.encodeStart(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), this.getVariant())
         .ifSuccess(arg1_m2f081359ca894006 -> arg0_m5f2d4db76005019e.merge((CompoundTag)arg1_m2f081359ca894006));
      arg0_m5f2d4db76005019e.putByte("facing", (byte)this.direction.get2DDataValue());
      super.addAdditionalSaveData(arg0_m5f2d4db76005019e);
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_m3c2b2ba128245c60) {
      super.recreateFromPacket(arg0_m3c2b2ba128245c60);
      this.setDirection(Direction.from3DDataValue(arg0_m3c2b2ba128245c60.getData()));
   }

   @Override
   public Vec3 trackingPosition() {
      return Vec3.atLowerCornerOf(this.pos);
   }

   private double offsetForPaintingSize(int arg0_me2d1a8585d852377) {
      return arg0_me2d1a8585d852377 % 2 == 0 ? 0.5 : 0.0;
   }

   public Painting(
      Level arg0_m80ba07ebd2d7c1f5, BlockPos arg1_m80ba07ebd2d7c1f5, Direction arg2_m80ba07ebd2d7c1f5, Holder<PaintingVariant> arg3_m80ba07ebd2d7c1f5
   ) {
      this(arg0_m80ba07ebd2d7c1f5, arg1_m80ba07ebd2d7c1f5);
      this.setVariant(arg3_m80ba07ebd2d7c1f5);
      this.setDirection(arg2_m80ba07ebd2d7c1f5);
   }

   @Override
   public void playPlacementSound() {
      this.playSound(SoundEvents.PAINTING_PLACE, 1.0F, 1.0F);
   }

   @Override
   public void moveTo(
      double arg0_m489f26a8423926e7, double arg1_m489f26a8423926e7, double arg2_m489f26a8423926e7, float arg3_m489f26a8423926e7, float arg4_m489f26a8423926e7
   ) {
      this.setPos(arg0_m489f26a8423926e7, arg1_m489f26a8423926e7, arg2_m489f26a8423926e7);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_ma6c22421b8412d74) {
      arg0_ma6c22421b8412d74.define(DATA_PAINTING_VARIANT_ID, this.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT).getAny().orElseThrow());
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_mdeb97077d6f5b9fa) {
      if (DATA_PAINTING_VARIANT_ID.equals(arg0_mdeb97077d6f5b9fa)) {
         this.recalculateBoundingBox();
      }
   }

   @Override
   public ItemStack getPickResult() {
      return new ItemStack(Items.PAINTING);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mab9929edebf0d675) {
      VARIANT_CODEC.parse(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), arg0_mab9929edebf0d675).ifSuccess(this::setVariant);
      this.direction = Direction.from2DDataValue(arg0_mab9929edebf0d675.getByte("facing"));
      super.readAdditionalSaveData(arg0_mab9929edebf0d675);
      this.setDirection(this.direction);
   }

   public Holder<PaintingVariant> getVariant() {
      return this.entityData.get(DATA_PAINTING_VARIANT_ID);
   }

   @Override
   public void dropItem(ServerLevel arg0_m202d02bd3258807f, @Nullable Entity arg1_m202d02bd3258807f) {
      if (arg0_m202d02bd3258807f.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
         this.playSound(SoundEvents.PAINTING_BREAK, 1.0F, 1.0F);
         if (arg1_m202d02bd3258807f instanceof Player local3_1_m202d02bd3258807f && local3_1_m202d02bd3258807f.hasInfiniteMaterials()) {
            return;
         }

         this.spawnAtLocation(arg0_m202d02bd3258807f, Items.PAINTING);
      }
   }

   private Painting(Level arg0_m91b2fd1b28a12716, BlockPos arg1_m91b2fd1b28a12716) {
      super(EntityType.PAINTING, arg0_m91b2fd1b28a12716, arg1_m91b2fd1b28a12716);
   }

   public static Optional<Painting> create(Level arg0_me743adbb363bd316, BlockPos arg1_me743adbb363bd316, Direction arg2_me743adbb363bd316) {
      Painting local3_1_me743adbb363bd316 = new Painting(arg0_me743adbb363bd316, arg1_me743adbb363bd316);
      List<Holder<PaintingVariant>> local4_2_me743adbb363bd316 = new ArrayList<>();
      arg0_me743adbb363bd316.registryAccess()
         .lookupOrThrow(Registries.PAINTING_VARIANT)
         .getTagOrEmpty(PaintingVariantTags.PLACEABLE)
         .forEach(local4_2_me743adbb363bd316::add);
      if (local4_2_me743adbb363bd316.isEmpty()) {
         return Optional.empty();
      }

      local3_1_me743adbb363bd316.setDirection(arg2_me743adbb363bd316);
      local4_2_me743adbb363bd316.removeIf(arg1_m34bc88fc05d4026a -> {
         local3_1_me743adbb363bd316.setVariant((Holder<PaintingVariant>)arg1_m34bc88fc05d4026a);
         return !local3_1_me743adbb363bd316.survives();
      });
      if (local4_2_me743adbb363bd316.isEmpty()) {
         return Optional.empty();
      }

      int local5_5_me743adbb363bd316 = local4_2_me743adbb363bd316.stream().mapToInt(Painting::variantArea).max().orElse(0);
      local4_2_me743adbb363bd316.removeIf(arg1_m3b776f1e1677e417 -> variantArea((Holder<PaintingVariant>)arg1_m3b776f1e1677e417) < local5_5_me743adbb363bd316);
      Optional<Holder<PaintingVariant>> local6_6_me743adbb363bd316 = Util.getRandomSafe(local4_2_me743adbb363bd316, local3_1_me743adbb363bd316.random);
      if (local6_6_me743adbb363bd316.isEmpty()) {
         return Optional.empty();
      }

      local3_1_me743adbb363bd316.setVariant(local6_6_me743adbb363bd316.get());
      local3_1_me743adbb363bd316.setDirection(arg2_me743adbb363bd316);
      return Optional.of(local3_1_me743adbb363bd316);
   }

   @Override
   public void lerpTo(
      double arg0_m0b67eb9f25236fde,
      double arg1_m0b67eb9f25236fde,
      double arg2_m0b67eb9f25236fde,
      float arg3_m0b67eb9f25236fde,
      float arg4_m0b67eb9f25236fde,
      int arg5_m0b67eb9f25236fde
   ) {
      this.setPos(arg0_m0b67eb9f25236fde, arg1_m0b67eb9f25236fde, arg2_m0b67eb9f25236fde);
   }

   private static int variantArea(Holder<PaintingVariant> arg0_mfd806b3d2d60e26f) {
      return arg0_mfd806b3d2d60e26f.value().area();
   }

   @Override
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_m9f14e57844d3ad7e) {
      return new ClientboundAddEntityPacket(this, this.direction.get3DDataValue(), this.getPos());
   }

   @Override
   protected AABB calculateBoundingBox(BlockPos arg0_m6b34d998bdb2f6af, Direction arg1_m6b34d998bdb2f6af) {
      float local3_1_m6b34d998bdb2f6af = 0.46875F;
      Vec3 local4_2_m6b34d998bdb2f6af = Vec3.atCenterOf(arg0_m6b34d998bdb2f6af).relative(arg1_m6b34d998bdb2f6af, -0.46875);
      PaintingVariant local5_3_m6b34d998bdb2f6af = this.getVariant().value();
      double local6_4_m6b34d998bdb2f6af = this.offsetForPaintingSize(local5_3_m6b34d998bdb2f6af.width());
      double local8_5_m6b34d998bdb2f6af = this.offsetForPaintingSize(local5_3_m6b34d998bdb2f6af.height());
      Direction local10_6_m6b34d998bdb2f6af = arg1_m6b34d998bdb2f6af.getCounterClockWise();
      Vec3 local11_7_m6b34d998bdb2f6af = local4_2_m6b34d998bdb2f6af.relative(local10_6_m6b34d998bdb2f6af, local6_4_m6b34d998bdb2f6af)
         .relative(Direction.UP, local8_5_m6b34d998bdb2f6af);
      Direction.Axis local12_8_m6b34d998bdb2f6af = arg1_m6b34d998bdb2f6af.getAxis();
      double local13_11_m6b34d998bdb2f6af = local12_8_m6b34d998bdb2f6af == Direction.Axis.X ? 0.0625 : local5_3_m6b34d998bdb2f6af.width();
      double local15_12_m6b34d998bdb2f6af = local5_3_m6b34d998bdb2f6af.height();
      double local17_15_m6b34d998bdb2f6af = local12_8_m6b34d998bdb2f6af == Direction.Axis.Z ? 0.0625 : local5_3_m6b34d998bdb2f6af.width();
      return AABB.ofSize(local11_7_m6b34d998bdb2f6af, local13_11_m6b34d998bdb2f6af, local15_12_m6b34d998bdb2f6af, local17_15_m6b34d998bdb2f6af);
   }

   public void setVariant(Holder<PaintingVariant> arg0_m3bab713491d7f9a6) {
      this.entityData.set(DATA_PAINTING_VARIANT_ID, arg0_m3bab713491d7f9a6);
   }

   public Painting(EntityType<? extends Painting> arg0_m448c667f3dfc3f57, Level arg1_m448c667f3dfc3f57) {
      super(arg0_m448c667f3dfc3f57, arg1_m448c667f3dfc3f57);
   }
}
