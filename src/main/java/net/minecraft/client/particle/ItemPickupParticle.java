package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ItemPickupParticle extends Particle {
   private static final int LIFE_TIME = 3;
   private final Entity itemEntity;
   private final Entity target;
   private int life;
   private final EntityRenderDispatcher entityRenderDispatcher;
   private double targetX;
   private double targetY;
   private double targetZ;
   private double targetXOld;
   private double targetYOld;
   private double targetZOld;

   @Override
   public void renderCustom(
      PoseStack arg0_m6d2fe678574ec4c3, MultiBufferSource arg1_m6d2fe678574ec4c3, Camera arg2_m6d2fe678574ec4c3, float arg3_m6d2fe678574ec4c3
   ) {
      float local5_1_m6d2fe678574ec4c3 = (this.life + arg3_m6d2fe678574ec4c3) / 3.0F;
      local5_1_m6d2fe678574ec4c3 *= local5_1_m6d2fe678574ec4c3;
      double local6_2_m6d2fe678574ec4c3 = Mth.lerp(arg3_m6d2fe678574ec4c3, this.targetXOld, this.targetX);
      double local8_3_m6d2fe678574ec4c3 = Mth.lerp(arg3_m6d2fe678574ec4c3, this.targetYOld, this.targetY);
      double local10_4_m6d2fe678574ec4c3 = Mth.lerp(arg3_m6d2fe678574ec4c3, this.targetZOld, this.targetZ);
      double local12_5_m6d2fe678574ec4c3 = Mth.lerp(local5_1_m6d2fe678574ec4c3, this.itemEntity.getX(), local6_2_m6d2fe678574ec4c3);
      double local14_6_m6d2fe678574ec4c3 = Mth.lerp(local5_1_m6d2fe678574ec4c3, this.itemEntity.getY(), local8_3_m6d2fe678574ec4c3);
      double local16_7_m6d2fe678574ec4c3 = Mth.lerp(local5_1_m6d2fe678574ec4c3, this.itemEntity.getZ(), local10_4_m6d2fe678574ec4c3);
      Vec3 local18_8_m6d2fe678574ec4c3 = arg2_m6d2fe678574ec4c3.getPosition();
      this.entityRenderDispatcher
         .render(
            this.itemEntity,
            local12_5_m6d2fe678574ec4c3 - local18_8_m6d2fe678574ec4c3.x(),
            local14_6_m6d2fe678574ec4c3 - local18_8_m6d2fe678574ec4c3.y(),
            local16_7_m6d2fe678574ec4c3 - local18_8_m6d2fe678574ec4c3.z(),
            arg3_m6d2fe678574ec4c3,
            new PoseStack(),
            arg1_m6d2fe678574ec4c3,
            this.entityRenderDispatcher.getPackedLightCoords(this.itemEntity, arg3_m6d2fe678574ec4c3)
         );
   }

   private void saveOldPosition() {
      this.targetXOld = this.targetX;
      this.targetYOld = this.targetY;
      this.targetZOld = this.targetZ;
   }

   private Entity getSafeCopy(Entity arg0_ma86c38f534c05cc3) {
      return !(arg0_ma86c38f534c05cc3 instanceof ItemEntity) ? arg0_ma86c38f534c05cc3 : ((ItemEntity)arg0_ma86c38f534c05cc3).copy();
   }

   @Override
   public void render(VertexConsumer arg0_m236592ce8d61c78b, Camera arg1_m236592ce8d61c78b, float arg2_m236592ce8d61c78b) {
   }

   private ItemPickupParticle(
      EntityRenderDispatcher arg0_mea35578c07321526,
      ClientLevel arg1_mea35578c07321526,
      Entity arg2_mea35578c07321526,
      Entity arg3_mea35578c07321526,
      Vec3 arg4_mea35578c07321526
   ) {
      super(
         arg1_mea35578c07321526,
         arg2_mea35578c07321526.getX(),
         arg2_mea35578c07321526.getY(),
         arg2_mea35578c07321526.getZ(),
         arg4_mea35578c07321526.x,
         arg4_mea35578c07321526.y,
         arg4_mea35578c07321526.z
      );
      this.itemEntity = this.getSafeCopy(arg2_mea35578c07321526);
      this.target = arg3_mea35578c07321526;
      this.entityRenderDispatcher = arg0_mea35578c07321526;
      this.updatePosition();
      this.saveOldPosition();
   }

   @Override
   public void tick() {
      this.life++;
      if (this.life == 3) {
         this.remove();
      }

      this.saveOldPosition();
      this.updatePosition();
   }

   public ItemPickupParticle(
      EntityRenderDispatcher arg0_m19ab7951c67e02d7, ClientLevel arg1_m19ab7951c67e02d7, Entity arg2_m19ab7951c67e02d7, Entity arg3_m19ab7951c67e02d7
   ) {
      this(arg0_m19ab7951c67e02d7, arg1_m19ab7951c67e02d7, arg2_m19ab7951c67e02d7, arg3_m19ab7951c67e02d7, arg2_m19ab7951c67e02d7.getDeltaMovement());
   }

   private void updatePosition() {
      this.targetX = this.target.getX();
      this.targetY = (this.target.getY() + this.target.getEyeY()) / 2.0;
      this.targetZ = this.target.getZ();
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.CUSTOM;
   }
}
