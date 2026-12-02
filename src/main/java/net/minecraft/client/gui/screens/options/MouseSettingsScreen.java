package net.minecraft.client.gui.screens.options;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import java.util.stream.Stream;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MouseSettingsScreen extends OptionsSubScreen {
   private static final Component TITLE = Component.translatable("options.mouse_settings.title");

   public static OptionInstance<?>[] options(Options arg0_ma97813ae241c47db) {
      return new OptionInstance[]{
         arg0_ma97813ae241c47db.sensitivity(),
         arg0_ma97813ae241c47db.invertYMouse(),
         arg0_ma97813ae241c47db.mouseWheelSensitivity(),
         arg0_ma97813ae241c47db.discreteMouseScroll(),
         arg0_ma97813ae241c47db.touchscreen()
      };
   }

   public MouseSettingsScreen(Screen arg0_md5cfcb3e57def5d6, Options arg1_md5cfcb3e57def5d6) {
      super(arg0_md5cfcb3e57def5d6, arg1_md5cfcb3e57def5d6, TITLE);
   }

   @Override
   protected void addOptions() {
      if (InputConstants.isRawMouseInputSupported()) {
         this.list.addSmall(Stream.concat(Arrays.stream(options(this.options)), Stream.of(this.options.rawMouseInput())).toArray(OptionInstance[]::new));
      } else {
         this.list.addSmall(options(this.options));
      }
   }
}
