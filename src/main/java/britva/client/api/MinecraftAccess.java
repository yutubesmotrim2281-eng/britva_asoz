package britva.client.api;

import com.mojang.blaze3d.platform.Window;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;

public interface MinecraftAccess {
   Minecraft mc = Minecraft.getInstance();
   Window window = mc.getWindow();
   LocalPlayer player = mc.player;
   ClientLevel level = mc.level;
   float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
   File clientDirectory = new File(Minecraft.getInstance().gameDirectory, "britva");
   String CLIENT_VERSION = "2.1";


   default String getClientVersion() {
      return "2.1";
   }
}
