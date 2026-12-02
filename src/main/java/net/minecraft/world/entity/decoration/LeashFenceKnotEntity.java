package net.minecraft.world.entity.decoration;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LeashFenceKnotEntity extends BlockAttachedEntity {
   public static final double OFFSET_Y = 0.375;

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mc19cccb083cf37b9) {
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m322273dc77fc885a) {
   }

   @Override
   public Vec3 getRopeHoldPosition(float arg0_md50f608754708aaa) {
      return this.getPosition(arg0_md50f608754708aaa).add(0.0, 0.2, 0.0);
   }

   @Override
   protected void recalculateBoundingBox() {
      this.setPosRaw(this.pos.getX() + 0.5, this.pos.getY() + 0.375, this.pos.getZ() + 0.5);
      double local1_1_me5482068bc6a2dc4 = this.getType().getWidth() / 2.0;
      double local3_2_me5482068bc6a2dc4 = this.getType().getHeight();
      this.setBoundingBox(
         new AABB(
            this.getX() - local1_1_me5482068bc6a2dc4,
            this.getY(),
            this.getZ() - local1_1_me5482068bc6a2dc4,
            this.getX() + local1_1_me5482068bc6a2dc4,
            this.getY() + local3_2_me5482068bc6a2dc4,
            this.getZ() + local1_1_me5482068bc6a2dc4
         )
      );
   }

   @Override
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_m0c34e07f1e859028) {
      return new ClientboundAddEntityPacket(this, 0, this.getPos());
   }

   @Override
   public ItemStack getPickResult() {
      return new ItemStack(Items.LEAD);
   }

   public void playPlacementSound() {
      this.playSound(SoundEvents.LEASH_KNOT_PLACE, 1.0F, 1.0F);
   }

   public LeashFenceKnotEntity(EntityType<? extends LeashFenceKnotEntity> arg0_m98fb90139e607774, Level arg1_m98fb90139e607774) {
      super(arg0_m98fb90139e607774, arg1_m98fb90139e607774);
   }

   public static LeashFenceKnotEntity getOrCreateKnot(Level arg0_m040ce85f4f099aa2, BlockPos arg1_m040ce85f4f099aa2) {
      int local2_1_m040ce85f4f099aa2 = arg1_m040ce85f4f099aa2.getX();
      int local3_2_m040ce85f4f099aa2 = arg1_m040ce85f4f099aa2.getY();
      int local4_3_m040ce85f4f099aa2 = arg1_m040ce85f4f099aa2.getZ();

      for (LeashFenceKnotEntity local6_5_m040ce85f4f099aa2 : arg0_m040ce85f4f099aa2.getEntitiesOfClass(
         LeashFenceKnotEntity.class,
         new AABB(
            local2_1_m040ce85f4f099aa2 - 1.0,
            local3_2_m040ce85f4f099aa2 - 1.0,
            local4_3_m040ce85f4f099aa2 - 1.0,
            local2_1_m040ce85f4f099aa2 + 1.0,
            local3_2_m040ce85f4f099aa2 + 1.0,
            local4_3_m040ce85f4f099aa2 + 1.0
         )
      )) {
         if (local6_5_m040ce85f4f099aa2.getPos().equals(arg1_m040ce85f4f099aa2)) {
            return local6_5_m040ce85f4f099aa2;
         }
      }

      LeashFenceKnotEntity local5_8_m040ce85f4f099aa2 = new LeashFenceKnotEntity(arg0_m040ce85f4f099aa2, arg1_m040ce85f4f099aa2);
      arg0_m040ce85f4f099aa2.addFreshEntity(local5_8_m040ce85f4f099aa2);
      return local5_8_m040ce85f4f099aa2;
   }

   @Override
   public void dropItem(ServerLevel arg0_m1a71685130c30349, @Nullable Entity arg1_m1a71685130c30349) {
      this.playSound(SoundEvents.LEASH_KNOT_BREAK, 1.0F, 1.0F);
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_meb60f868ccc37177) {
      return arg0_meb60f868ccc37177 < 1024.0;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mee904d9ee4d59eef) {
   }

   public LeashFenceKnotEntity(Level arg0_m2ae21cc0bd5e975f, BlockPos arg1_m2ae21cc0bd5e975f) {
      super(EntityType.LEASH_KNOT, arg0_m2ae21cc0bd5e975f, arg1_m2ae21cc0bd5e975f);
      this.setPos(arg1_m2ae21cc0bd5e975f.getX(), arg1_m2ae21cc0bd5e975f.getY(), arg1_m2ae21cc0bd5e975f.getZ());
   }

   @Override
   public boolean survives() {
      return this.level().getBlockState(this.pos).is(BlockTags.FENCES);
   }

   @Override
   public InteractionResult interact(Player arg0_m7f1266ef2fe2e8cc, InteractionHand arg1_m7f1266ef2fe2e8cc) {
      if (this.level().isClientSide) {
         return InteractionResult.SUCCESS;
      }

      boolean local3_2_m7f1266ef2fe2e8cc = false;
      List<Leashable> local4_3_m7f1266ef2fe2e8cc = LeadItem.leashableInArea(this.level(), this.getPos(), arg1_m19c8884f5f8168f9 -> {
         Entity local3_1_m19c8884f5f8168f9 = arg1_m19c8884f5f8168f9.getLeashHolder();
         return local3_1_m19c8884f5f8168f9 == arg0_m7f1266ef2fe2e8cc || local3_1_m19c8884f5f8168f9 == this;
      });

      for (Leashable local6_5_m7f1266ef2fe2e8cc : local4_3_m7f1266ef2fe2e8cc) {
         if (local6_5_m7f1266ef2fe2e8cc.getLeashHolder() == arg0_m7f1266ef2fe2e8cc) {
            local6_5_m7f1266ef2fe2e8cc.setLeashedTo(this, true);
            local3_2_m7f1266ef2fe2e8cc = true;
         }
      }

      boolean local5_8_m7f1266ef2fe2e8cc = false;
      if (!local3_2_m7f1266ef2fe2e8cc) {
         this.discard();
         if (arg0_m7f1266ef2fe2e8cc.getAbilities().instabuild) {
            for (Leashable local7_10_m7f1266ef2fe2e8cc : local4_3_m7f1266ef2fe2e8cc) {
               if (local7_10_m7f1266ef2fe2e8cc.isLeashed() && local7_10_m7f1266ef2fe2e8cc.getLeashHolder() == this) {
                  local7_10_m7f1266ef2fe2e8cc.removeLeash();
                  local5_8_m7f1266ef2fe2e8cc = true;
               }
            }
         }
      }

      if (local3_2_m7f1266ef2fe2e8cc || local5_8_m7f1266ef2fe2e8cc) {
         this.gameEvent(GameEvent.BLOCK_ATTACH, arg0_m7f1266ef2fe2e8cc);
      }

      return InteractionResult.SUCCESS;
   }
}
