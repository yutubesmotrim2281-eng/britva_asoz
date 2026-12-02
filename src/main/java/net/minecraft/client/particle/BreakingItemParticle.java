package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BreakingItemParticle extends TextureSheetParticle {
   private final float uo;
   private final float vo;

   @Override
   protected float getU0() {
      return this.sprite.getU((this.uo + 1.0F) / 4.0F);
   }

   @Override
   protected float getV1() {
      return this.sprite.getV((this.vo + 1.0F) / 4.0F);
   }

   protected BreakingItemParticle(
      ClientLevel arg0_m6ce961c1d3c13d0b,
      double arg1_m6ce961c1d3c13d0b,
      double arg2_m6ce961c1d3c13d0b,
      double arg3_m6ce961c1d3c13d0b,
      ItemStackRenderState arg4_m6ce961c1d3c13d0b
   ) {
      super(arg0_m6ce961c1d3c13d0b, arg1_m6ce961c1d3c13d0b, arg2_m6ce961c1d3c13d0b, arg3_m6ce961c1d3c13d0b, 0.0, 0.0, 0.0);
      TextureAtlasSprite local9_1_m6ce961c1d3c13d0b = arg4_m6ce961c1d3c13d0b.pickParticleIcon(this.random);
      if (local9_1_m6ce961c1d3c13d0b != null) {
         this.setSprite(local9_1_m6ce961c1d3c13d0b);
      } else {
         this.setSprite(Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(MissingTextureAtlasSprite.getLocation()));
      }

      this.gravity = 1.0F;
      this.quadSize /= 2.0F;
      this.uo = this.random.nextFloat() * 3.0F;
      this.vo = this.random.nextFloat() * 3.0F;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.TERRAIN_SHEET;
   }

   @Override
   protected float getU1() {
      return this.sprite.getU(this.uo / 4.0F);
   }

   BreakingItemParticle(
      ClientLevel arg0_mac3f7d505657ef92,
      double arg1_mac3f7d505657ef92,
      double arg2_mac3f7d505657ef92,
      double arg3_mac3f7d505657ef92,
      double arg4_mac3f7d505657ef92,
      double arg5_mac3f7d505657ef92,
      double arg6_mac3f7d505657ef92,
      ItemStackRenderState arg7_mac3f7d505657ef92
   ) {
      this(arg0_mac3f7d505657ef92, arg1_mac3f7d505657ef92, arg2_mac3f7d505657ef92, arg3_mac3f7d505657ef92, arg7_mac3f7d505657ef92);
      this.xd *= 0.1F;
      this.yd *= 0.1F;
      this.zd *= 0.1F;
      this.xd += arg4_mac3f7d505657ef92;
      this.yd += arg5_mac3f7d505657ef92;
      this.zd += arg6_mac3f7d505657ef92;
   }

   @Override
   protected float getV0() {
      return this.sprite.getV(this.vo / 4.0F);
   }

   @OnlyIn(Dist.CLIENT)
   public static class CobwebProvider extends BreakingItemParticle.ItemParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType arg0_m44624ec58c76bf8d,
         ClientLevel arg1_m44624ec58c76bf8d,
         double arg2_m44624ec58c76bf8d,
         double arg3_m44624ec58c76bf8d,
         double arg4_m44624ec58c76bf8d,
         double arg5_m44624ec58c76bf8d,
         double arg6_m44624ec58c76bf8d,
         double arg7_m44624ec58c76bf8d
      ) {
         return new BreakingItemParticle(
            arg1_m44624ec58c76bf8d,
            arg2_m44624ec58c76bf8d,
            arg3_m44624ec58c76bf8d,
            arg4_m44624ec58c76bf8d,
            this.calculateState(new ItemStack(Items.COBWEB), arg1_m44624ec58c76bf8d)
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public abstract static class ItemParticleProvider<T extends ParticleOptions> implements ParticleProvider<T> {
      private final ItemStackRenderState scratchRenderState = new ItemStackRenderState();

      protected ItemStackRenderState calculateState(ItemStack var1, ClientLevel var2) {
         Minecraft.getInstance().getItemModelResolver().updateForTopItem(this.scratchRenderState, var1, ItemDisplayContext.GROUND, false, var2, null, 0);
         return this.scratchRenderState;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider extends BreakingItemParticle.ItemParticleProvider<ItemParticleOption> {
      public Particle createParticle(
         ItemParticleOption arg0_m4e56ab1b33a2c64e,
         ClientLevel arg1_m4e56ab1b33a2c64e,
         double arg2_m4e56ab1b33a2c64e,
         double arg3_m4e56ab1b33a2c64e,
         double arg4_m4e56ab1b33a2c64e,
         double arg5_m4e56ab1b33a2c64e,
         double arg6_m4e56ab1b33a2c64e,
         double arg7_m4e56ab1b33a2c64e
      ) {
         return new BreakingItemParticle(
            arg1_m4e56ab1b33a2c64e,
            arg2_m4e56ab1b33a2c64e,
            arg3_m4e56ab1b33a2c64e,
            arg4_m4e56ab1b33a2c64e,
            arg5_m4e56ab1b33a2c64e,
            arg6_m4e56ab1b33a2c64e,
            arg7_m4e56ab1b33a2c64e,
            this.calculateState(arg0_m4e56ab1b33a2c64e.getItem(), arg1_m4e56ab1b33a2c64e)
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class SlimeProvider extends BreakingItemParticle.ItemParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType arg0_m6a475f572419cb78,
         ClientLevel arg1_m6a475f572419cb78,
         double arg2_m6a475f572419cb78,
         double arg3_m6a475f572419cb78,
         double arg4_m6a475f572419cb78,
         double arg5_m6a475f572419cb78,
         double arg6_m6a475f572419cb78,
         double arg7_m6a475f572419cb78
      ) {
         return new BreakingItemParticle(
            arg1_m6a475f572419cb78,
            arg2_m6a475f572419cb78,
            arg3_m6a475f572419cb78,
            arg4_m6a475f572419cb78,
            this.calculateState(new ItemStack(Items.SLIME_BALL), arg1_m6a475f572419cb78)
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class SnowballProvider extends BreakingItemParticle.ItemParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType arg0_mede3c42f98184c45,
         ClientLevel arg1_mede3c42f98184c45,
         double arg2_mede3c42f98184c45,
         double arg3_mede3c42f98184c45,
         double arg4_mede3c42f98184c45,
         double arg5_mede3c42f98184c45,
         double arg6_mede3c42f98184c45,
         double arg7_mede3c42f98184c45
      ) {
         return new BreakingItemParticle(
            arg1_mede3c42f98184c45,
            arg2_mede3c42f98184c45,
            arg3_mede3c42f98184c45,
            arg4_mede3c42f98184c45,
            this.calculateState(new ItemStack(Items.SNOWBALL), arg1_mede3c42f98184c45)
         );
      }
   }
}
