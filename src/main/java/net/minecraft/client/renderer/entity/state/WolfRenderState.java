package net.minecraft.client.renderer.entity.state;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WolfRenderState extends LivingEntityRenderState {
   private static final ResourceLocation DEFAULT_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf.png");
   public boolean isAngry;
   public boolean isSitting;
   public float tailAngle = (float) (Math.PI / 5);
   public float headRollAngle;
   public float shakeAnim;
   public float wetShade = 1.0F;
   public ResourceLocation texture = DEFAULT_TEXTURE;
   @Nullable
   public DyeColor collarColor;
   public ItemStack bodyArmorItem = ItemStack.EMPTY;

   public float getBodyRollAngle(float arg0_m2d629f112171bf2e) {
      float local2_1_m2d629f112171bf2e = (this.shakeAnim + arg0_m2d629f112171bf2e) / 1.8F;
      if (local2_1_m2d629f112171bf2e < 0.0F) {
         local2_1_m2d629f112171bf2e = 0.0F;
      } else if (local2_1_m2d629f112171bf2e > 1.0F) {
         local2_1_m2d629f112171bf2e = 1.0F;
      }

      return Mth.sin(local2_1_m2d629f112171bf2e * (float) Math.PI) * Mth.sin(local2_1_m2d629f112171bf2e * (float) Math.PI * 11.0F) * 0.15F * (float) Math.PI;
   }
}
