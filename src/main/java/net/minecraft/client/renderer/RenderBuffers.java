package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.SequencedMap;
import net.minecraft.Util;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderBuffers {
   private final SectionBufferBuilderPack fixedBufferPack = new SectionBufferBuilderPack();
   private final SectionBufferBuilderPool sectionBufferPool;
   private final MultiBufferSource.BufferSource bufferSource;
   private final MultiBufferSource.BufferSource crumblingBufferSource;
   private final OutlineBufferSource outlineBufferSource;

   public MultiBufferSource.BufferSource bufferSource() {
      return this.bufferSource;
   }

   public SectionBufferBuilderPool sectionBufferPool() {
      return this.sectionBufferPool;
   }

   public RenderBuffers(int arg0_m1a349fdb61e8e5df) {
      this.sectionBufferPool = SectionBufferBuilderPool.allocate(arg0_m1a349fdb61e8e5df);
      SequencedMap<RenderType, ByteBufferBuilder> local2_1_m1a349fdb61e8e5df = Util.make(new Object2ObjectLinkedOpenHashMap<>(), arg0_m2546098cd5f56b7c -> {
         arg0_m2546098cd5f56b7c.put(Sheets.solidBlockSheet(), this.fixedBufferPack.buffer(RenderType.solid()));
         arg0_m2546098cd5f56b7c.put(Sheets.cutoutBlockSheet(), this.fixedBufferPack.buffer(RenderType.cutout()));
         arg0_m2546098cd5f56b7c.put(Sheets.bannerSheet(), this.fixedBufferPack.buffer(RenderType.cutoutMipped()));
         arg0_m2546098cd5f56b7c.put(Sheets.translucentItemSheet(), this.fixedBufferPack.buffer(RenderType.translucent()));
         put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_m2546098cd5f56b7c, Sheets.shieldSheet());
         put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_m2546098cd5f56b7c, Sheets.bedSheet());
         put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_m2546098cd5f56b7c, Sheets.shulkerBoxSheet());
         put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_m2546098cd5f56b7c, Sheets.signSheet());
         put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_m2546098cd5f56b7c, Sheets.hangingSignSheet());
         arg0_m2546098cd5f56b7c.put(Sheets.chestSheet(), new ByteBufferBuilder(786432));
         put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_m2546098cd5f56b7c, RenderType.armorEntityGlint());
         put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_m2546098cd5f56b7c, RenderType.glint());
         put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_m2546098cd5f56b7c, RenderType.glintTranslucent());
         put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_m2546098cd5f56b7c, RenderType.entityGlint());
         put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_m2546098cd5f56b7c, RenderType.waterMask());
      });
      this.bufferSource = MultiBufferSource.immediateWithBuffers(local2_1_m1a349fdb61e8e5df, new ByteBufferBuilder(786432));
      this.outlineBufferSource = new OutlineBufferSource(this.bufferSource);
      SequencedMap<RenderType, ByteBufferBuilder> local3_2_m1a349fdb61e8e5df = Util.make(
         new Object2ObjectLinkedOpenHashMap<>(),
         arg0_mc9115f41b5546419 -> ModelBakery.DESTROY_TYPES
            .forEach(
               arg1_m594b5caed59b71f1 -> put((Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>)arg0_mc9115f41b5546419, arg1_m594b5caed59b71f1)
            )
      );
      this.crumblingBufferSource = MultiBufferSource.immediateWithBuffers(local3_2_m1a349fdb61e8e5df, new ByteBufferBuilder(0));
   }

   private static void put(Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder> arg0_m98045f46f20504c1, RenderType arg1_m98045f46f20504c1) {
      arg0_m98045f46f20504c1.put(arg1_m98045f46f20504c1, new ByteBufferBuilder(arg1_m98045f46f20504c1.bufferSize()));
   }

   public OutlineBufferSource outlineBufferSource() {
      return this.outlineBufferSource;
   }

   public MultiBufferSource.BufferSource crumblingBufferSource() {
      return this.crumblingBufferSource;
   }

   public SectionBufferBuilderPack fixedBufferPack() {
      return this.fixedBufferPack;
   }
}
