package net.minecraft.world.level.block.entity;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.FilteredText;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class SignBlockEntity extends BlockEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_TEXT_LINE_WIDTH = 90;
   private static final int TEXT_LINE_HEIGHT = 10;
   @Nullable
   private UUID playerWhoMayEdit;
   private SignText frontText = this.createDefaultSignText();
   private SignText backText = this.createDefaultSignText();
   private boolean isWaxed;

   @Nullable
   public UUID getPlayerWhoMayEdit() {
      return this.playerWhoMayEdit;
   }

   public boolean executeClickCommandsIfPresent(
      Player arg0_m0ed60522f52a0114, Level arg1_m0ed60522f52a0114, BlockPos arg2_m0ed60522f52a0114, boolean arg3_m0ed60522f52a0114
   ) {
      boolean local5_1_m0ed60522f52a0114 = false;

      for (Component local9_3_m0ed60522f52a0114 : this.getText(arg3_m0ed60522f52a0114).getMessages(arg0_m0ed60522f52a0114.isTextFilteringEnabled())) {
         Style local10_4_m0ed60522f52a0114 = local9_3_m0ed60522f52a0114.getStyle();
         ClickEvent local11_5_m0ed60522f52a0114 = local10_4_m0ed60522f52a0114.getClickEvent();
         if (local11_5_m0ed60522f52a0114 != null && local11_5_m0ed60522f52a0114.getAction() == ClickEvent.Action.RUN_COMMAND) {
            arg0_m0ed60522f52a0114.getServer()
               .getCommands()
               .performPrefixedCommand(
                  createCommandSourceStack(arg0_m0ed60522f52a0114, arg1_m0ed60522f52a0114, arg2_m0ed60522f52a0114), local11_5_m0ed60522f52a0114.getValue()
               );
            local5_1_m0ed60522f52a0114 = true;
         }
      }

      return local5_1_m0ed60522f52a0114;
   }

   private void markUpdated() {
      this.setChanged();
      this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
   }

   public SignText getText(boolean arg0_md3649c548aa98b63) {
      return arg0_md3649c548aa98b63 ? this.frontText : this.backText;
   }

   public boolean setText(SignText arg0_m7c027beabfbef416, boolean arg1_m7c027beabfbef416) {
      return arg1_m7c027beabfbef416 ? this.setFrontText(arg0_m7c027beabfbef416) : this.setBackText(arg0_m7c027beabfbef416);
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m3ba4a0e3534fb6c6, HolderLookup.Provider arg1_m3ba4a0e3534fb6c6) {
      super.loadAdditional(arg0_m3ba4a0e3534fb6c6, arg1_m3ba4a0e3534fb6c6);
      DynamicOps<Tag> local3_1_m3ba4a0e3534fb6c6 = arg1_m3ba4a0e3534fb6c6.createSerializationContext(NbtOps.INSTANCE);
      if (arg0_m3ba4a0e3534fb6c6.contains("front_text")) {
         SignText.DIRECT_CODEC
            .parse(local3_1_m3ba4a0e3534fb6c6, arg0_m3ba4a0e3534fb6c6.getCompound("front_text"))
            .resultOrPartial(LOGGER::error)
            .ifPresent(arg0_m53255fb808b550d9 -> this.frontText = this.loadLines(arg0_m53255fb808b550d9));
      }

      if (arg0_m3ba4a0e3534fb6c6.contains("back_text")) {
         SignText.DIRECT_CODEC
            .parse(local3_1_m3ba4a0e3534fb6c6, arg0_m3ba4a0e3534fb6c6.getCompound("back_text"))
            .resultOrPartial(LOGGER::error)
            .ifPresent(arg0_m2f0ce2d68a0291ff -> this.backText = this.loadLines(arg0_m2f0ce2d68a0291ff));
      }

      this.isWaxed = arg0_m3ba4a0e3534fb6c6.getBoolean("is_waxed");
   }

   public void setAllowedPlayerEditor(@Nullable UUID arg0_ma7aa61a112c9f289) {
      this.playerWhoMayEdit = arg0_ma7aa61a112c9f289;
   }

   public SignBlockEntity(BlockEntityType arg0_m62943d241fe5ed35, BlockPos arg1_m62943d241fe5ed35, BlockState arg2_m62943d241fe5ed35) {
      super(arg0_m62943d241fe5ed35, arg1_m62943d241fe5ed35, arg2_m62943d241fe5ed35);
   }

   private SignText loadLines(SignText arg0_me4dd8414a7a1f8f4) {
      for (int local2_1_me4dd8414a7a1f8f4 = 0; local2_1_me4dd8414a7a1f8f4 < 4; local2_1_me4dd8414a7a1f8f4++) {
         Component local3_2_me4dd8414a7a1f8f4 = this.loadLine(arg0_me4dd8414a7a1f8f4.getMessage(local2_1_me4dd8414a7a1f8f4, false));
         Component local4_3_me4dd8414a7a1f8f4 = this.loadLine(arg0_me4dd8414a7a1f8f4.getMessage(local2_1_me4dd8414a7a1f8f4, true));
         arg0_me4dd8414a7a1f8f4 = arg0_me4dd8414a7a1f8f4.setMessage(local2_1_me4dd8414a7a1f8f4, local3_2_me4dd8414a7a1f8f4, local4_3_me4dd8414a7a1f8f4);
      }

      return arg0_me4dd8414a7a1f8f4;
   }

   private void clearInvalidPlayerWhoMayEdit(SignBlockEntity arg0_m0cd2fafa67bdc9cb, Level arg1_m0cd2fafa67bdc9cb, UUID arg2_m0cd2fafa67bdc9cb) {
      if (arg0_m0cd2fafa67bdc9cb.playerIsTooFarAwayToEdit(arg2_m0cd2fafa67bdc9cb)) {
         arg0_m0cd2fafa67bdc9cb.setAllowedPlayerEditor(null);
      }
   }

   public boolean setWaxed(boolean arg0_m75cca2fe2ba0f3a9) {
      if (this.isWaxed != arg0_m75cca2fe2ba0f3a9) {
         this.isWaxed = arg0_m75cca2fe2ba0f3a9;
         this.markUpdated();
         return true;
      } else {
         return false;
      }
   }

   private Component loadLine(Component arg0_ma066bc1cf0be00ea) {
      if (this.level instanceof ServerLevel local2_1_ma066bc1cf0be00ea) {
         try {
            return ComponentUtils.updateForEntity(
               createCommandSourceStack(null, local2_1_ma066bc1cf0be00ea, this.worldPosition), arg0_ma066bc1cf0be00ea, null, 0
            );
         } catch (CommandSyntaxException var4) {
         }
      }

      return arg0_ma066bc1cf0be00ea;
   }

   public boolean isFacingFrontText(Player arg0_m8dd207a744ae2709) {
      if (this.getBlockState().getBlock() instanceof SignBlock local2_1_m8dd207a744ae2709) {
         Vec3 local3_2_m8dd207a744ae2709 = local2_1_m8dd207a744ae2709.getSignHitboxCenterPosition(this.getBlockState());
         double local4_3_m8dd207a744ae2709 = arg0_m8dd207a744ae2709.getX() - (this.getBlockPos().getX() + local3_2_m8dd207a744ae2709.x);
         double local6_4_m8dd207a744ae2709 = arg0_m8dd207a744ae2709.getZ() - (this.getBlockPos().getZ() + local3_2_m8dd207a744ae2709.z);
         float local8_5_m8dd207a744ae2709 = local2_1_m8dd207a744ae2709.getYRotationDegrees(this.getBlockState());
         float local9_6_m8dd207a744ae2709 = (float)(Mth.atan2(local6_4_m8dd207a744ae2709, local4_3_m8dd207a744ae2709) * 180.0 / (float) Math.PI) - 90.0F;
         return Mth.degreesDifferenceAbs(local8_5_m8dd207a744ae2709, local9_6_m8dd207a744ae2709) <= 90.0F;
      } else {
         return false;
      }
   }

   public boolean updateText(UnaryOperator<SignText> arg0_m3d192ca6dfb544b0, boolean arg1_m3d192ca6dfb544b0) {
      SignText local3_1_m3d192ca6dfb544b0 = this.getText(arg1_m3d192ca6dfb544b0);
      return this.setText(arg0_m3d192ca6dfb544b0.apply(local3_1_m3d192ca6dfb544b0), arg1_m3d192ca6dfb544b0);
   }

   public int getMaxTextLineWidth() {
      return 90;
   }

   public int getTextLineHeight() {
      return 10;
   }

   public static void tick(
      Level arg0_mfbf11e8aececdf96, BlockPos arg1_mfbf11e8aececdf96, BlockState arg2_mfbf11e8aececdf96, SignBlockEntity arg3_mfbf11e8aececdf96
   ) {
      UUID local4_1_mfbf11e8aececdf96 = arg3_mfbf11e8aececdf96.getPlayerWhoMayEdit();
      if (local4_1_mfbf11e8aececdf96 != null) {
         arg3_mfbf11e8aececdf96.clearInvalidPlayerWhoMayEdit(arg3_mfbf11e8aececdf96, arg0_mfbf11e8aececdf96, local4_1_mfbf11e8aececdf96);
      }
   }

   public boolean canExecuteClickCommands(boolean arg0_m7a9ff1770e93a207, Player arg1_m7a9ff1770e93a207) {
      return this.isWaxed() && this.getText(arg0_m7a9ff1770e93a207).hasAnyClickCommands(arg1_m7a9ff1770e93a207);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_mb9fdc2fbaf732c5a) {
      return this.saveCustomOnly(arg0_mb9fdc2fbaf732c5a);
   }

   public SignText getBackText() {
      return this.backText;
   }

   public boolean playerIsTooFarAwayToEdit(UUID arg0_m65af98a2f8fea465) {
      Player local2_1_m65af98a2f8fea465 = this.level.getPlayerByUUID(arg0_m65af98a2f8fea465);
      return local2_1_m65af98a2f8fea465 == null || !local2_1_m65af98a2f8fea465.canInteractWithBlock(this.getBlockPos(), 4.0);
   }

   private boolean setBackText(SignText arg0_m78fb0758f8c099c5) {
      if (arg0_m78fb0758f8c099c5 != this.backText) {
         this.backText = arg0_m78fb0758f8c099c5;
         this.markUpdated();
         return true;
      } else {
         return false;
      }
   }

   protected SignText createDefaultSignText() {
      return new SignText();
   }

   public SoundEvent getSignInteractionFailedSoundEvent() {
      return SoundEvents.WAXED_SIGN_INTERACT_FAIL;
   }

   private static CommandSourceStack createCommandSourceStack(
      @Nullable Player arg0_m1d3573b59ac2fe85, Level arg1_m1d3573b59ac2fe85, BlockPos arg2_m1d3573b59ac2fe85
   ) {
      String local3_3_m1d3573b59ac2fe85 = arg0_m1d3573b59ac2fe85 == null ? "Sign" : arg0_m1d3573b59ac2fe85.getName().getString();
      Component local4_6_m1d3573b59ac2fe85 = arg0_m1d3573b59ac2fe85 == null ? Component.literal("Sign") : arg0_m1d3573b59ac2fe85.getDisplayName();
      return new CommandSourceStack(
         CommandSource.NULL,
         Vec3.atCenterOf(arg2_m1d3573b59ac2fe85),
         Vec2.ZERO,
         (ServerLevel)arg1_m1d3573b59ac2fe85,
         2,
         local3_3_m1d3573b59ac2fe85,
         local4_6_m1d3573b59ac2fe85,
         arg1_m1d3573b59ac2fe85.getServer(),
         arg0_m1d3573b59ac2fe85
      );
   }

   public boolean isWaxed() {
      return this.isWaxed;
   }

   public SignBlockEntity(BlockPos arg0_m6c8f84be39a106b8, BlockState arg1_m6c8f84be39a106b8) {
      this(BlockEntityType.SIGN, arg0_m6c8f84be39a106b8, arg1_m6c8f84be39a106b8);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_mc4e63e667f3eb650, HolderLookup.Provider arg1_mc4e63e667f3eb650) {
      super.saveAdditional(arg0_mc4e63e667f3eb650, arg1_mc4e63e667f3eb650);
      DynamicOps<Tag> local3_1_mc4e63e667f3eb650 = arg1_mc4e63e667f3eb650.createSerializationContext(NbtOps.INSTANCE);
      SignText.DIRECT_CODEC
         .encodeStart(local3_1_mc4e63e667f3eb650, this.frontText)
         .resultOrPartial(LOGGER::error)
         .ifPresent(arg1_m139ed4be9a26734c -> arg0_mc4e63e667f3eb650.put("front_text", arg1_m139ed4be9a26734c));
      SignText.DIRECT_CODEC
         .encodeStart(local3_1_mc4e63e667f3eb650, this.backText)
         .resultOrPartial(LOGGER::error)
         .ifPresent(arg1_m21a506be2f20c600 -> arg0_mc4e63e667f3eb650.put("back_text", arg1_m21a506be2f20c600));
      arg0_mc4e63e667f3eb650.putBoolean("is_waxed", this.isWaxed);
   }

   private SignText setMessages(Player arg0_m3dc477943ff0e3d8, List<FilteredText> arg1_m3dc477943ff0e3d8, SignText arg2_m3dc477943ff0e3d8) {
      for (int local4_1_m3dc477943ff0e3d8 = 0; local4_1_m3dc477943ff0e3d8 < arg1_m3dc477943ff0e3d8.size(); local4_1_m3dc477943ff0e3d8++) {
         FilteredText local5_2_m3dc477943ff0e3d8 = arg1_m3dc477943ff0e3d8.get(local4_1_m3dc477943ff0e3d8);
         Style local6_3_m3dc477943ff0e3d8 = arg2_m3dc477943ff0e3d8.getMessage(local4_1_m3dc477943ff0e3d8, arg0_m3dc477943ff0e3d8.isTextFilteringEnabled())
            .getStyle();
         if (arg0_m3dc477943ff0e3d8.isTextFilteringEnabled()) {
            arg2_m3dc477943ff0e3d8 = arg2_m3dc477943ff0e3d8.setMessage(
               local4_1_m3dc477943ff0e3d8, Component.literal(local5_2_m3dc477943ff0e3d8.filteredOrEmpty()).setStyle(local6_3_m3dc477943ff0e3d8)
            );
         } else {
            arg2_m3dc477943ff0e3d8 = arg2_m3dc477943ff0e3d8.setMessage(
               local4_1_m3dc477943ff0e3d8,
               Component.literal(local5_2_m3dc477943ff0e3d8.raw()).setStyle(local6_3_m3dc477943ff0e3d8),
               Component.literal(local5_2_m3dc477943ff0e3d8.filteredOrEmpty()).setStyle(local6_3_m3dc477943ff0e3d8)
            );
         }
      }

      return arg2_m3dc477943ff0e3d8;
   }

   public SignText getFrontText() {
      return this.frontText;
   }

   private boolean setFrontText(SignText arg0_m4f3c1e4501ce0fa2) {
      if (arg0_m4f3c1e4501ce0fa2 != this.frontText) {
         this.frontText = arg0_m4f3c1e4501ce0fa2;
         this.markUpdated();
         return true;
      } else {
         return false;
      }
   }

   public void updateSignText(Player arg0_m37b64c12f8e0d6ed, boolean arg1_m37b64c12f8e0d6ed, List<FilteredText> arg2_m37b64c12f8e0d6ed) {
      if (!this.isWaxed() && arg0_m37b64c12f8e0d6ed.getUUID().equals(this.getPlayerWhoMayEdit()) && this.level != null) {
         this.updateText(
            arg2_m5fcdd6ae06d169ae -> this.setMessages(arg0_m37b64c12f8e0d6ed, arg2_m37b64c12f8e0d6ed, arg2_m5fcdd6ae06d169ae), arg1_m37b64c12f8e0d6ed
         );
         this.setAllowedPlayerEditor(null);
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
      } else {
         LOGGER.warn("Player {} just tried to change non-editable sign", arg0_m37b64c12f8e0d6ed.getName().getString());
      }
   }
}
