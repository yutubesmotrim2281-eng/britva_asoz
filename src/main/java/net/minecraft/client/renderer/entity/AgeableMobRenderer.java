package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
@Deprecated
public abstract class AgeableMobRenderer<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends MobRenderer<T, S, M> {
   private final M adultModel;
   private final M babyModel;

   public AgeableMobRenderer(
      EntityRendererProvider.Context arg0_md125b5ad436bed1c, M arg1_md125b5ad436bed1c, M arg2_md125b5ad436bed1c, float arg3_md125b5ad436bed1c
   ) {
      super(arg0_md125b5ad436bed1c, arg1_md125b5ad436bed1c, arg3_md125b5ad436bed1c);
      this.adultModel = arg1_md125b5ad436bed1c;
      this.babyModel = arg2_md125b5ad436bed1c;
   }

   @Override
   public void render(S arg0_m38f917179ab75be5, PoseStack arg1_m38f917179ab75be5, MultiBufferSource arg2_m38f917179ab75be5, int arg3_m38f917179ab75be5) {
      this.model = arg0_m38f917179ab75be5.isBaby ? this.babyModel : this.adultModel;
      super.render(arg0_m38f917179ab75be5, arg1_m38f917179ab75be5, arg2_m38f917179ab75be5, arg3_m38f917179ab75be5);
   }
}
