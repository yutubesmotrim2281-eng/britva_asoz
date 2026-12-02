package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class NoopRenderer<T extends Entity> extends EntityRenderer<T, EntityRenderState> {
   @Override
   public EntityRenderState createRenderState() {
      return new EntityRenderState();
   }

   public NoopRenderer(EntityRendererProvider.Context var1) {
      super(var1);
   }
}
