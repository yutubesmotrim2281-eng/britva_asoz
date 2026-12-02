package net.minecraft.world.entity;

import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;

public interface Leashable {
   String LEASH_TAG = "leash";
   double LEASH_TOO_FAR_DIST = 10.0;
   double LEASH_ELASTIC_DIST = 6.0;

   @Nullable
   default Entity getLeashHolder() {
      return getLeashHolder((Entity & Leashable)this);
   }

   default void removeLeash() {
      dropLeash((Entity & Leashable)this, true, false);
   }

   private static <E extends Entity & Leashable> void restoreLeashFromSave(E arg0_m8c861718f459a9b1, Leashable.LeashData arg1_m8c861718f459a9b1) {
      if (arg1_m8c861718f459a9b1.delayedLeashInfo != null && arg0_m8c861718f459a9b1.level() instanceof ServerLevel local2_1_m8c861718f459a9b1) {
         Optional<UUID> local3_2_m8c861718f459a9b1 = arg1_m8c861718f459a9b1.delayedLeashInfo.left();
         Optional<BlockPos> local4_3_m8c861718f459a9b1 = arg1_m8c861718f459a9b1.delayedLeashInfo.right();
         if (local3_2_m8c861718f459a9b1.isPresent()) {
            Entity local5_4_m8c861718f459a9b1 = local2_1_m8c861718f459a9b1.getEntity(local3_2_m8c861718f459a9b1.get());
            if (local5_4_m8c861718f459a9b1 != null) {
               setLeashedTo(arg0_m8c861718f459a9b1, local5_4_m8c861718f459a9b1, true);
               return;
            }
         } else if (local4_3_m8c861718f459a9b1.isPresent()) {
            setLeashedTo(arg0_m8c861718f459a9b1, LeashFenceKnotEntity.getOrCreateKnot(local2_1_m8c861718f459a9b1, local4_3_m8c861718f459a9b1.get()), true);
            return;
         }

         if (arg0_m8c861718f459a9b1.tickCount > 100) {
            arg0_m8c861718f459a9b1.spawnAtLocation(local2_1_m8c861718f459a9b1, Items.LEAD);
            arg0_m8c861718f459a9b1.setLeashData(null);
         }
      }
   }

   @Nullable
   private static <E extends Entity & Leashable> Entity getLeashHolder(E arg0_m2ff7a86327c27919) {
      Leashable.LeashData local1_1_m2ff7a86327c27919 = arg0_m2ff7a86327c27919.getLeashData();
      if (local1_1_m2ff7a86327c27919 == null) {
         return null;
      }

      if (local1_1_m2ff7a86327c27919.delayedLeashHolderId != 0 && arg0_m2ff7a86327c27919.level().isClientSide) {
         Entity local2_3_m2ff7a86327c27919 = arg0_m2ff7a86327c27919.level().getEntity(local1_1_m2ff7a86327c27919.delayedLeashHolderId);
         if (local2_3_m2ff7a86327c27919 instanceof Entity) {
            local1_1_m2ff7a86327c27919.setLeashHolder(local2_3_m2ff7a86327c27919);
         }
      }

      return local1_1_m2ff7a86327c27919.leashHolder;
   }

   default boolean canHaveALeashAttachedToIt() {
      return this.canBeLeashed() && !this.isLeashed();
   }

   private static <E extends Entity & Leashable> void legacyElasticRangeLeashBehaviour(
      E arg0_me6ca11ede963e682, Entity arg1_me6ca11ede963e682, float arg2_me6ca11ede963e682
   ) {
      double local3_1_me6ca11ede963e682 = (arg1_me6ca11ede963e682.getX() - arg0_me6ca11ede963e682.getX()) / arg2_me6ca11ede963e682;
      double local5_2_me6ca11ede963e682 = (arg1_me6ca11ede963e682.getY() - arg0_me6ca11ede963e682.getY()) / arg2_me6ca11ede963e682;
      double local7_3_me6ca11ede963e682 = (arg1_me6ca11ede963e682.getZ() - arg0_me6ca11ede963e682.getZ()) / arg2_me6ca11ede963e682;
      arg0_me6ca11ede963e682.setDeltaMovement(
         arg0_me6ca11ede963e682.getDeltaMovement()
            .add(
               Math.copySign(local3_1_me6ca11ede963e682 * local3_1_me6ca11ede963e682 * 0.4, local3_1_me6ca11ede963e682),
               Math.copySign(local5_2_me6ca11ede963e682 * local5_2_me6ca11ede963e682 * 0.4, local5_2_me6ca11ede963e682),
               Math.copySign(local7_3_me6ca11ede963e682 * local7_3_me6ca11ede963e682 * 0.4, local7_3_me6ca11ede963e682)
            )
      );
   }

   default void setLeashedTo(Entity arg0_m0ad19b84bf0de069, boolean arg1_m0ad19b84bf0de069) {
      setLeashedTo((Entity & Leashable)this, arg0_m0ad19b84bf0de069, arg1_m0ad19b84bf0de069);
   }

