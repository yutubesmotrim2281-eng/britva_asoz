package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SpriteCoordinateExpander;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TextureAtlasSprite {
   private final ResourceLocation atlasLocation;
   private final SpriteContents contents;
   final int x;
   final int y;
   private final float u0;
   private final float u1;
   private final float v0;
   private final float v1;

   public int getX() {
      return this.x;
   }

   public void uploadFirstFrame() {
      this.contents.uploadFirstFrame(this.x, this.y);
   }

   public float getV(float arg0_m913172af4e7088e4) {
      float local2_1_m913172af4e7088e4 = this.v1 - this.v0;
      return this.v0 + local2_1_m913172af4e7088e4 * arg0_m913172af4e7088e4;
   }

   public SpriteContents contents() {
      return this.contents;
   }

   public float getVOffset(float arg0_m653efe3207050ae9) {
      float local2_1_m653efe3207050ae9 = this.v1 - this.v0;
      return (arg0_m653efe3207050ae9 - this.v0) / local2_1_m653efe3207050ae9;
   }

   public int getY() {
      return this.y;
   }

   public VertexConsumer wrap(VertexConsumer arg0_md1c34db2ae8e9d37) {
      return new SpriteCoordinateExpander(arg0_md1c34db2ae8e9d37, this);
   }

   @Nullable
   public TextureAtlasSprite.Ticker createTicker() {
      final SpriteTicker local1_1_m06a54b70a8730688 = this.contents.createTicker();
      return local1_1_m06a54b70a8730688 != null ? new TextureAtlasSprite.Ticker() {
         @Override
         public void close() {
            local1_1_m06a54b70a8730688.close();
         }

         @Override
         public void tickAndUpload() {
            local1_1_m06a54b70a8730688.tickAndUpload(TextureAtlasSprite.this.x, TextureAtlasSprite.this.y);
         }
      } : null;
   }

   public ResourceLocation atlasLocation() {
      return this.atlasLocation;
   }

   @Override
   public String toString() {
      return "TextureAtlasSprite{contents='" + this.contents + "', u0=" + this.u0 + ", u1=" + this.u1 + ", v0=" + this.v0 + ", v1=" + this.v1 + "}";
   }

   public float getU0() {
      return this.u0;
   }

   public float getUOffset(float arg0_mc3bcfc455a80f7e4) {
      float local2_1_mc3bcfc455a80f7e4 = this.u1 - this.u0;
      return (arg0_mc3bcfc455a80f7e4 - this.u0) / local2_1_mc3bcfc455a80f7e4;
   }

   private float atlasSize() {
      float local1_1_m68d9846fb8242184 = this.contents.width() / (this.u1 - this.u0);
      float local2_2_m68d9846fb8242184 = this.contents.height() / (this.v1 - this.v0);
      return Math.max(local2_2_m68d9846fb8242184, local1_1_m68d9846fb8242184);
   }

   public float getV0() {
      return this.v0;
   }

   protected TextureAtlasSprite(
      ResourceLocation arg0_me42053e29f3ce3c5,
      SpriteContents arg1_me42053e29f3ce3c5,
      int arg2_me42053e29f3ce3c5,
      int arg3_me42053e29f3ce3c5,
      int arg4_me42053e29f3ce3c5,
      int arg5_me42053e29f3ce3c5
   ) {
      this.atlasLocation = arg0_me42053e29f3ce3c5;
      this.contents = arg1_me42053e29f3ce3c5;
      this.x = arg4_me42053e29f3ce3c5;
      this.y = arg5_me42053e29f3ce3c5;
      this.u0 = (float)arg4_me42053e29f3ce3c5 / arg2_me42053e29f3ce3c5;
      this.u1 = (float)(arg4_me42053e29f3ce3c5 + arg1_me42053e29f3ce3c5.width()) / arg2_me42053e29f3ce3c5;
      this.v0 = (float)arg5_me42053e29f3ce3c5 / arg3_me42053e29f3ce3c5;
      this.v1 = (float)(arg5_me42053e29f3ce3c5 + arg1_me42053e29f3ce3c5.height()) / arg3_me42053e29f3ce3c5;
   }

   public float getU(float arg0_m98713415f85a32eb) {
      float local2_1_m98713415f85a32eb = this.u1 - this.u0;
      return this.u0 + local2_1_m98713415f85a32eb * arg0_m98713415f85a32eb;
   }

   public float uvShrinkRatio() {
      return 4.0F / this.atlasSize();
   }

   public float getV1() {
      return this.v1;
   }

   public float getU1() {
      return this.u1;
   }

   @OnlyIn(Dist.CLIENT)
   public interface Ticker extends AutoCloseable {
      @Override
      void close();

      void tickAndUpload();
   }
}
