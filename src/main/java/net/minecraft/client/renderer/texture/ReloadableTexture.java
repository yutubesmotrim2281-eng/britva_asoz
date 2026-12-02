package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.MaterialTextureMaps;

@OnlyIn(Dist.CLIENT)
public abstract class ReloadableTexture extends AbstractTexture {
   private final ResourceLocation resourceId;

   public abstract TextureContents loadContents(ResourceManager var1) throws IOException;

   public ReloadableTexture(ResourceLocation arg0_ma5b5ac80e5d13ccf) {
      this.resourceId = arg0_ma5b5ac80e5d13ccf;
   }

   public void apply(TextureContents arg0_md911b979090d2b0f) {
      boolean local2_1_md911b979090d2b0f = arg0_md911b979090d2b0f.clamp();
      boolean local3_2_md911b979090d2b0f = arg0_md911b979090d2b0f.blur();
      this.defaultBlur = local3_2_md911b979090d2b0f;
      NativeImage local4_3_md911b979090d2b0f = arg0_md911b979090d2b0f.image();
      if (!RenderSystem.isOnRenderThreadOrInit()) {
         RenderSystem.recordRenderCall(() -> this.doLoad(local4_3_md911b979090d2b0f, local3_2_md911b979090d2b0f, local2_1_md911b979090d2b0f));
      } else {
         this.doLoad(local4_3_md911b979090d2b0f, local3_2_md911b979090d2b0f, local2_1_md911b979090d2b0f);
      }
   }

   public ResourceLocation resourceId() {
      return this.resourceId;
   }

   private void doLoad(NativeImage arg0_mdd48ff313b4b899b, boolean arg1_mdd48ff313b4b899b, boolean arg2_mdd48ff313b4b899b) {
      TextureUtil.prepareImage(this.getId(), 0, arg0_mdd48ff313b4b899b.getWidth(), arg0_mdd48ff313b4b899b.getHeight());
      this.setFilter(arg1_mdd48ff313b4b899b, false);
      this.setClamp(arg2_mdd48ff313b4b899b);
      int local4_1_mdd48ff313b4b899b = arg0_mdd48ff313b4b899b.getWidth();
      int local5_2_mdd48ff313b4b899b = arg0_mdd48ff313b4b899b.getHeight();
      arg0_mdd48ff313b4b899b.upload(0, 0, 0, 0, 0, local4_1_mdd48ff313b4b899b, local5_2_mdd48ff313b4b899b, true);
      sg.MaterialTextureMaps.loadTextureMaps(this.getId(), this.resourceId, local4_1_mdd48ff313b4b899b, local5_2_mdd48ff313b4b899b);
   }
}
