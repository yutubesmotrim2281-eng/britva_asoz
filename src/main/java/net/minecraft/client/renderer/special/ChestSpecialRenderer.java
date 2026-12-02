package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.model.ChestModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChestSpecialRenderer implements NoDataSpecialModelRenderer {
   public static final ResourceLocation GIFT_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("christmas");
   public static final ResourceLocation NORMAL_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("normal");
   public static final ResourceLocation TRAPPED_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("trapped");
   public static final ResourceLocation ENDER_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("ender");
   private final ChestModel model;
   private final Material material;
   private final float openness;

   @Override
   public void render(
      ItemDisplayContext arg0_m5d4bda4da05d344a,
      PoseStack arg1_m5d4bda4da05d344a,
      MultiBufferSource arg2_m5d4bda4da05d344a,
      int arg3_m5d4bda4da05d344a,
      int arg4_m5d4bda4da05d344a,
      boolean arg5_m5d4bda4da05d344a
   ) {
      VertexConsumer local7_1_m5d4bda4da05d344a = this.material.buffer(arg2_m5d4bda4da05d344a, RenderType::entitySolid);
      this.model.setupAnim(this.openness);
      this.model.renderToBuffer(arg1_m5d4bda4da05d344a, local7_1_m5d4bda4da05d344a, arg3_m5d4bda4da05d344a, arg4_m5d4bda4da05d344a);
   }

   public ChestSpecialRenderer(ChestModel arg0_m2f8072df09eab20a, Material arg1_m2f8072df09eab20a, float arg2_m2f8072df09eab20a) {
      this.model = arg0_m2f8072df09eab20a;
      this.material = arg1_m2f8072df09eab20a;
      this.openness = arg2_m2f8072df09eab20a;
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(ResourceLocation texture, float openness) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<ChestSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         arg0_mede8d7a1251dc4c4 -> arg0_mede8d7a1251dc4c4.group(
               ResourceLocation.CODEC.fieldOf("texture").forGetter(ChestSpecialRenderer.Unbaked::texture),
               Codec.FLOAT.optionalFieldOf("openness", 0.0F).forGetter(ChestSpecialRenderer.Unbaked::openness)
            )
            .apply(arg0_mede8d7a1251dc4c4, ChestSpecialRenderer.Unbaked::new)
      );

      @Override
      public MapCodec<ChestSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet arg0_m9a0c0063bad2a2cf) {
         ChestModel local2_1_m9a0c0063bad2a2cf = new ChestModel(arg0_m9a0c0063bad2a2cf.bakeLayer(ModelLayers.CHEST));
         Material local3_2_m9a0c0063bad2a2cf = Sheets.chestMaterial(this.texture);
         return new ChestSpecialRenderer(local2_1_m9a0c0063bad2a2cf, local3_2_m9a0c0063bad2a2cf, this.openness);
      }

      public Unbaked(ResourceLocation arg0_m0f9a5ee4ac3049f0) {
         this(arg0_m0f9a5ee4ac3049f0, 0.0F);
      }
   }
}
