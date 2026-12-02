package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class HangingSignEditScreen extends AbstractSignEditScreen {
   public static final float MAGIC_BACKGROUND_SCALE = 4.5F;
   private static final Vector3f TEXT_SCALE = new Vector3f(1.0F, 1.0F, 1.0F);
   private static final int TEXTURE_WIDTH = 16;
   private static final int TEXTURE_HEIGHT = 16;
   private final ResourceLocation texture = ResourceLocation.withDefaultNamespace("textures/gui/hanging_signs/" + this.woodType.name() + ".png");

   @Override
   protected void offsetSign(GuiGraphics arg0_m43eec4e4c1a7e61d, BlockState arg1_m43eec4e4c1a7e61d) {
      arg0_m43eec4e4c1a7e61d.pose().translate(this.width / 2.0F, 125.0F, 50.0F);
   }

   public HangingSignEditScreen(SignBlockEntity arg0_mfe11179e002f30e0, boolean arg1_mfe11179e002f30e0, boolean arg2_mfe11179e002f30e0) {
      super(arg0_mfe11179e002f30e0, arg1_mfe11179e002f30e0, arg2_mfe11179e002f30e0, Component.translatable("hanging_sign.edit"));
   }

   @Override
   protected void renderSignBackground(GuiGraphics arg0_mfed9ea6e4210ad2a) {
      arg0_mfed9ea6e4210ad2a.pose().translate(0.0F, -13.0F, 0.0F);
      arg0_mfed9ea6e4210ad2a.pose().scale(4.5F, 4.5F, 1.0F);
      arg0_mfed9ea6e4210ad2a.blit(RenderType::guiTextured, this.texture, -8, -8, 0.0F, 0.0F, 16, 16, 16, 16);
   }

   @Override
   protected Vector3f getSignTextScale() {
      return TEXT_SCALE;
   }
}
