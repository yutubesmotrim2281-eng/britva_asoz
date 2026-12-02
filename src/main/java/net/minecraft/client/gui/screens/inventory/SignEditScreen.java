package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class SignEditScreen extends AbstractSignEditScreen {
   public static final float MAGIC_SCALE_NUMBER = 62.500004F;
   public static final float MAGIC_TEXT_SCALE = 0.9765628F;
   private static final Vector3f TEXT_SCALE = new Vector3f(0.9765628F, 0.9765628F, 0.9765628F);
   @Nullable
   private Model signModel;

   @Override
   protected void init() {
      super.init();
      boolean local1_1_me961bbef2a777a30 = this.sign.getBlockState().getBlock() instanceof StandingSignBlock;
      this.signModel = SignRenderer.createSignModel(this.minecraft.getEntityModels(), this.woodType, local1_1_me961bbef2a777a30);
   }

   @Override
   protected Vector3f getSignTextScale() {
      return TEXT_SCALE;
   }

   @Override
   protected void offsetSign(GuiGraphics arg0_mf574e4c98301a1a4, BlockState arg1_mf574e4c98301a1a4) {
      super.offsetSign(arg0_mf574e4c98301a1a4, arg1_mf574e4c98301a1a4);
      boolean local3_1_mf574e4c98301a1a4 = arg1_mf574e4c98301a1a4.getBlock() instanceof StandingSignBlock;
      if (!local3_1_mf574e4c98301a1a4) {
         arg0_mf574e4c98301a1a4.pose().translate(0.0F, 35.0F, 0.0F);
      }
   }

   public SignEditScreen(SignBlockEntity arg0_m5a26a932b5da2993, boolean arg1_m5a26a932b5da2993, boolean arg2_m5a26a932b5da2993) {
      super(arg0_m5a26a932b5da2993, arg1_m5a26a932b5da2993, arg2_m5a26a932b5da2993);
   }

   @Override
   protected void renderSignBackground(GuiGraphics arg0_m6a19b21b52f3eb07) {
      if (this.signModel != null) {
         arg0_m6a19b21b52f3eb07.pose().translate(0.0F, 31.0F, 0.0F);
         arg0_m6a19b21b52f3eb07.pose().scale(62.500004F, 62.500004F, -62.500004F);
         arg0_m6a19b21b52f3eb07.drawSpecial(arg1_mf862c320135c4a56 -> {
            Material local3_1_mf862c320135c4a56 = Sheets.getSignMaterial(this.woodType);
            VertexConsumer local4_2_mf862c320135c4a56 = local3_1_mf862c320135c4a56.buffer(arg1_mf862c320135c4a56, this.signModel::renderType);
            this.signModel.renderToBuffer(arg0_m6a19b21b52f3eb07.pose(), local4_2_mf862c320135c4a56, 15728880, OverlayTexture.NO_OVERLAY);
         });
      }
   }
}
