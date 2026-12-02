package net.minecraft.world.level;

import java.text.SimpleDateFormat;
import java.util.Date;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public abstract class BaseCommandBlock implements CommandSource {
   private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss");
   private static final Component DEFAULT_NAME = Component.literal("@");
   private long lastExecution = -1L;
   private boolean updateLastExecution = true;
   private int successCount;
   private boolean trackOutput = true;
   @Nullable
   private Component lastOutput;
   private String command = "";
   @Nullable
   private Component customName;

   @Override
   public void sendSystemMessage(Component arg0_m7515b76f988781e9) {
      if (this.trackOutput) {
         this.lastOutput = Component.literal("[" + TIME_FORMAT.format(new Date()) + "] ").append(arg0_m7515b76f988781e9);
         this.onUpdated();
      }
   }

   @Nullable
   public Component getCustomName() {
      return this.customName;
   }

   public abstract CommandSourceStack createCommandSourceStack();

   public CompoundTag save(CompoundTag arg0_m2678b01c5a6bdb52, HolderLookup.Provider arg1_m2678b01c5a6bdb52) {
      arg0_m2678b01c5a6bdb52.putString("Command", this.command);
      arg0_m2678b01c5a6bdb52.putInt("SuccessCount", this.successCount);
      if (this.customName != null) {
         arg0_m2678b01c5a6bdb52.putString("CustomName", Component.Serializer.toJson(this.customName, arg1_m2678b01c5a6bdb52));
      }

      arg0_m2678b01c5a6bdb52.putBoolean("TrackOutput", this.trackOutput);
      if (this.lastOutput != null && this.trackOutput) {
         arg0_m2678b01c5a6bdb52.putString("LastOutput", Component.Serializer.toJson(this.lastOutput, arg1_m2678b01c5a6bdb52));
      }

      arg0_m2678b01c5a6bdb52.putBoolean("UpdateLastExecution", this.updateLastExecution);
      if (this.updateLastExecution && this.lastExecution > 0L) {
         arg0_m2678b01c5a6bdb52.putLong("LastExecution", this.lastExecution);
      }

      return arg0_m2678b01c5a6bdb52;
   }

   public abstract void onUpdated();

   @Override
   public boolean acceptsFailure() {
      return this.trackOutput;
   }

   public void setSuccessCount(int arg0_m6a39995796a1262a) {
      this.successCount = arg0_m6a39995796a1262a;
   }

   public boolean isTrackOutput() {
      return this.trackOutput;
   }

   public abstract ServerLevel getLevel();

   public String getCommand() {
      return this.command;
   }

   public void setTrackOutput(boolean arg0_mac100ef7148c8e48) {
      this.trackOutput = arg0_mac100ef7148c8e48;
   }

   public boolean performCommand(Level arg0_m2a330f5ade5ddc97) {
      if (arg0_m2a330f5ade5ddc97.isClientSide || arg0_m2a330f5ade5ddc97.getGameTime() == this.lastExecution) {
         return false;
      }

      if ("Searge".equalsIgnoreCase(this.command)) {
         this.lastOutput = Component.literal("#itzlipofutzli");
         this.successCount = 1;
         return true;
      }

      this.successCount = 0;
      MinecraftServer local2_4_m2a330f5ade5ddc97 = this.getLevel().getServer();
      if (local2_4_m2a330f5ade5ddc97.isCommandBlockEnabled() && !StringUtil.isNullOrEmpty(this.command)) {
         try {
            this.lastOutput = null;
            CommandSourceStack local3_6_m2a330f5ade5ddc97 = this.createCommandSourceStack().withCallback((arg0_mc2c49110d0768d90, arg1_mc2c49110d0768d90) -> {
               if (arg0_mc2c49110d0768d90) {
                  this.successCount++;
               }
            });
            local2_4_m2a330f5ade5ddc97.getCommands().performPrefixedCommand(local3_6_m2a330f5ade5ddc97, this.command);
         } catch (Throwable local3_9_m2a330f5ade5ddc97) {
            CrashReport local4_10_m2a330f5ade5ddc97 = CrashReport.forThrowable(local3_9_m2a330f5ade5ddc97, "Executing command block");
            CrashReportCategory local5_11_m2a330f5ade5ddc97 = local4_10_m2a330f5ade5ddc97.addCategory("Command to be executed");
            local5_11_m2a330f5ade5ddc97.setDetail("Command", this::getCommand);
            local5_11_m2a330f5ade5ddc97.setDetail("Name", () -> this.getName().getString());
            throw new ReportedException(local4_10_m2a330f5ade5ddc97);
         }
      }

      if (this.updateLastExecution) {
         this.lastExecution = arg0_m2a330f5ade5ddc97.getGameTime();
      } else {
         this.lastExecution = -1L;
      }

      return true;
   }

   @Override
   public boolean acceptsSuccess() {
      return this.getLevel().getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK) && this.trackOutput;
   }

   public void setLastOutput(@Nullable Component arg0_m9259ad900d79adbe) {
      this.lastOutput = arg0_m9259ad900d79adbe;
   }

   public int getSuccessCount() {
      return this.successCount;
   }

   public InteractionResult usedBy(Player arg0_m7f90d43b29fd22af) {
      if (!arg0_m7f90d43b29fd22af.canUseGameMasterBlocks()) {
         return InteractionResult.PASS;
      }

      if (arg0_m7f90d43b29fd22af.getCommandSenderWorld().isClientSide) {
         arg0_m7f90d43b29fd22af.openMinecartCommandBlock(this);
      }

      return InteractionResult.SUCCESS;
   }

   public void setCommand(String arg0_m5d0bc7f79d0e78b8) {
      this.command = arg0_m5d0bc7f79d0e78b8;
      this.successCount = 0;
   }

   public Component getName() {
      return this.customName != null ? this.customName : DEFAULT_NAME;
   }

   public abstract boolean isValid();

   public void setCustomName(@Nullable Component arg0_m33a7ba09e71cfc9e) {
      this.customName = arg0_m33a7ba09e71cfc9e;
   }

   public Component getLastOutput() {
      return this.lastOutput == null ? CommonComponents.EMPTY : this.lastOutput;
   }

   public abstract Vec3 getPosition();

   @Override
   public boolean shouldInformAdmins() {
      return this.getLevel().getGameRules().getBoolean(GameRules.RULE_COMMANDBLOCKOUTPUT);
   }

   public void load(CompoundTag arg0_ma3fb6badc3dea8d0, HolderLookup.Provider arg1_ma3fb6badc3dea8d0) {
      this.command = arg0_ma3fb6badc3dea8d0.getString("Command");
      this.successCount = arg0_ma3fb6badc3dea8d0.getInt("SuccessCount");
      if (arg0_ma3fb6badc3dea8d0.contains("CustomName", 8)) {
         this.setCustomName(BlockEntity.parseCustomNameSafe(arg0_ma3fb6badc3dea8d0.getString("CustomName"), arg1_ma3fb6badc3dea8d0));
      } else {
         this.setCustomName(null);
      }

      if (arg0_ma3fb6badc3dea8d0.contains("TrackOutput", 1)) {
         this.trackOutput = arg0_ma3fb6badc3dea8d0.getBoolean("TrackOutput");
      }

      if (arg0_ma3fb6badc3dea8d0.contains("LastOutput", 8) && this.trackOutput) {
         try {
            this.lastOutput = Component.Serializer.fromJson(arg0_ma3fb6badc3dea8d0.getString("LastOutput"), arg1_ma3fb6badc3dea8d0);
         } catch (Throwable local3_7_ma3fb6badc3dea8d0) {
            this.lastOutput = Component.literal(local3_7_ma3fb6badc3dea8d0.getMessage());
         }
      } else {
         this.lastOutput = null;
      }

      if (arg0_ma3fb6badc3dea8d0.contains("UpdateLastExecution")) {
         this.updateLastExecution = arg0_ma3fb6badc3dea8d0.getBoolean("UpdateLastExecution");
      }

      if (this.updateLastExecution && arg0_ma3fb6badc3dea8d0.contains("LastExecution")) {
         this.lastExecution = arg0_ma3fb6badc3dea8d0.getLong("LastExecution");
      } else {
         this.lastExecution = -1L;
      }
   }
}
