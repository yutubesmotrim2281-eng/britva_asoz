package net.minecraft.world.level;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public interface Explosion {
   Vec3 center();

   ServerLevel level();

   boolean shouldAffectBlocklikeEntities();

   boolean canTriggerBlocks();

   @Nullable
   LivingEntity getIndirectSourceEntity();

   static DamageSource getDefaultDamageSource(Level var0, @Nullable Entity var1) {
      return var0.damageSources().explosion(var1, getIndirectSourceEntity(var1));
   }

   float radius();

   @Nullable
   static LivingEntity getIndirectSourceEntity(@Nullable Entity var0) {
      return switch (var0) {
         case PrimedTnt var3 -> var3.getOwner();
         case LivingEntity var4 -> var4;
         case Projectile var5 when var5.getOwner() instanceof LivingEntity var6 -> var6;
         case null, default -> null;
      };
   }

   Explosion.BlockInteraction getBlockInteraction();

   @Nullable
   Entity getDirectSourceEntity();

   enum BlockInteraction {
      KEEP(false),
      DESTROY(true),
      DESTROY_WITH_DECAY(true),
      TRIGGER_BLOCK(false);

      private final boolean shouldAffectBlocklikeEntities;

      BlockInteraction(boolean arg2_m2432a165502c6056) {
         this.shouldAffectBlocklikeEntities = arg2_m2432a165502c6056;
      }

      public boolean shouldAffectBlocklikeEntities() {
         return this.shouldAffectBlocklikeEntities;
      }
   }
}
