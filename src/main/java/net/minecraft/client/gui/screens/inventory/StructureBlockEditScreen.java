package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.ImmutableList;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetStructureBlockPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StructureBlockEditScreen extends Screen {
   private static final Component NAME_LABEL = Component.translatable("structure_block.structure_name");
   private static final Component POSITION_LABEL = Component.translatable("structure_block.position");
   private static final Component SIZE_LABEL = Component.translatable("structure_block.size");
   private static final Component INTEGRITY_LABEL = Component.translatable("structure_block.integrity");
   private static final Component CUSTOM_DATA_LABEL = Component.translatable("structure_block.custom_data");
   private static final Component INCLUDE_ENTITIES_LABEL = Component.translatable("structure_block.include_entities");
   private static final Component DETECT_SIZE_LABEL = Component.translatable("structure_block.detect_size");
   private static final Component SHOW_AIR_LABEL = Component.translatable("structure_block.show_air");
   private static final Component SHOW_BOUNDING_BOX_LABEL = Component.translatable("structure_block.show_boundingbox");
   private static final ImmutableList<StructureMode> ALL_MODES = ImmutableList.copyOf(StructureMode.values());
   private static final ImmutableList<StructureMode> DEFAULT_MODES = ALL_MODES.stream()
      .filter(arg0_mb28c3e121f7bf639 -> arg0_mb28c3e121f7bf639 != StructureMode.DATA)
      .collect(ImmutableList.toImmutableList());
   private final StructureBlockEntity structure;
   private Mirror initialMirror = Mirror.NONE;
   private Rotation initialRotation = Rotation.NONE;
   private StructureMode initialMode = StructureMode.DATA;
   private boolean initialEntityIgnoring;
   private boolean initialShowAir;
   private boolean initialShowBoundingBox;
   private EditBox nameEdit;
   private EditBox posXEdit;
   private EditBox posYEdit;
   private EditBox posZEdit;
   private EditBox sizeXEdit;
   private EditBox sizeYEdit;
   private EditBox sizeZEdit;
   private EditBox integrityEdit;
   private EditBox seedEdit;
   private EditBox dataEdit;
   private Button saveButton;
   private Button loadButton;
   private Button rot0Button;
   private Button rot90Button;
   private Button rot180Button;
   private Button rot270Button;
   private Button detectButton;
   private CycleButton<Boolean> includeEntitiesButton;
   private CycleButton<Mirror> mirrorButton;
   private CycleButton<Boolean> toggleAirButton;
   private CycleButton<Boolean> toggleBoundingBox;
   private final DecimalFormat decimalFormat = new DecimalFormat("0.0###");

   private float parseIntegrity(String arg0_m7c51c576148d4bdf) {
      try {
         return Float.valueOf(arg0_m7c51c576148d4bdf);
      } catch (NumberFormatException local2_3_m7c51c576148d4bdf) {
         return 1.0F;
      }
   }

   private void updateDirectionButtons() {
      this.rot0Button.active = true;
      this.rot90Button.active = true;
      this.rot180Button.active = true;
      this.rot270Button.active = true;
      switch (this.structure.getRotation()) {
         case NONE:
            this.rot0Button.active = false;
            break;
         case CLOCKWISE_180:
            this.rot180Button.active = false;
            break;
         case COUNTERCLOCKWISE_90:
            this.rot270Button.active = false;
            break;
         case CLOCKWISE_90:
            this.rot90Button.active = false;
      }
   }

   @Override
   public void resize(Minecraft arg0_m867ba1c178e2c330, int arg1_m867ba1c178e2c330, int arg2_m867ba1c178e2c330) {
      String local4_1_m867ba1c178e2c330 = this.nameEdit.getValue();
      String local5_2_m867ba1c178e2c330 = this.posXEdit.getValue();
      String local6_3_m867ba1c178e2c330 = this.posYEdit.getValue();
      String local7_4_m867ba1c178e2c330 = this.posZEdit.getValue();
      String local8_5_m867ba1c178e2c330 = this.sizeXEdit.getValue();
      String local9_6_m867ba1c178e2c330 = this.sizeYEdit.getValue();
      String local10_7_m867ba1c178e2c330 = this.sizeZEdit.getValue();
      String local11_8_m867ba1c178e2c330 = this.integrityEdit.getValue();
      String local12_9_m867ba1c178e2c330 = this.seedEdit.getValue();
      String local13_10_m867ba1c178e2c330 = this.dataEdit.getValue();
      this.init(arg0_m867ba1c178e2c330, arg1_m867ba1c178e2c330, arg2_m867ba1c178e2c330);
      this.nameEdit.setValue(local4_1_m867ba1c178e2c330);
      this.posXEdit.setValue(local5_2_m867ba1c178e2c330);
      this.posYEdit.setValue(local6_3_m867ba1c178e2c330);
      this.posZEdit.setValue(local7_4_m867ba1c178e2c330);
      this.sizeXEdit.setValue(local8_5_m867ba1c178e2c330);
      this.sizeYEdit.setValue(local9_6_m867ba1c178e2c330);
      this.sizeZEdit.setValue(local10_7_m867ba1c178e2c330);
      this.integrityEdit.setValue(local11_8_m867ba1c178e2c330);
      this.seedEdit.setValue(local12_9_m867ba1c178e2c330);
      this.dataEdit.setValue(local13_10_m867ba1c178e2c330);
   }

   private boolean sendToServer(StructureBlockEntity.UpdateType arg0_m53cacb6e36a2547f) {
      BlockPos local2_1_m53cacb6e36a2547f = new BlockPos(
         this.parseCoordinate(this.posXEdit.getValue()), this.parseCoordinate(this.posYEdit.getValue()), this.parseCoordinate(this.posZEdit.getValue())
      );
      Vec3i local3_2_m53cacb6e36a2547f = new Vec3i(
         this.parseCoordinate(this.sizeXEdit.getValue()), this.parseCoordinate(this.sizeYEdit.getValue()), this.parseCoordinate(this.sizeZEdit.getValue())
      );
      float local4_3_m53cacb6e36a2547f = this.parseIntegrity(this.integrityEdit.getValue());
      long local5_4_m53cacb6e36a2547f = this.parseSeed(this.seedEdit.getValue());
      this.minecraft
         .getConnection()
         .send(
            new ServerboundSetStructureBlockPacket(
               this.structure.getBlockPos(),
               arg0_m53cacb6e36a2547f,
               this.structure.getMode(),
               this.nameEdit.getValue(),
               local2_1_m53cacb6e36a2547f,
               local3_2_m53cacb6e36a2547f,
               this.structure.getMirror(),
               this.structure.getRotation(),
               this.dataEdit.getValue(),
               this.structure.isIgnoreEntities(),
               this.structure.getShowAir(),
               this.structure.getShowBoundingBox(),
               local4_3_m53cacb6e36a2547f,
               local5_4_m53cacb6e36a2547f
            )
         );
      return true;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void onClose() {
      this.onCancel();
   }

   private long parseSeed(String arg0_mc9e76a496187eff2) {
      try {
         return Long.valueOf(arg0_mc9e76a496187eff2);
      } catch (NumberFormatException local2_3_mc9e76a496187eff2) {
         return 0L;
      }
   }

   private void onCancel() {
      this.structure.setMirror(this.initialMirror);
      this.structure.setRotation(this.initialRotation);
      this.structure.setMode(this.initialMode);
      this.structure.setIgnoreEntities(this.initialEntityIgnoring);
      this.structure.setShowAir(this.initialShowAir);
      this.structure.setShowBoundingBox(this.initialShowBoundingBox);
      this.minecraft.setScreen(null);
   }

   @Override
   public void render(GuiGraphics arg0_m4463372d302c6037, int arg1_m4463372d302c6037, int arg2_m4463372d302c6037, float arg3_m4463372d302c6037) {
      super.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
      StructureMode local5_1_m4463372d302c6037 = this.structure.getMode();
      arg0_m4463372d302c6037.drawCenteredString(this.font, this.title, this.width / 2, 10, 16777215);
      if (local5_1_m4463372d302c6037 != StructureMode.DATA) {
         arg0_m4463372d302c6037.drawString(this.font, NAME_LABEL, this.width / 2 - 153, 30, 10526880);
         this.nameEdit.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
      }

      if (local5_1_m4463372d302c6037 == StructureMode.LOAD || local5_1_m4463372d302c6037 == StructureMode.SAVE) {
         arg0_m4463372d302c6037.drawString(this.font, POSITION_LABEL, this.width / 2 - 153, 70, 10526880);
         this.posXEdit.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
         this.posYEdit.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
         this.posZEdit.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
         arg0_m4463372d302c6037.drawString(this.font, INCLUDE_ENTITIES_LABEL, this.width / 2 + 154 - this.font.width(INCLUDE_ENTITIES_LABEL), 150, 10526880);
      }

      if (local5_1_m4463372d302c6037 == StructureMode.SAVE) {
         arg0_m4463372d302c6037.drawString(this.font, SIZE_LABEL, this.width / 2 - 153, 110, 10526880);
         this.sizeXEdit.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
         this.sizeYEdit.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
         this.sizeZEdit.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
         arg0_m4463372d302c6037.drawString(this.font, DETECT_SIZE_LABEL, this.width / 2 + 154 - this.font.width(DETECT_SIZE_LABEL), 110, 10526880);
         arg0_m4463372d302c6037.drawString(this.font, SHOW_AIR_LABEL, this.width / 2 + 154 - this.font.width(SHOW_AIR_LABEL), 70, 10526880);
      }

      if (local5_1_m4463372d302c6037 == StructureMode.LOAD) {
         arg0_m4463372d302c6037.drawString(this.font, INTEGRITY_LABEL, this.width / 2 - 153, 110, 10526880);
         this.integrityEdit.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
         this.seedEdit.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
         arg0_m4463372d302c6037.drawString(this.font, SHOW_BOUNDING_BOX_LABEL, this.width / 2 + 154 - this.font.width(SHOW_BOUNDING_BOX_LABEL), 70, 10526880);
      }

      if (local5_1_m4463372d302c6037 == StructureMode.DATA) {
         arg0_m4463372d302c6037.drawString(this.font, CUSTOM_DATA_LABEL, this.width / 2 - 153, 110, 10526880);
         this.dataEdit.render(arg0_m4463372d302c6037, arg1_m4463372d302c6037, arg2_m4463372d302c6037, arg3_m4463372d302c6037);
      }

      arg0_m4463372d302c6037.drawString(this.font, local5_1_m4463372d302c6037.getDisplayName(), this.width / 2 - 153, 174, 10526880);
   }

   public StructureBlockEditScreen(StructureBlockEntity arg0_mae308de73a68600e) {
      super(Component.translatable(Blocks.STRUCTURE_BLOCK.getDescriptionId()));
      this.structure = arg0_mae308de73a68600e;
      this.decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT));
   }

   @Override
   protected void init() {
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, arg0_m1bd3c3eafd1be520 -> this.onDone()).bounds(this.width / 2 - 4 - 150, 210, 150, 20).build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_m0679fe178e7b35e6 -> this.onCancel()).bounds(this.width / 2 + 4, 210, 150, 20).build()
      );
      this.initialMirror = this.structure.getMirror();
      this.initialRotation = this.structure.getRotation();
      this.initialMode = this.structure.getMode();
      this.initialEntityIgnoring = this.structure.isIgnoreEntities();
      this.initialShowAir = this.structure.getShowAir();
      this.initialShowBoundingBox = this.structure.getShowBoundingBox();
      this.saveButton = this.addRenderableWidget(Button.builder(Component.translatable("structure_block.button.save"), arg0_m5f104834fe4a0db6 -> {
         if (this.structure.getMode() == StructureMode.SAVE) {
            this.sendToServer(StructureBlockEntity.UpdateType.SAVE_AREA);
            this.minecraft.setScreen(null);
         }
      }).bounds(this.width / 2 + 4 + 100, 185, 50, 20).build());
      this.loadButton = this.addRenderableWidget(Button.builder(Component.translatable("structure_block.button.load"), arg0_mf20f9802e63f07f2 -> {
         if (this.structure.getMode() == StructureMode.LOAD) {
            this.sendToServer(StructureBlockEntity.UpdateType.LOAD_AREA);
            this.minecraft.setScreen(null);
         }
      }).bounds(this.width / 2 + 4 + 100, 185, 50, 20).build());
      this.addRenderableWidget(
         CycleButton.<StructureMode>builder(
               arg0_md58b0ded6a737c29 -> Component.translatable("structure_block.mode." + arg0_md58b0ded6a737c29.getSerializedName())
            )
            .withValues(DEFAULT_MODES, ALL_MODES)
            .displayOnlyValue()
            .withInitialValue(this.initialMode)
            .create(this.width / 2 - 4 - 150, 185, 50, 20, Component.literal("MODE"), (arg0_mcc48f330dd3f1a7d, arg1_mcc48f330dd3f1a7d) -> {
               this.structure.setMode(arg1_mcc48f330dd3f1a7d);
               this.updateMode(arg1_mcc48f330dd3f1a7d);
            })
      );
      this.detectButton = this.addRenderableWidget(Button.builder(Component.translatable("structure_block.button.detect_size"), arg0_mfd6fa4a4e86aafb9 -> {
         if (this.structure.getMode() == StructureMode.SAVE) {
            this.sendToServer(StructureBlockEntity.UpdateType.SCAN_AREA);
            this.minecraft.setScreen(null);
         }
      }).bounds(this.width / 2 + 4 + 100, 120, 50, 20).build());
      this.includeEntitiesButton = this.addRenderableWidget(
         CycleButton.onOffBuilder(!this.structure.isIgnoreEntities())
            .displayOnlyValue()
            .create(
               this.width / 2 + 4 + 100,
               160,
               50,
               20,
               INCLUDE_ENTITIES_LABEL,
               (arg0_maa0caaff374d1b02, arg1_maa0caaff374d1b02) -> this.structure.setIgnoreEntities(!arg1_maa0caaff374d1b02)
            )
      );
      this.mirrorButton = this.addRenderableWidget(
         CycleButton.builder(Mirror::symbol)
            .withValues(Mirror.values())
            .displayOnlyValue()
            .withInitialValue(this.initialMirror)
            .create(
               this.width / 2 - 20,
               185,
               40,
               20,
               Component.literal("MIRROR"),
               (arg0_mf79e80db97aba372, arg1_mf79e80db97aba372) -> this.structure.setMirror(arg1_mf79e80db97aba372)
            )
      );
      this.toggleAirButton = this.addRenderableWidget(
         CycleButton.onOffBuilder(this.structure.getShowAir())
            .displayOnlyValue()
            .create(
               this.width / 2 + 4 + 100,
               80,
               50,
               20,
               SHOW_AIR_LABEL,
               (arg0_m3947d786c1e77cdd, arg1_m3947d786c1e77cdd) -> this.structure.setShowAir(arg1_m3947d786c1e77cdd)
            )
      );
      this.toggleBoundingBox = this.addRenderableWidget(
         CycleButton.onOffBuilder(this.structure.getShowBoundingBox())
            .displayOnlyValue()
            .create(
               this.width / 2 + 4 + 100,
               80,
               50,
               20,
               SHOW_BOUNDING_BOX_LABEL,
               (arg0_md882466c460d3154, arg1_md882466c460d3154) -> this.structure.setShowBoundingBox(arg1_md882466c460d3154)
            )
      );
      this.rot0Button = this.addRenderableWidget(Button.builder(Component.literal("0"), arg0_mcc211c3aa448a128 -> {
         this.structure.setRotation(Rotation.NONE);
         this.updateDirectionButtons();
      }).bounds(this.width / 2 - 1 - 40 - 1 - 40 - 20, 185, 40, 20).build());
      this.rot90Button = this.addRenderableWidget(Button.builder(Component.literal("90"), arg0_m301e60c84bf59553 -> {
         this.structure.setRotation(Rotation.CLOCKWISE_90);
         this.updateDirectionButtons();
      }).bounds(this.width / 2 - 1 - 40 - 20, 185, 40, 20).build());
      this.rot180Button = this.addRenderableWidget(Button.builder(Component.literal("180"), arg0_ma190ce19edb962fc -> {
         this.structure.setRotation(Rotation.CLOCKWISE_180);
         this.updateDirectionButtons();
      }).bounds(this.width / 2 + 1 + 20, 185, 40, 20).build());
      this.rot270Button = this.addRenderableWidget(Button.builder(Component.literal("270"), arg0_m0bf61aa6e46958dc -> {
         this.structure.setRotation(Rotation.COUNTERCLOCKWISE_90);
         this.updateDirectionButtons();
      }).bounds(this.width / 2 + 1 + 40 + 1 + 20, 185, 40, 20).build());
      this.nameEdit = new EditBox(this.font, this.width / 2 - 152, 40, 300, 20, Component.translatable("structure_block.structure_name")) {
         @Override
         public boolean charTyped(char arg0_m68fc658c703eb35f, int arg1_m68fc658c703eb35f) {
            return !StructureBlockEditScreen.this.isValidCharacterForName(this.getValue(), arg0_m68fc658c703eb35f, this.getCursorPosition())
               ? false
               : super.charTyped(arg0_m68fc658c703eb35f, arg1_m68fc658c703eb35f);
         }
      };
      this.nameEdit.setMaxLength(128);
      this.nameEdit.setValue(this.structure.getStructureName());
      this.addWidget(this.nameEdit);
      BlockPos local1_3_m03e4d4e46c533f2d = this.structure.getStructurePos();
      this.posXEdit = new EditBox(this.font, this.width / 2 - 152, 80, 80, 20, Component.translatable("structure_block.position.x"));
      this.posXEdit.setMaxLength(15);
      this.posXEdit.setValue(Integer.toString(local1_3_m03e4d4e46c533f2d.getX()));
      this.addWidget(this.posXEdit);
      this.posYEdit = new EditBox(this.font, this.width / 2 - 72, 80, 80, 20, Component.translatable("structure_block.position.y"));
      this.posYEdit.setMaxLength(15);
      this.posYEdit.setValue(Integer.toString(local1_3_m03e4d4e46c533f2d.getY()));
      this.addWidget(this.posYEdit);
      this.posZEdit = new EditBox(this.font, this.width / 2 + 8, 80, 80, 20, Component.translatable("structure_block.position.z"));
      this.posZEdit.setMaxLength(15);
      this.posZEdit.setValue(Integer.toString(local1_3_m03e4d4e46c533f2d.getZ()));
      this.addWidget(this.posZEdit);
      Vec3i local2_4_m03e4d4e46c533f2d = this.structure.getStructureSize();
      this.sizeXEdit = new EditBox(this.font, this.width / 2 - 152, 120, 80, 20, Component.translatable("structure_block.size.x"));
      this.sizeXEdit.setMaxLength(15);
      this.sizeXEdit.setValue(Integer.toString(local2_4_m03e4d4e46c533f2d.getX()));
      this.addWidget(this.sizeXEdit);
      this.sizeYEdit = new EditBox(this.font, this.width / 2 - 72, 120, 80, 20, Component.translatable("structure_block.size.y"));
      this.sizeYEdit.setMaxLength(15);
      this.sizeYEdit.setValue(Integer.toString(local2_4_m03e4d4e46c533f2d.getY()));
      this.addWidget(this.sizeYEdit);
      this.sizeZEdit = new EditBox(this.font, this.width / 2 + 8, 120, 80, 20, Component.translatable("structure_block.size.z"));
      this.sizeZEdit.setMaxLength(15);
      this.sizeZEdit.setValue(Integer.toString(local2_4_m03e4d4e46c533f2d.getZ()));
      this.addWidget(this.sizeZEdit);
      this.integrityEdit = new EditBox(this.font, this.width / 2 - 152, 120, 80, 20, Component.translatable("structure_block.integrity.integrity"));
      this.integrityEdit.setMaxLength(15);
      this.integrityEdit.setValue(this.decimalFormat.format(this.structure.getIntegrity()));
      this.addWidget(this.integrityEdit);
      this.seedEdit = new EditBox(this.font, this.width / 2 - 72, 120, 80, 20, Component.translatable("structure_block.integrity.seed"));
      this.seedEdit.setMaxLength(31);
      this.seedEdit.setValue(Long.toString(this.structure.getSeed()));
      this.addWidget(this.seedEdit);
      this.dataEdit = new EditBox(this.font, this.width / 2 - 152, 120, 240, 20, Component.translatable("structure_block.custom_data"));
      this.dataEdit.setMaxLength(128);
      this.dataEdit.setValue(this.structure.getMetaData());
      this.addWidget(this.dataEdit);
      this.updateDirectionButtons();
      this.updateMode(this.initialMode);
   }

   @Override
   public boolean keyPressed(int arg0_m666fad9d2e618ee9, int arg1_m666fad9d2e618ee9, int arg2_m666fad9d2e618ee9) {
      if (super.keyPressed(arg0_m666fad9d2e618ee9, arg1_m666fad9d2e618ee9, arg2_m666fad9d2e618ee9)) {
         return true;
      }

      if (arg0_m666fad9d2e618ee9 != 257 && arg0_m666fad9d2e618ee9 != 335) {
         return false;
      }

      this.onDone();
      return true;
   }

   private int parseCoordinate(String arg0_m882ee623234f9ce7) {
      try {
         return Integer.parseInt(arg0_m882ee623234f9ce7);
      } catch (NumberFormatException local2_3_m882ee623234f9ce7) {
         return 0;
      }
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m454f31f6c9d77e84, int arg1_m454f31f6c9d77e84, int arg2_m454f31f6c9d77e84, float arg3_m454f31f6c9d77e84) {
      this.renderTransparentBackground(arg0_m454f31f6c9d77e84);
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.nameEdit);
   }

   private void updateMode(StructureMode arg0_m697fe9b55149a9c9) {
      this.nameEdit.setVisible(false);
      this.posXEdit.setVisible(false);
      this.posYEdit.setVisible(false);
      this.posZEdit.setVisible(false);
      this.sizeXEdit.setVisible(false);
      this.sizeYEdit.setVisible(false);
      this.sizeZEdit.setVisible(false);
      this.integrityEdit.setVisible(false);
      this.seedEdit.setVisible(false);
      this.dataEdit.setVisible(false);
      this.saveButton.visible = false;
      this.loadButton.visible = false;
      this.detectButton.visible = false;
      this.includeEntitiesButton.visible = false;
      this.mirrorButton.visible = false;
      this.rot0Button.visible = false;
      this.rot90Button.visible = false;
      this.rot180Button.visible = false;
      this.rot270Button.visible = false;
      this.toggleAirButton.visible = false;
      this.toggleBoundingBox.visible = false;
      switch (arg0_m697fe9b55149a9c9) {
         case SAVE:
            this.nameEdit.setVisible(true);
            this.posXEdit.setVisible(true);
            this.posYEdit.setVisible(true);
            this.posZEdit.setVisible(true);
            this.sizeXEdit.setVisible(true);
            this.sizeYEdit.setVisible(true);
            this.sizeZEdit.setVisible(true);
            this.saveButton.visible = true;
            this.detectButton.visible = true;
            this.includeEntitiesButton.visible = true;
            this.toggleAirButton.visible = true;
            break;
         case LOAD:
            this.nameEdit.setVisible(true);
            this.posXEdit.setVisible(true);
            this.posYEdit.setVisible(true);
            this.posZEdit.setVisible(true);
            this.integrityEdit.setVisible(true);
            this.seedEdit.setVisible(true);
            this.loadButton.visible = true;
            this.includeEntitiesButton.visible = true;
            this.mirrorButton.visible = true;
            this.rot0Button.visible = true;
            this.rot90Button.visible = true;
            this.rot180Button.visible = true;
            this.rot270Button.visible = true;
            this.toggleBoundingBox.visible = true;
            this.updateDirectionButtons();
            break;
         case CORNER:
            this.nameEdit.setVisible(true);
            break;
         case DATA:
            this.dataEdit.setVisible(true);
      }
   }

   private void onDone() {
      if (this.sendToServer(StructureBlockEntity.UpdateType.UPDATE_DATA)) {
         this.minecraft.setScreen(null);
      }
   }
}
