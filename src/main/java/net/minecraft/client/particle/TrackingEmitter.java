package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TrackingEmitter extends NoRenderParticle {
   private final Entity entity;
   private int life;
   private final int lifeTime;
   private final ParticleOptions particleType;

   @Override
   public void tick() {
      for (int local1_1_ma5ff5bf9af4763f2 = 0; local1_1_ma5ff5bf9af4763f2 < 16; local1_1_ma5ff5bf9af4763f2++) {
         double local2_2_ma5ff5bf9af4763f2 = this.random.nextFloat() * 2.0F - 1.0F;
         double local4_3_ma5ff5bf9af4763f2 = this.random.nextFloat() * 2.0F - 1.0F;
         double local6_4_ma5ff5bf9af4763f2 = this.random.nextFloat() * 2.0F - 1.0F;
         if (!(
            local2_2_ma5ff5bf9af4763f2 * local2_2_ma5ff5bf9af4763f2
                  + local4_3_ma5ff5bf9af4763f2 * local4_3_ma5ff5bf9af4763f2
                  + local6_4_ma5ff5bf9af4763f2 * local6_4_ma5ff5bf9af4763f2
               > 1.0
         )) {
            double local8_5_ma5ff5bf9af4763f2 = this.entity.getX(local2_2_ma5ff5bf9af4763f2 / 4.0);
            double local10_6_ma5ff5bf9af4763f2 = this.entity.getY(0.5 + local4_3_ma5ff5bf9af4763f2 / 4.0);
            double local12_7_ma5ff5bf9af4763f2 = this.entity.getZ(local6_4_ma5ff5bf9af4763f2 / 4.0);
            this.level
               .addParticle(
                  this.particleType,
                  local8_5_ma5ff5bf9af4763f2,
                  local10_6_ma5ff5bf9af4763f2,
                  local12_7_ma5ff5bf9af4763f2,
                  local2_2_ma5ff5bf9af4763f2,
                  local4_3_ma5ff5bf9af4763f2 + 0.2,
                  local6_4_ma5ff5bf9af4763f2
               );
         }
      }

      this.life++;
      if (this.life >= this.lifeTime) {
         this.remove();
      }
   }

   public TrackingEmitter(ClientLevel arg0_mefdce536578e98fd, Entity arg1_mefdce536578e98fd, ParticleOptions arg2_mefdce536578e98fd) {
      this(arg0_mefdce536578e98fd, arg1_mefdce536578e98fd, arg2_mefdce536578e98fd, 3);
   }

   private TrackingEmitter(
      ClientLevel arg0_mdc14ef8a4d4fe84d,
      Entity arg1_mdc14ef8a4d4fe84d,
      ParticleOptions arg2_mdc14ef8a4d4fe84d,
      int arg3_mdc14ef8a4d4fe84d,
      Vec3 arg4_mdc14ef8a4d4fe84d
   ) {
      super(
         arg0_mdc14ef8a4d4fe84d,
         arg1_mdc14ef8a4d4fe84d.getX(),
         arg1_mdc14ef8a4d4fe84d.getY(0.5),
         arg1_mdc14ef8a4d4fe84d.getZ(),
         arg4_mdc14ef8a4d4fe84d.x,
         arg4_mdc14ef8a4d4fe84d.y,
         arg4_mdc14ef8a4d4fe84d.z
      );
      this.entity = arg1_mdc14ef8a4d4fe84d;
      this.lifeTime = arg3_mdc14ef8a4d4fe84d;
      this.particleType = arg2_mdc14ef8a4d4fe84d;
      this.tick();
   }

   public TrackingEmitter(ClientLevel arg0_md8fda7a4d82fc304, Entity arg1_md8fda7a4d82fc304, ParticleOptions arg2_md8fda7a4d82fc304, int arg3_md8fda7a4d82fc304) {
      this(arg0_md8fda7a4d82fc304, arg1_md8fda7a4d82fc304, arg2_md8fda7a4d82fc304, arg3_md8fda7a4d82fc304, arg1_md8fda7a4d82fc304.getDeltaMovement());
   }
}
