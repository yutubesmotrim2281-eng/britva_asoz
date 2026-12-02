package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCommandBlockPacket;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CommandBlockEditScreen extends AbstractCommandBlockEditScreen {
   private final CommandBlockEntity autoCommandBlock;
   private CycleButton<CommandBlockEntity.Mode> modeButton;
   private CycleButton<Boolean> conditionalButton;
   private CycleButton<Boolean> autoexecButton;
   private CommandBlockEntity.Mode mode = CommandBlockEntity.Mode.REDSTONE;
   private boolean conditional;
   private boolean autoexec;

   @Override
   public void resize(Minecraft arg0_m0afd04941d8bfea0, int arg1_m0afd04941d8bfea0, int arg2_m0afd04941d8bfea0) {
      super.resize(arg0_m0afd04941d8bfea0, arg1_m0afd04941d8bfea0, arg2_m0afd04941d8bfea0);
      this.enableControls(true);
   }

   @Override
   protected void init() {
      super.init();
      this.modeButton = this.addRenderableWidget(
         CycleButton.<CommandBlockEntity.Mode>builder(arg0_m598c1b37e70e465b -> {
               return switch (arg0_m598c1b37e70e465b) {
                  case SEQUENCE -> Component.translatable("advMode.mode.sequence");
                  case AUTO -> Component.translatable("advMode.mode.auto");
                  case REDSTONE -> Component.translatable("advMode.mode.redstone");
               };
            })
            .withValues(CommandBlockEntity.Mode.values())
            .displayOnlyValue()
            .withInitialValue(this.mode)
            .create(
               this.width / 2 - 50 - 100 - 4,
               165,
               100,
               20,
               Component.translatable("advMode.mode"),
               (arg0_mb46fbcf3e5340442, arg1_mb46fbcf3e5340442) -> this.mode = arg1_mb46fbcf3e5340442
            )
      );
      this.conditionalButton = this.addRenderableWidget(
         CycleButton.booleanBuilder(Component.translatable("advMode.mode.conditional"), Component.translatable("advMode.mode.unconditional"))
            .displayOnlyValue()
            .withInitialValue(this.conditional)
            .create(
               this.width / 2 - 50,
               165,
               100,
               20,
               Component.translatable("advMode.type"),
               (arg0_m01ee0c31e2a72a17, arg1_m01ee0c31e2a72a17) -> this.conditional = arg1_m01ee0c31e2a72a17
            )
      );
      this.autoexecButton = this.addRenderableWidget(
         CycleButton.booleanBuilder(Component.translatable("advMode.mode.autoexec.bat"), Component.translatable("advMode.mode.redstoneTriggered"))
            .displayOnlyValue()
            .withInitialValue(this.autoexec)
            .create(
               this.width / 2 + 50 + 4,
               165,
               100,
               20,
               Component.translatable("advMode.triggering"),
               (arg0_m93b3ea53df65b618, arg1_m93b3ea53df65b618) -> this.autoexec = arg1_m93b3ea53df65b618
            )
      );
      this.enableControls(false);
   }

   @Override
   protected void populateAndSendPacket(BaseCommandBlock arg0_mf00e96f81fb24490) {
      this.minecraft
         .getConnection()
         .send(
            new ServerboundSetCommandBlockPacket(
               BlockPos.containing(arg0_mf00e96f81fb24490.getPosition()),
               this.commandEdit.getValue(),
               this.mode,
               arg0_mf00e96f81fb24490.isTrackOutput(),
               this.conditional,
               this.autoexec
            )
         );
   }

   @Override
   int getPreviousY() {
      return 135;
   }

   public void updateGui() {
      BaseCommandBlock local1_1_m3d792e53fa35057c = this.autoCommandBlock.getCommandBlock();
      this.commandEdit.setValue(local1_1_m3d792e53fa35057c.getCommand());
      boolean local2_2_m3d792e53fa35057c = local1_1_m3d792e53fa35057c.isTrackOutput();
      this.mode = this.autoCommandBlock.getMode();
      this.conditional = this.autoCommandBlock.isConditional();
      this.autoexec = this.autoCommandBlock.isAutomatic();
      this.outputButton.setValue(local2_2_m3d792e53fa35057c);
      this.modeButton.setValue(this.mode);
      this.conditionalButton.setValue(this.conditional);
      this.autoexecButton.setValue(this.autoexec);
      this.updatePreviousOutput(local2_2_m3d792e53fa35057c);
      this.enableControls(true);
   }

   private void enableControls(boolean arg0_m327b2c548305ae3d) {
      this.doneButton.active = arg0_m327b2c548305ae3d;
      this.outputButton.active = arg0_m327b2c548305ae3d;
      this.modeButton.active = arg0_m327b2c548305ae3d;
      this.conditionalButton.active = arg0_m327b2c548305ae3d;
      this.autoexecButton.active = arg0_m327b2c548305ae3d;
   }

   @Override
   BaseCommandBlock getCommandBlock() {
      return this.autoCommandBlock.getCommandBlock();
   }

   public CommandBlockEditScreen(CommandBlockEntity arg0_m7a5bbda2740d3b79) {
      this.autoCommandBlock = arg0_m7a5bbda2740d3b79;
   }
}
