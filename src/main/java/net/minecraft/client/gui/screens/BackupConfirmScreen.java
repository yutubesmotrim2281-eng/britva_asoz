package net.minecraft.client.gui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BackupConfirmScreen extends Screen {
   private static final Component SKIP_AND_JOIN = Component.translatable("selectWorld.backupJoinSkipButton");
   public static final Component BACKUP_AND_JOIN = Component.translatable("selectWorld.backupJoinConfirmButton");
   private final Runnable onCancel;
   protected final BackupConfirmScreen.Listener onProceed;
   private final Component description;
   private final boolean promptForCacheErase;
   private MultiLineLabel message = MultiLineLabel.EMPTY;
   final Component confirmation;
   protected int id;
   private Checkbox eraseCache;

   @Override
   public void render(GuiGraphics arg0_ma202489a86af819d, int arg1_ma202489a86af819d, int arg2_ma202489a86af819d, float arg3_ma202489a86af819d) {
      super.render(arg0_ma202489a86af819d, arg1_ma202489a86af819d, arg2_ma202489a86af819d, arg3_ma202489a86af819d);
      arg0_ma202489a86af819d.drawCenteredString(this.font, this.title, this.width / 2, 50, 16777215);
      this.message.renderCentered(arg0_ma202489a86af819d, this.width / 2, 70);
   }

   @Override
   protected void init() {
      super.init();
      this.message = MultiLineLabel.create(this.font, this.description, this.width - 50);
      int local1_1_me51506a27f90191b = (this.message.getLineCount() + 1) * 9;
      this.eraseCache = Checkbox.builder(Component.translatable("selectWorld.backupEraseCache"), this.font)
         .pos(this.width / 2 - 155 + 80, 76 + local1_1_me51506a27f90191b)
         .build();
      if (this.promptForCacheErase) {
         this.addRenderableWidget(this.eraseCache);
      }

      this.addRenderableWidget(
         Button.builder(this.confirmation, arg0_m672258e3c11ed3ed -> this.onProceed.proceed(true, this.eraseCache.selected()))
            .bounds(this.width / 2 - 155, 100 + local1_1_me51506a27f90191b, 150, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(SKIP_AND_JOIN, arg0_mba7bed6ee90ff502 -> this.onProceed.proceed(false, this.eraseCache.selected()))
            .bounds(this.width / 2 - 155 + 160, 100 + local1_1_me51506a27f90191b, 150, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_m98c01d5226ab7154 -> this.onCancel.run())
            .bounds(this.width / 2 - 155 + 80, 124 + local1_1_me51506a27f90191b, 150, 20)
            .build()
      );
   }

   @Override
   public boolean keyPressed(int arg0_mb7b05473edd7a806, int arg1_mb7b05473edd7a806, int arg2_mb7b05473edd7a806) {
      if (arg0_mb7b05473edd7a806 == 256) {
         this.onCancel.run();
         return true;
      } else {
         return super.keyPressed(arg0_mb7b05473edd7a806, arg1_mb7b05473edd7a806, arg2_mb7b05473edd7a806);
      }
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   public BackupConfirmScreen(
      Runnable arg0_m092bb04254ba13e3,
      BackupConfirmScreen.Listener arg1_m092bb04254ba13e3,
      Component arg2_m092bb04254ba13e3,
      Component arg3_m092bb04254ba13e3,
      boolean arg4_m092bb04254ba13e3
   ) {
      this(arg0_m092bb04254ba13e3, arg1_m092bb04254ba13e3, arg2_m092bb04254ba13e3, arg3_m092bb04254ba13e3, BACKUP_AND_JOIN, arg4_m092bb04254ba13e3);
   }

   public BackupConfirmScreen(
      Runnable arg0_m583ba6eeba200938,
      BackupConfirmScreen.Listener arg1_m583ba6eeba200938,
      Component arg2_m583ba6eeba200938,
      Component arg3_m583ba6eeba200938,
      Component arg4_m583ba6eeba200938,
      boolean arg5_m583ba6eeba200938
   ) {
      super(arg2_m583ba6eeba200938);
      this.onCancel = arg0_m583ba6eeba200938;
      this.onProceed = arg1_m583ba6eeba200938;
      this.description = arg3_m583ba6eeba200938;
      this.promptForCacheErase = arg5_m583ba6eeba200938;
      this.confirmation = arg4_m583ba6eeba200938;
   }

   @OnlyIn(Dist.CLIENT)
   public interface Listener {
      void proceed(boolean var1, boolean var2);
   }
}
