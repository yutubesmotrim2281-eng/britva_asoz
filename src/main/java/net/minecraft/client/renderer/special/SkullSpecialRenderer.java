package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SkullSpecialRenderer implements SpecialModelRenderer<ResolvableProfile> {
   private final SkullBlock.Type skullType;
   private final SkullModelBase model;
   @Nullable
   private final ResourceLocation textureOverride;
   private final float animation;

   @Nullable
   public ResolvableProfile extractArgument(ItemStack arg0_ma9a5809690b5c037) {
      return arg0_ma9a5809690b5c037.get(DataComponents.PROFILE);
   }

   public SkullSpecialRenderer(
      SkullBlock.Type arg0_m212558a7ad4e682b,
      SkullModelBase arg1_m212558a7ad4e682b,
      @Nullable ResourceLocation arg2_m212558a7ad4e682b,
      float arg3_m212558a7ad4e682b
   ) {
      this.skullType = arg0_m212558a7ad4e682b;
      this.model = arg1_m212558a7ad4e682b;
      this.textureOverride = arg2_m212558a7ad4e682b;
      this.animation = arg3_m212558a7ad4e682b;
   }

   public void render(
      @Nullable ResolvableProfile arg0_mb05a65ccc1f0c10d,
      ItemDisplayContext arg1_mb05a65ccc1f0c10d,
      PoseStack arg2_mb05a65ccc1f0c10d,
      MultiBufferSource arg3_mb05a65ccc1f0c10d,
      int arg4_mb05a65ccc1f0c10d,
      int arg5_mb05a65ccc1f0c10d,
      boolean arg6_mb05a65ccc1f0c10d
   ) {
      RenderType local8_1_mb05a65ccc1f0c10d = SkullBlockRenderer.getRenderType(this.skullType, arg0_mb05a65ccc1f0c10d, this.textureOverride);
      SkullBlockRenderer.renderSkull(
         null, 180.0F, this.animation, arg2_mb05a65ccc1f0c10d, arg3_mb05a65ccc1f0c10d, arg4_mb05a65ccc1f0c10d, this.model, local8_1_mb05a65ccc1f0c10d
      );
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(SkullBlock.Type kind, Optional<ResourceLocation> textureOverride, float animation) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<SkullSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         arg0_mf461ad70a6318778 -> arg0_mf461ad70a6318778.group(
               SkullBlock.Type.CODEC.fieldOf("kind").forGetter(SkullSpecialRenderer.Unbaked::kind),
               ResourceLocation.CODEC.optionalFieldOf("texture").forGetter(SkullSpecialRenderer.Unbaked::textureOverride),
               Codec.FLOAT.optionalFieldOf("animation", 0.0F).forGetter(SkullSpecialRenderer.Unbaked::animation)
            )
            .apply(arg0_mf461ad70a6318778, SkullSpecialRenderer.Unbaked::new)
      );

      @Override
      public MapCodec<SkullSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      public Unbaked(SkullBlock.Type arg0_m8db2c3a1264a7f1e) {
         this(arg0_m8db2c3a1264a7f1e, Optional.empty(), 0.0F);
      }

      @Nullable
      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet arg0_m1a669bb35874dbe5) {
         SkullModelBase local2_1_m1a669bb35874dbe5 = SkullBlockRenderer.createModel(arg0_m1a669bb35874dbe5, this.kind);
         ResourceLocation local3_2_m1a669bb35874dbe5 = this.textureOverride
            .<ResourceLocation>map(
               arg0_m4921af996605898f -> arg0_m4921af996605898f.withPath(arg0_m3b980b54c4fbc250 -> "textures/entity/" + arg0_m3b980b54c4fbc250 + ".png")
            )
            .orElse(null);
         return local2_1_m1a669bb35874dbe5 != null
            ? new SkullSpecialRenderer(this.kind, local2_1_m1a669bb35874dbe5, local3_2_m1a669bb35874dbe5, this.animation)
            : null;
      }
   }
}
