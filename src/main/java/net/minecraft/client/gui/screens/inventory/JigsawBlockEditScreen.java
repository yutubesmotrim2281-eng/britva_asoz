package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundJigsawGeneratePacket;
import net.minecraft.network.protocol.game.ServerboundSetJigsawBlockPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class JigsawBlockEditScreen extends Screen {
   private static final Component JOINT_LABEL = Component.translatable("jigsaw_block.joint_label");
   private static final Component POOL_LABEL = Component.translatable("jigsaw_block.pool");
   private static final Component NAME_LABEL = Component.translatable("jigsaw_block.name");
   private static final Component TARGET_LABEL = Component.translatable("jigsaw_block.target");
   private static final Component FINAL_STATE_LABEL = Component.translatable("jigsaw_block.final_state");
   private static final Component PLACEMENT_PRIORITY_LABEL = Component.translatable("jigsaw_block.placement_priority");
   private static final Component PLACEMENT_PRIORITY_TOOLTIP = Component.translatable("jigsaw_block.placement_priority.tooltip");
   private static final Component SELECTION_PRIORITY_LABEL = Component.translatable("jigsaw_block.selection_priority");
   private static final Component SELECTION_PRIORITY_TOOLTIP = Component.translatable("jigsaw_block.selection_priority.tooltip");
   private final JigsawBlockEntity jigsawEntity;
   private EditBox nameEdit;
   private EditBox targetEdit;
   private EditBox poolEdit;
   private EditBox finalStateEdit;
   private EditBox selectionPriorityEdit;
   private EditBox placementPriorityEdit;
   int levels;
   private boolean keepJigsaws = true;
   private CycleButton<JigsawBlockEntity.JointType> jointButton;
   private Button doneButton;
   private Button generateButton;
   private JigsawBlockEntity.JointType joint;

   private void onDone() {
      this.sendToServer();
      this.minecraft.setScreen(null);
   }

   @Override
   public void onClose() {
      this.onCancel();
   }

   public JigsawBlockEditScreen(JigsawBlockEntity arg0_m68ae0196e94e61b2) {
      super(GameNarrator.NO_TITLE);
      this.jigsawEntity = arg0_m68ae0196e94e61b2;
   }

   private int parseAsInt(String arg0_ma78b09ad6bd1aa00) {
      try {
         return Integer.parseInt(arg0_ma78b09ad6bd1aa00);
      } catch (NumberFormatException local2_3_ma78b09ad6bd1aa00) {
         return 0;
      }
   }

   private void sendGenerate() {
      this.minecraft.getConnection().send(new ServerboundJigsawGeneratePacket(this.jigsawEntity.getBlockPos(), this.levels, this.keepJigsaws));
   }

   @Override
   protected void init() {
      this.poolEdit = new EditBox(this.font, this.width / 2 - 153, 20, 300, 20, POOL_LABEL);
      this.poolEdit.setMaxLength(128);
      this.poolEdit.setValue(this.jigsawEntity.getPool().location().toString());
      this.poolEdit.setResponder(arg0_m6476965508b08a3f -> this.updateValidity());
      this.addWidget(this.poolEdit);
      this.nameEdit = new EditBox(this.font, this.width / 2 - 153, 55, 300, 20, NAME_LABEL);
      this.nameEdit.setMaxLength(128);
      this.nameEdit.setValue(this.jigsawEntity.getName().toString());
      this.nameEdit.setResponder(arg0_mf0a49b34636a7702 -> this.updateValidity());
      this.addWidget(this.nameEdit);
      this.targetEdit = new EditBox(this.font, this.width / 2 - 153, 90, 300, 20, TARGET_LABEL);
      this.targetEdit.setMaxLength(128);
      this.targetEdit.setValue(this.jigsawEntity.getTarget().toString());
      this.targetEdit.setResponder(arg0_mf52a486ec88791a9 -> this.updateValidity());
      this.addWidget(this.targetEdit);
      this.finalStateEdit = new EditBox(this.font, this.width / 2 - 153, 125, 300, 20, FINAL_STATE_LABEL);
      this.finalStateEdit.setMaxLength(256);
      this.finalStateEdit.setValue(this.jigsawEntity.getFinalState());
      this.addWidget(this.finalStateEdit);
      this.selectionPriorityEdit = new EditBox(this.font, this.width / 2 - 153, 160, 98, 20, SELECTION_PRIORITY_LABEL);
      this.selectionPriorityEdit.setMaxLength(3);
      this.selectionPriorityEdit.setValue(Integer.toString(this.jigsawEntity.getSelectionPriority()));
      this.selectionPriorityEdit.setTooltip(Tooltip.create(SELECTION_PRIORITY_TOOLTIP));
      this.addWidget(this.selectionPriorityEdit);
      this.placementPriorityEdit = new EditBox(this.font, this.width / 2 - 50, 160, 98, 20, PLACEMENT_PRIORITY_LABEL);
      this.placementPriorityEdit.setMaxLength(3);
      this.placementPriorityEdit.setValue(Integer.toString(this.jigsawEntity.getPlacementPriority()));
      this.placementPriorityEdit.setTooltip(Tooltip.create(PLACEMENT_PRIORITY_TOOLTIP));
      this.addWidget(this.placementPriorityEdit);
      this.joint = this.jigsawEntity.getJoint();
      this.jointButton = this.addRenderableWidget(
         CycleButton.builder(JigsawBlockEntity.JointType::getTranslatedName)
            .withValues(JigsawBlockEntity.JointType.values())
            .withInitialValue(this.joint)
            .displayOnlyValue()
            .create(this.width / 2 + 54, 160, 100, 20, JOINT_LABEL, (arg0_m6ee31fc51b11d8b6, arg1_m6ee31fc51b11d8b6) -> this.joint = arg1_m6ee31fc51b11d8b6)
      );
      boolean local1_1_md095efda13a9f236 = JigsawBlock.getFrontFacing(this.jigsawEntity.getBlockState()).getAxis().isVertical();
      this.jointButton.active = local1_1_md095efda13a9f236;
      this.jointButton.visible = local1_1_md095efda13a9f236;
      this.addRenderableWidget(new AbstractSliderButton(this.width / 2 - 154, 185, 100, 20, CommonComponents.EMPTY, 0.0) {
         {
            this.updateMessage();
         }

         @Override
         public void updateMessage() {
            this.setMessage(Component.translatable("jigsaw_block.levels", JigsawBlockEditScreen.this.levels));
         }

         @Override
         protected void applyValue() {
            JigsawBlockEditScreen.this.levels = Mth.floor(Mth.clampedLerp(0.0, 20.0, this.value));
         }
      });
      this.addRenderableWidget(
         CycleButton.onOffBuilder(this.keepJigsaws)
            .create(
               this.width / 2 - 50,
               185,
               100,
               20,
               Component.translatable("jigsaw_block.keep_jigsaws"),
               (arg0_m32fd47885bd2e605, arg1_m32fd47885bd2e605) -> this.keepJigsaws = arg1_m32fd47885bd2e605
            )
      );
      this.generateButton = this.addRenderableWidget(Button.builder(Component.translatable("jigsaw_block.generate"), arg0_m2bb12fd6c6cc1b18 -> {
         this.onDone();
         this.sendGenerate();
      }).bounds(this.width / 2 + 54, 185, 100, 20).build());
      this.doneButton = this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, arg0_m162def7a2a6984f0 -> this.onDone()).bounds(this.width / 2 - 4 - 150, 210, 150, 20).build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_m179354f0d54b1d9e -> this.onCancel()).bounds(this.width / 2 + 4, 210, 150, 20).build()
      );
      this.updateValidity();
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m4a171e7f187d91dd, int arg1_m4a171e7f187d91dd, int arg2_m4a171e7f187d91dd, float arg3_m4a171e7f187d91dd) {
      this.renderTransparentBackground(arg0_m4a171e7f187d91dd);
   }

   private void updateValidity() {
      boolean local1_3_mffc6923a6e520441 = isValidResourceLocation(this.nameEdit.getValue())
         && isValidResourceLocation(this.targetEdit.getValue())
         && isValidResourceLocation(this.poolEdit.getValue());
      this.doneButton.active = local1_3_mffc6923a6e520441;
      this.generateButton.active = local1_3_mffc6923a6e520441;
   }

   @Override
   public boolean keyPressed(int arg0_m35a2bf491d730c4e, int arg1_m35a2bf491d730c4e, int arg2_m35a2bf491d730c4e) {
      if (super.keyPressed(arg0_m35a2bf491d730c4e, arg1_m35a2bf491d730c4e, arg2_m35a2bf491d730c4e)) {
         return true;
      } else if (this.doneButton.active && (arg0_m35a2bf491d730c4e == 257 || arg0_m35a2bf491d730c4e == 335)) {
         this.onDone();
         return true;
      } else {
         return false;
      }
   }

   private void sendToServer() {
      this.minecraft
         .getConnection()
         .send(
            new ServerboundSetJigsawBlockPacket(
               this.jigsawEntity.getBlockPos(),
               ResourceLocation.parse(this.nameEdit.getValue()),
               ResourceLocation.parse(this.targetEdit.getValue()),
               ResourceLocation.parse(this.poolEdit.getValue()),
               this.finalStateEdit.getValue(),
               this.joint,
               this.parseAsInt(this.selectionPriorityEdit.getValue()),
               this.parseAsInt(this.placementPriorityEdit.getValue())
            )
         );
   }

   private void onCancel() {
      this.minecraft.setScreen(null);
   }

   @Override
   public void render(GuiGraphics arg0_m5f5e09e05f818832, int arg1_m5f5e09e05f818832, int arg2_m5f5e09e05f818832, float arg3_m5f5e09e05f818832) {
      super.render(arg0_m5f5e09e05f818832, arg1_m5f5e09e05f818832, arg2_m5f5e09e05f818832, arg3_m5f5e09e05f818832);
      arg0_m5f5e09e05f818832.drawString(this.font, POOL_LABEL, this.width / 2 - 153, 10, 10526880);
      this.poolEdit.render(arg0_m5f5e09e05f818832, arg1_m5f5e09e05f818832, arg2_m5f5e09e05f818832, arg3_m5f5e09e05f818832);
      arg0_m5f5e09e05f818832.drawString(this.font, NAME_LABEL, this.width / 2 - 153, 45, 10526880);
      this.nameEdit.render(arg0_m5f5e09e05f818832, arg1_m5f5e09e05f818832, arg2_m5f5e09e05f818832, arg3_m5f5e09e05f818832);
      arg0_m5f5e09e05f818832.drawString(this.font, TARGET_LABEL, this.width / 2 - 153, 80, 10526880);
      this.targetEdit.render(arg0_m5f5e09e05f818832, arg1_m5f5e09e05f818832, arg2_m5f5e09e05f818832, arg3_m5f5e09e05f818832);
      arg0_m5f5e09e05f818832.drawString(this.font, FINAL_STATE_LABEL, this.width / 2 - 153, 115, 10526880);
      this.finalStateEdit.render(arg0_m5f5e09e05f818832, arg1_m5f5e09e05f818832, arg2_m5f5e09e05f818832, arg3_m5f5e09e05f818832);
      arg0_m5f5e09e05f818832.drawString(this.font, SELECTION_PRIORITY_LABEL, this.width / 2 - 153, 150, 10526880);
      this.placementPriorityEdit.render(arg0_m5f5e09e05f818832, arg1_m5f5e09e05f818832, arg2_m5f5e09e05f818832, arg3_m5f5e09e05f818832);
      arg0_m5f5e09e05f818832.drawString(this.font, PLACEMENT_PRIORITY_LABEL, this.width / 2 - 50, 150, 10526880);
      this.selectionPriorityEdit.render(arg0_m5f5e09e05f818832, arg1_m5f5e09e05f818832, arg2_m5f5e09e05f818832, arg3_m5f5e09e05f818832);
      if (JigsawBlock.getFrontFacing(this.jigsawEntity.getBlockState()).getAxis().isVertical()) {
         arg0_m5f5e09e05f818832.drawString(this.font, JOINT_LABEL, this.width / 2 + 53, 150, 10526880);
      }
   }

   @Override
   public void resize(Minecraft arg0_m02d18c339a072aa3, int arg1_m02d18c339a072aa3, int arg2_m02d18c339a072aa3) {
      String local4_1_m02d18c339a072aa3 = this.nameEdit.getValue();
      String local5_2_m02d18c339a072aa3 = this.targetEdit.getValue();
      String local6_3_m02d18c339a072aa3 = this.poolEdit.getValue();
      String local7_4_m02d18c339a072aa3 = this.finalStateEdit.getValue();
      String local8_5_m02d18c339a072aa3 = this.selectionPriorityEdit.getValue();
      String local9_6_m02d18c339a072aa3 = this.placementPriorityEdit.getValue();
      int local10_7_m02d18c339a072aa3 = this.levels;
      JigsawBlockEntity.JointType local11_8_m02d18c339a072aa3 = this.joint;
      this.init(arg0_m02d18c339a072aa3, arg1_m02d18c339a072aa3, arg2_m02d18c339a072aa3);
      this.nameEdit.setValue(local4_1_m02d18c339a072aa3);
      this.targetEdit.setValue(local5_2_m02d18c339a072aa3);
      this.poolEdit.setValue(local6_3_m02d18c339a072aa3);
      this.finalStateEdit.setValue(local7_4_m02d18c339a072aa3);
      this.levels = local10_7_m02d18c339a072aa3;
      this.joint = local11_8_m02d18c339a072aa3;
      this.jointButton.setValue(local11_8_m02d18c339a072aa3);
      this.selectionPriorityEdit.setValue(local8_5_m02d18c339a072aa3);
      this.placementPriorityEdit.setValue(local9_6_m02d18c339a072aa3);
   }

   public static boolean isValidResourceLocation(String arg0_md564736956abd87e) {
      return ResourceLocation.tryParse(arg0_md564736956abd87e) != null;
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.poolEdit);
   }
}
