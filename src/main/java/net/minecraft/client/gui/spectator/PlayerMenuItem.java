package net.minecraft.client.gui.spectator;

import com.mojang.authlib.GameProfile;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PlayerMenuItem implements SpectatorMenuItem {
   private final GameProfile profile;
   private final Supplier<PlayerSkin> skin;
   private final Component name;

   public PlayerMenuItem(GameProfile arg0_m37ee90953aad59ff) {
      this.profile = arg0_m37ee90953aad59ff;
      this.skin = Minecraft.getInstance().getSkinManager().lookupInsecure(arg0_m37ee90953aad59ff);
      this.name = Component.literal(arg0_m37ee90953aad59ff.getName());
   }

   @Override
   public boolean isEnabled() {
      return true;
   }

   @Override
   public void selectItem(SpectatorMenu arg0_m1cd495ba7db48dee) {
      Minecraft.getInstance().getConnection().send(new ServerboundTeleportToEntityPacket(this.profile.getId()));
   }

   @Override
   public void renderIcon(GuiGraphics arg0_m4a366399be943253, float arg1_m4a366399be943253, float arg2_m4a366399be943253) {
      PlayerFaceRenderer.draw(arg0_m4a366399be943253, this.skin.get(), 2, 2, 12, ARGB.white(arg2_m4a366399be943253));
   }

   @Override
   public Component getName() {
      return this.name;
   }
}
