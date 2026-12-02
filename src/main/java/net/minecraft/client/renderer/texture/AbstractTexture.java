package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.TriState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractTexture implements AutoCloseable {
   public static final int NOT_ASSIGNED = -1;
   protected int id = -1;
   protected boolean defaultBlur;
   private int wrapS = 10497;
   private int wrapT = 10497;
   private int minFilter = 9986;
   private int magFilter = 9729;

   @Override
   public void close() {
   }

   public void setFilter(boolean arg0_mf139fd405664189b, boolean arg1_mf139fd405664189b) {
      RenderSystem.assertOnRenderThreadOrInit();
      int local3_3_mf139fd405664189b;
      int local4_4_mf139fd405664189b;
      if (arg0_mf139fd405664189b) {
         local3_3_mf139fd405664189b = arg1_mf139fd405664189b ? 9987 : 9729;
         local4_4_mf139fd405664189b = 9729;
      } else {
         local3_3_mf139fd405664189b = arg1_mf139fd405664189b ? 9986 : 9728;
         local4_4_mf139fd405664189b = 9728;
      }

      boolean local5_12_mf139fd405664189b = this.minFilter != local3_3_mf139fd405664189b;
      boolean local6_15_mf139fd405664189b = this.magFilter != local4_4_mf139fd405664189b;
      if (local6_15_mf139fd405664189b || local5_12_mf139fd405664189b) {
         this.bind();
         if (local5_12_mf139fd405664189b) {
            GlStateManager._texParameter(3553, 10241, local3_3_mf139fd405664189b);
            this.minFilter = local3_3_mf139fd405664189b;
         }

         if (local6_15_mf139fd405664189b) {
            GlStateManager._texParameter(3553, 10240, local4_4_mf139fd405664189b);
            this.magFilter = local4_4_mf139fd405664189b;
         }
      }
   }

   public int getId() {
      RenderSystem.assertOnRenderThreadOrInit();
      if (this.id == -1) {
         this.id = TextureUtil.generateTextureId();
      }

      return this.id;
   }

   public void bind() {
      if (!RenderSystem.isOnRenderThreadOrInit()) {
         RenderSystem.recordRenderCall(() -> GlStateManager._bindTexture(this.getId()));
      } else {
         GlStateManager._bindTexture(this.getId());
      }
   }

   public void setClamp(boolean arg0_m1e548aaa307eca20) {
      RenderSystem.assertOnRenderThreadOrInit();
      int local2_1_m1e548aaa307eca20;
      int local3_2_m1e548aaa307eca20;
      if (arg0_m1e548aaa307eca20) {
         local2_1_m1e548aaa307eca20 = 33071;
         local3_2_m1e548aaa307eca20 = 33071;
      } else {
         local2_1_m1e548aaa307eca20 = 10497;
         local3_2_m1e548aaa307eca20 = 10497;
      }

      boolean local4_8_m1e548aaa307eca20 = this.wrapS != local2_1_m1e548aaa307eca20;
      boolean local5_11_m1e548aaa307eca20 = this.wrapT != local3_2_m1e548aaa307eca20;
      if (local4_8_m1e548aaa307eca20 || local5_11_m1e548aaa307eca20) {
         this.bind();
         if (local4_8_m1e548aaa307eca20) {
            GlStateManager._texParameter(3553, 10242, local2_1_m1e548aaa307eca20);
            this.wrapS = local2_1_m1e548aaa307eca20;
         }

         if (local5_11_m1e548aaa307eca20) {
            GlStateManager._texParameter(3553, 10243, local3_2_m1e548aaa307eca20);
            this.wrapT = local3_2_m1e548aaa307eca20;
         }
      }
   }

   public void releaseId() {
      if (!RenderSystem.isOnRenderThread()) {
         RenderSystem.recordRenderCall(() -> {
            if (this.id != -1) {
               TextureUtil.releaseTextureId(this.id);
               this.id = -1;
            }
         });
      } else if (this.id != -1) {
         TextureUtil.releaseTextureId(this.id);
         this.id = -1;
      }
   }

   public void setFilter(TriState arg0_m2b2ba30dff2c1eb2, boolean arg1_m2b2ba30dff2c1eb2) {
      this.setFilter(arg0_m2b2ba30dff2c1eb2.toBoolean(this.defaultBlur), arg1_m2b2ba30dff2c1eb2);
   }
}