   default boolean isLeashed() {
      return this.getLeashData() != null && this.getLeashData().leashHolder != null;
   }

   default void writeLeashData(CompoundTag arg0_m17e9962f165fe99b, @Nullable Leashable.LeashData arg1_m17e9962f165fe99b) {
      if (arg1_m17e9962f165fe99b != null) {
         Either<UUID, BlockPos> local3_1_m17e9962f165fe99b = arg1_m17e9962f165fe99b.delayedLeashInfo;
         if (arg1_m17e9962f165fe99b.leashHolder instanceof LeashFenceKnotEntity local4_2_m17e9962f165fe99b) {
            local3_1_m17e9962f165fe99b = Either.right(local4_2_m17e9962f165fe99b.getPos());
         } else if (arg1_m17e9962f165fe99b.leashHolder != null) {
            local3_1_m17e9962f165fe99b = Either.left(arg1_m17e9962f165fe99b.leashHolder.getUUID());
         }

         if (local3_1_m17e9962f165fe99b != null) {
            arg0_m17e9962f165fe99b.put("leash", local3_1_m17e9962f165fe99b.map(arg0_m9ca79c82769ef7c1 -> {
               CompoundTag local1_1_m9ca79c82769ef7c1 = new CompoundTag();
               local1_1_m9ca79c82769ef7c1.putUUID("UUID", arg0_m9ca79c82769ef7c1);
               return local1_1_m9ca79c82769ef7c1;
            }, NbtUtils::writeBlockPos));
         }
      }
   }

   default void dropLeash() {
      dropLeash((Entity & Leashable)this, true, true);
   }

   default boolean canBeLeashed() {
      return true;
   }

   void setLeashData(@Nullable Leashable.LeashData var1);

   @Nullable
   Leashable.LeashData getLeashData();

   @Nullable
   private static Leashable.LeashData readLeashDataInternal(CompoundTag arg0_mb6e679bf4c67f8de) {
      if (arg0_mb6e679bf4c67f8de.contains("leash", 10)) {
         return new Leashable.LeashData(Either.left(arg0_mb6e679bf4c67f8de.getCompound("leash").getUUID("UUID")));
      }

      if (arg0_mb6e679bf4c67f8de.contains("leash", 11)) {
         Either<UUID, BlockPos> local1_2_mb6e679bf4c67f8de = NbtUtils.readBlockPos(arg0_mb6e679bf4c67f8de, "leash").<Either<UUID, BlockPos>>map(Either::right).orElse(null);
         if (local1_2_mb6e679bf4c67f8de != null) {
            return new Leashable.LeashData(local1_2_mb6e679bf4c67f8de);
         }
      }

      return null;
   }

   default void onLeashRemoved() {
   }

   default void leashTooFarBehaviour() {
      this.dropLeash();
   }

   static <E extends Entity & Leashable> void tickLeash(ServerLevel arg0_m02ef71ef52636a82, E arg1_m02ef71ef52636a82) {
      Leashable.LeashData local2_1_m02ef71ef52636a82 = arg1_m02ef71ef52636a82.getLeashData();
      if (local2_1_m02ef71ef52636a82 != null && local2_1_m02ef71ef52636a82.delayedLeashInfo != null) {
         restoreLeashFromSave(arg1_m02ef71ef52636a82, local2_1_m02ef71ef52636a82);
      }

      if (local2_1_m02ef71ef52636a82 != null && local2_1_m02ef71ef52636a82.leashHolder != null) {
         if (!arg1_m02ef71ef52636a82.isAlive() || !local2_1_m02ef71ef52636a82.leashHolder.isAlive()) {
            if (arg0_m02ef71ef52636a82.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
               arg1_m02ef71ef52636a82.dropLeash();
            } else {
               arg1_m02ef71ef52636a82.removeLeash();
            }
         }

         Entity local3_6_m02ef71ef52636a82 = arg1_m02ef71ef52636a82.getLeashHolder();
         if (local3_6_m02ef71ef52636a82 != null && local3_6_m02ef71ef52636a82.level() == arg1_m02ef71ef52636a82.level()) {
            float local4_7_m02ef71ef52636a82 = arg1_m02ef71ef52636a82.distanceTo(local3_6_m02ef71ef52636a82);
            if (!arg1_m02ef71ef52636a82.handleLeashAtDistance(local3_6_m02ef71ef52636a82, local4_7_m02ef71ef52636a82)) {
               return;
            }

            if (local4_7_m02ef71ef52636a82 > 10.0) {
               arg1_m02ef71ef52636a82.leashTooFarBehaviour();
            } else if (local4_7_m02ef71ef52636a82 > 6.0) {
               arg1_m02ef71ef52636a82.elasticRangeLeashBehaviour(local3_6_m02ef71ef52636a82, local4_7_m02ef71ef52636a82);
               arg1_m02ef71ef52636a82.checkSlowFallDistance();
            } else {
               arg1_m02ef71ef52636a82.closeRangeLeashBehaviour(local3_6_m02ef71ef52636a82);
            }
         }
      }
   }

