package baritone.api;

import baritone.api.cache.IWorldScanner;
import baritone.api.command.ICommandSystem;
import baritone.api.schematic.ISchematicSystem;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;

public interface IBaritoneProvider {
   default IBaritone getBaritoneForPlayer(LocalPlayer arg0_m2ffa5791d0411410) {
      for (IBaritone local3_2_m2ffa5791d0411410 : this.getAllBaritones()) {
         if (Objects.equals(arg0_m2ffa5791d0411410, local3_2_m2ffa5791d0411410.getPlayerContext().player())) {
            return local3_2_m2ffa5791d0411410;
         }
      }

      return null;
   }

   default IBaritone getBaritoneForConnection(ClientPacketListener arg0_mec87f2d158fb4d7f) {
      for (IBaritone local3_2_mec87f2d158fb4d7f : this.getAllBaritones()) {
         LocalPlayer local4_3_mec87f2d158fb4d7f = local3_2_mec87f2d158fb4d7f.getPlayerContext().player();
         if (local4_3_mec87f2d158fb4d7f != null && local4_3_mec87f2d158fb4d7f.connection == arg0_mec87f2d158fb4d7f) {
            return local3_2_mec87f2d158fb4d7f;
         }
      }

      return null;
   }

   IBaritone createBaritone(Minecraft var1);

   IBaritone getPrimaryBaritone();

   ICommandSystem getCommandSystem();

   IWorldScanner getWorldScanner();

   default IBaritone getBaritoneForMinecraft(Minecraft arg0_md8ad2535df3ebdd0) {
      for (IBaritone local3_2_md8ad2535df3ebdd0 : this.getAllBaritones()) {
         if (Objects.equals(arg0_md8ad2535df3ebdd0, local3_2_md8ad2535df3ebdd0.getPlayerContext().minecraft())) {
            return local3_2_md8ad2535df3ebdd0;
         }
      }

      return null;
   }

   boolean destroyBaritone(IBaritone var1);

   List<IBaritone> getAllBaritones();

   ISchematicSystem getSchematicSystem();
}
