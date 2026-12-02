package net.minecraft.client.gui.screens.inventory;

import net.minecraft.network.protocol.game.ServerboundSetCommandMinecartPacket;
import net.minecraft.world.entity.vehicle.MinecartCommandBlock;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MinecartCommandBlockEditScreen extends AbstractCommandBlockEditScreen {
   private final BaseCommandBlock commandBlock;

   public MinecartCommandBlockEditScreen(BaseCommandBlock var1) {
      this.commandBlock = var1;
   }

   @Override
   protected void init() {
      super.init();
      this.commandEdit.setValue(this.getCommandBlock().getCommand());
   }

   @Override
   int getPreviousY() {
      return 150;
   }

   @Override
   protected void populateAndSendPacket(BaseCommandBlock var1) {
      if (var1 instanceof MinecartCommandBlock.MinecartCommandBase var2) {
         this.minecraft
            .getConnection()
            .send(new ServerboundSetCommandMinecartPacket(var2.getMinecart().getId(), this.commandEdit.getValue(), var1.isTrackOutput()));
      }
   }

   @Override
   public BaseCommandBlock getCommandBlock() {
      return this.commandBlock;
   }
}
