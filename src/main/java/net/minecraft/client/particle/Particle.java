package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleGroup;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class Particle {
   private static final AABB INITIAL_AABB = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
   private static final double MAXIMUM_COLLISION_VELOCITY_SQUARED = Mth.square(100.0);
   protected final ClientLevel level;
   protected double xo;
   protected double yo;
   protected double zo;
   protected double x;
   protected double y;
   protected double z;
   protected double xd;
   protected double yd;
   protected double zd;
   private AABB bb = INITIAL_AABB;
   protected boolean onGround;
   protected boolean hasPhysics = true;
   private boolean stoppedByCollision;
   protected boolean removed;
   protected float bbWidth = 0.6F;
   protected float bbHeight = 1.8F;
   protected final RandomSource random = RandomSource.create();
   protected int age;
   protected int lifetime;
   protected float gravity;
   protected float rCol = 1.0F;
   protected float gCol = 1.0F;
   protected float bCol = 1.0F;
   protected float alpha = 1.0F;
   protected float roll;
   protected float oRoll;
   protected float friction = 0.98F;
   protected boolean speedUpWhenYMotionIsBlocked = false;

   public abstract void render(VertexConsumer var1, Camera var2, float var3);

   public AABB getBoundingBox() {
      return this.bb;
   }

   public void renderCustom(
      PoseStack arg0_m7424d2f2fce7a1e7, MultiBufferSource arg1_m7424d2f2fce7a1e7, Camera arg2_m7424d2f2fce7a1e7, float arg3_m7424d2f2fce7a1e7
   ) {
   }

   public Particle(
      ClientLevel arg0_mff96bbe050224baf,
      double arg1_mff96bbe050224baf,
      double arg2_mff96bbe050224baf,
      double arg3_mff96bbe050224baf,
      double arg4_mff96bbe050224baf,
      double arg5_mff96bbe050224baf,
      double arg6_mff96bbe050224baf
   ) {
      this(arg0_mff96bbe050224baf, arg1_mff96bbe050224baf, arg2_mff96bbe050224baf, arg3_mff96bbe050224baf);
      this.xd = arg4_mff96bbe050224baf + (Math.random() * 2.0 - 1.0) * 0.4F;
      this.yd = arg5_mff96bbe050224baf + (Math.random() * 2.0 - 1.0) * 0.4F;
      this.zd = arg6_mff96bbe050224baf + (Math.random() * 2.0 - 1.0) * 0.4F;
      double local14_1_mff96bbe050224baf = (Math.random() + Math.random() + 1.0) * 0.15F;
      double local16_2_mff96bbe050224baf = Math.sqrt(this.xd * this.xd + this.yd * this.yd + this.zd * this.zd);
      this.xd = this.xd / local16_2_mff96bbe050224baf * local14_1_mff96bbe050224baf * 0.4F;
      this.yd = this.yd / local16_2_mff96bbe050224baf * local14_1_mff96bbe050224baf * 0.4F + 0.1F;
      this.zd = this.zd / local16_2_mff96bbe050224baf * local14_1_mff96bbe050224baf * 0.4F;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.yd = this.yd - 0.04 * this.gravity;
         this.move(this.xd, this.yd, this.zd);
         if (this.speedUpWhenYMotionIsBlocked && this.y == this.yo) {
            this.xd *= 1.1;
            this.zd *= 1.1;
         }

         this.xd = this.xd * this.friction;
         this.yd = this.yd * this.friction;
         this.zd = this.zd * this.friction;
         if (this.onGround) {
            this.xd *= 0.7F;
            this.zd *= 0.7F;
         }
      }
   }

   public void setParticleSpeed(double arg0_mf1466385b5ccfba0, double arg1_mf1466385b5ccfba0, double arg2_mf1466385b5ccfba0) {
      this.xd = arg0_mf1466385b5ccfba0;
      this.yd = arg1_mf1466385b5ccfba0;
      this.zd = arg2_mf1466385b5ccfba0;
   }

   public void setBoundingBox(AABB arg0_m708c6da28b6c98b6) {
      this.bb = arg0_m708c6da28b6c98b6;
   }

   protected void setAlpha(float arg0_mc9b6192659222001) {
      this.alpha = arg0_mc9b6192659222001;
   }

   public Optional<ParticleGroup> getParticleGroup() {
      return Optional.empty();
   }

   public void move(double arg0_m9d76f75533b7af46, double arg1_m9d76f75533b7af46, double arg2_m9d76f75533b7af46) {
      if (!this.stoppedByCollision) {
         double local7_1_m9d76f75533b7af46 = arg0_m9d76f75533b7af46;
         double local9_2_m9d76f75533b7af46 = arg1_m9d76f75533b7af46;
         double local11_3_m9d76f75533b7af46 = arg2_m9d76f75533b7af46;
         if (this.hasPhysics
            && (arg0_m9d76f75533b7af46 != 0.0 || arg1_m9d76f75533b7af46 != 0.0 || arg2_m9d76f75533b7af46 != 0.0)
            && arg0_m9d76f75533b7af46 * arg0_m9d76f75533b7af46
                  + arg1_m9d76f75533b7af46 * arg1_m9d76f75533b7af46
                  + arg2_m9d76f75533b7af46 * arg2_m9d76f75533b7af46
               < MAXIMUM_COLLISION_VELOCITY_SQUARED) {
            Vec3 local13_5_m9d76f75533b7af46 = Entity.collideBoundingBox(
               null, new Vec3(arg0_m9d76f75533b7af46, arg1_m9d76f75533b7af46, arg2_m9d76f75533b7af46), this.getBoundingBox(), this.level, List.of()
            );
            arg0_m9d76f75533b7af46 = local13_5_m9d76f75533b7af46.x;
            arg1_m9d76f75533b7af46 = local13_5_m9d76f75533b7af46.y;
            arg2_m9d76f75533b7af46 = local13_5_m9d76f75533b7af46.z;
         }

         if (arg0_m9d76f75533b7af46 != 0.0 || arg1_m9d76f75533b7af46 != 0.0 || arg2_m9d76f75533b7af46 != 0.0) {
            this.setBoundingBox(this.getBoundingBox().move(arg0_m9d76f75533b7af46, arg1_m9d76f75533b7af46, arg2_m9d76f75533b7af46));
            this.setLocationFromBoundingbox();
         }

         if (Math.abs(local9_2_m9d76f75533b7af46) >= 1.0E-5F && Math.abs(arg1_m9d76f75533b7af46) < 1.0E-5F) {
            this.stoppedByCollision = true;
         }

         this.onGround = local9_2_m9d76f75533b7af46 != arg1_m9d76f75533b7af46 && local9_2_m9d76f75533b7af46 < 0.0;
         if (local7_1_m9d76f75533b7af46 != arg0_m9d76f75533b7af46) {
            this.xd = 0.0;
         }

         if (local11_3_m9d76f75533b7af46 != arg2_m9d76f75533b7af46) {
            this.zd = 0.0;
         }
      }
   }

   public void remove() {
      this.removed = true;
   }

   public int getLifetime() {
      return this.lifetime;
   }

   public void setPos(double arg0_mc0d4bbfdca1c50a4, double arg1_mc0d4bbfdca1c50a4, double arg2_mc0d4bbfdca1c50a4) {
      this.x = arg0_mc0d4bbfdca1c50a4;
      this.y = arg1_mc0d4bbfdca1c50a4;
      this.z = arg2_mc0d4bbfdca1c50a4;
      float local7_1_mc0d4bbfdca1c50a4 = this.bbWidth / 2.0F;
      float local8_2_mc0d4bbfdca1c50a4 = this.bbHeight;
      this.setBoundingBox(
         new AABB(
            arg0_mc0d4bbfdca1c50a4 - local7_1_mc0d4bbfdca1c50a4,
            arg1_mc0d4bbfdca1c50a4,
            arg2_mc0d4bbfdca1c50a4 - local7_1_mc0d4bbfdca1c50a4,
            arg0_mc0d4bbfdca1c50a4 + local7_1_mc0d4bbfdca1c50a4,
            arg1_mc0d4bbfdca1c50a4 + local8_2_mc0d4bbfdca1c50a4,
            arg2_mc0d4bbfdca1c50a4 + local7_1_mc0d4bbfdca1c50a4
         )
      );
   }

   protected void setSize(float arg0_mdf66b23f6d801616, float arg1_mdf66b23f6d801616) {
      if (arg0_mdf66b23f6d801616 != this.bbWidth || arg1_mdf66b23f6d801616 != this.bbHeight) {
         this.bbWidth = arg0_mdf66b23f6d801616;
         this.bbHeight = arg1_mdf66b23f6d801616;
         AABB local3_2_mdf66b23f6d801616 = this.getBoundingBox();
         double local4_3_mdf66b23f6d801616 = (local3_2_mdf66b23f6d801616.minX + local3_2_mdf66b23f6d801616.maxX - arg0_mdf66b23f6d801616) / 2.0;
         double local6_4_mdf66b23f6d801616 = (local3_2_mdf66b23f6d801616.minZ + local3_2_mdf66b23f6d801616.maxZ - arg0_mdf66b23f6d801616) / 2.0;
         this.setBoundingBox(
            new AABB(
               local4_3_mdf66b23f6d801616,
               local3_2_mdf66b23f6d801616.minY,
               local6_4_mdf66b23f6d801616,
               local4_3_mdf66b23f6d801616 + this.bbWidth,
               local3_2_mdf66b23f6d801616.minY + this.bbHeight,
               local6_4_mdf66b23f6d801616 + this.bbWidth
            )
         );
      }
   }

   public Particle scale(float arg0_m12e1530fd4fd69b0) {
      this.setSize(0.2F * arg0_m12e1530fd4fd69b0, 0.2F * arg0_m12e1530fd4fd69b0);
      return this;
   }

   protected void setLocationFromBoundingbox() {
      AABB local1_1_m84dd1d79bb4f865d = this.getBoundingBox();
      this.x = (local1_1_m84dd1d79bb4f865d.minX + local1_1_m84dd1d79bb4f865d.maxX) / 2.0;
      this.y = local1_1_m84dd1d79bb4f865d.minY;
      this.z = (local1_1_m84dd1d79bb4f865d.minZ + local1_1_m84dd1d79bb4f865d.maxZ) / 2.0;
   }

   public abstract ParticleRenderType getRenderType();

   @Override
   public String toString() {
      return this.getClass().getSimpleName()
         + ", Pos ("
         + this.x
         + ","
         + this.y
         + ","
         + this.z
         + "), RGBA ("
         + this.rCol
         + ","
         + this.gCol
         + ","
         + this.bCol
         + ","
         + this.alpha
         + "), Age "
         + this.age;
   }

   public boolean isAlive() {
      return !this.removed;
   }

   public void setColor(float arg0_m94f53f22ba789a1a, float arg1_m94f53f22ba789a1a, float arg2_m94f53f22ba789a1a) {
      this.rCol = arg0_m94f53f22ba789a1a;
      this.gCol = arg1_m94f53f22ba789a1a;
      this.bCol = arg2_m94f53f22ba789a1a;
   }

   public Particle setPower(float arg0_m4f0b2d3ad203ba94) {
      this.xd *= arg0_m4f0b2d3ad203ba94;
      this.yd = (this.yd - 0.1F) * arg0_m4f0b2d3ad203ba94 + 0.1F;
      this.zd *= arg0_m4f0b2d3ad203ba94;
      return this;
   }

   protected Particle(ClientLevel arg0_mcd924f207d3b57d1, double arg1_mcd924f207d3b57d1, double arg2_mcd924f207d3b57d1, double arg3_mcd924f207d3b57d1) {
      this.level = arg0_mcd924f207d3b57d1;
      this.setSize(0.2F, 0.2F);
      this.setPos(arg1_mcd924f207d3b57d1, arg2_mcd924f207d3b57d1, arg3_mcd924f207d3b57d1);
      this.xo = arg1_mcd924f207d3b57d1;
      this.yo = arg2_mcd924f207d3b57d1;
      this.zo = arg3_mcd924f207d3b57d1;
      this.lifetime = (int)(4.0F / (this.random.nextFloat() * 0.9F + 0.1F));
   }

   public void setLifetime(int arg0_m691b11c828b6cf7a) {
      this.lifetime = arg0_m691b11c828b6cf7a;
   }

   protected int getLightColor(float arg0_mb9584a63208e1d8c) {
      BlockPos local2_1_mb9584a63208e1d8c = BlockPos.containing(this.x, this.y, this.z);
      return this.level.hasChunkAt(local2_1_mb9584a63208e1d8c) ? LevelRenderer.getLightColor(this.level, local2_1_mb9584a63208e1d8c) : 0;
   }

   @OnlyIn(Dist.CLIENT)
   public record LifetimeAlpha(float startAlpha, float endAlpha, float startAtNormalizedAge, float endAtNormalizedAge) {
      public static final Particle.LifetimeAlpha ALWAYS_OPAQUE = new Particle.LifetimeAlpha(1.0F, 1.0F, 0.0F, 1.0F);

      public float currentAlphaForAge(int arg0_m324a74c14968044f, int arg1_m324a74c14968044f, float arg2_m324a74c14968044f) {
         if (Mth.equal(this.startAlpha, this.endAlpha)) {
            return this.startAlpha;
         }

         float local4_2_m324a74c14968044f = Mth.inverseLerp(
            (arg0_m324a74c14968044f + arg2_m324a74c14968044f) / arg1_m324a74c14968044f, this.startAtNormalizedAge, this.endAtNormalizedAge
         );
         return Mth.clampedLerp(this.startAlpha, this.endAlpha, local4_2_m324a74c14968044f);
      }

      public boolean isOpaque() {
         return this.startAlpha >= 1.0F && this.endAlpha >= 1.0F;
      }
   }
}