   default void setDelayedLeashHolderId(int arg0_m83d6584e454b2352) {
      this.setLeashData(new Leashable.LeashData(arg0_m83d6584e454b2352));
      dropLeash((Entity & Leashable)this, false, false);
   }

   default void readLeashData(CompoundTag arg0_m942f2bdecf929071) {
      Leashable.LeashData local2_1_m942f2bdecf929071 = readLeashDataInternal(arg0_m942f2bdecf929071);
      if (this.getLeashData() != null && local2_1_m942f2bdecf929071 == null) {
         this.removeLeash();
      }

      this.setLeashData(local2_1_m942f2bdecf929071);
   }

   default boolean mayBeLeashed() {
      return this.getLeashData() != null;
   }

   private static <E extends Entity & Leashable> void setLeashedTo(E arg0_md7e2102e24d03079, Entity arg1_md7e2102e24d03079, boolean arg2_md7e2102e24d03079) {
      Leashable.LeashData local3_1_md7e2102e24d03079 = arg0_md7e2102e24d03079.getLeashData();
      if (local3_1_md7e2102e24d03079 == null) {
         local3_1_md7e2102e24d03079 = new Leashable.LeashData(arg1_md7e2102e24d03079);
         arg0_md7e2102e24d03079.setLeashData(local3_1_md7e2102e24d03079);
      } else {
         local3_1_md7e2102e24d03079.setLeashHolder(arg1_md7e2102e24d03079);
      }

      if (arg2_md7e2102e24d03079 && arg0_md7e2102e24d03079.level() instanceof ServerLevel local4_4_md7e2102e24d03079) {
         local4_4_md7e2102e24d03079.getChunkSource()
            .broadcast(arg0_md7e2102e24d03079, new ClientboundSetEntityLinkPacket(arg0_md7e2102e24d03079, arg1_md7e2102e24d03079));
      }

      if (arg0_md7e2102e24d03079.isPassenger()) {
         arg0_md7e2102e24d03079.stopRiding();
      }
   }

   default boolean handleLeashAtDistance(Entity arg0_ma6f7b1c58f0de747, float arg1_ma6f7b1c58f0de747) {
      return true;
   }

   default void closeRangeLeashBehaviour(Entity arg0_mf906a3bfab164e04) {
   }

   private static <E extends Entity & Leashable> void dropLeash(E arg0_m13fd8b7427528513, boolean arg1_m13fd8b7427528513, boolean arg2_m13fd8b7427528513) {
      Leashable.LeashData local3_1_m13fd8b7427528513 = arg0_m13fd8b7427528513.getLeashData();
      if (local3_1_m13fd8b7427528513 != null && local3_1_m13fd8b7427528513.leashHolder != null) {
         arg0_m13fd8b7427528513.setLeashData(null);
         arg0_m13fd8b7427528513.onLeashRemoved();
         if (arg0_m13fd8b7427528513.level() instanceof ServerLevel local4_2_m13fd8b7427528513) {
            if (arg2_m13fd8b7427528513) {
               arg0_m13fd8b7427528513.spawnAtLocation(local4_2_m13fd8b7427528513, Items.LEAD);
            }

            if (arg1_m13fd8b7427528513) {
               local4_2_m13fd8b7427528513.getChunkSource().broadcast(arg0_m13fd8b7427528513, new ClientboundSetEntityLinkPacket(arg0_m13fd8b7427528513, null));
            }
         }
      }
   }

   default void elasticRangeLeashBehaviour(Entity arg0_mff6f166335ae011f, float arg1_mff6f166335ae011f) {
      legacyElasticRangeLeashBehaviour((Entity & Leashable)this, arg0_mff6f166335ae011f, arg1_mff6f166335ae011f);
   }

   final class LeashData {
      int delayedLeashHolderId;
      @Nullable
      public Entity leashHolder;
      @Nullable
      public Either<UUID, BlockPos> delayedLeashInfo;

      LeashData(Entity arg0_mfd8259d3db8069bd) {
         this.leashHolder = arg0_mfd8259d3db8069bd;
      }

      LeashData(Either<UUID, BlockPos> arg0_m7efe5e257ce40e4c) {
         this.delayedLeashInfo = arg0_m7efe5e257ce40e4c;
      }

      LeashData(int arg0_md8cb89b523782870) {
         this.delayedLeashHolderId = arg0_md8cb89b523782870;
      }

      public void setLeashHolder(Entity arg0_m5a3ed2f5b956b5e3) {
         this.leashHolder = arg0_m5a3ed2f5b956b5e3;
         this.delayedLeashInfo = null;
         this.delayedLeashHolderId = 0;
      }
   }
}
