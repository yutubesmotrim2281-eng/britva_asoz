package baritone.command.defaults;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.pathing.goals.Goal;
import baritone.api.process.ICustomGoalProcess;
import baritone.api.process.IElytraProcess;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;

public class ElytraCommand extends Command {
   private static final long OLD_2B2T_SEED = -4100785268875389365L;
   private static final long NEW_2B2T_SEED = 146008555100680L;

   public ElytraCommand(IBaritone arg0_m03a2575213b4774d) {
      super(arg0_m03a2575213b4774d, "elytra");
   }

   @Override
   public Stream<String> tabComplete(String arg0_m1b021e0664fc3314, IArgConsumer arg1_m1b021e0664fc3314) throws CommandException {
      TabCompleteHelper local3_1_m1b021e0664fc3314 = new TabCompleteHelper();
      if (arg1_m1b021e0664fc3314.hasExactlyOne()) {
         local3_1_m1b021e0664fc3314.append("reset", "repack", "supported");
      }

      return local3_1_m1b021e0664fc3314.filterPrefix(arg1_m1b021e0664fc3314.getString()).stream();
   }

   private boolean detectOn2b2t() {
      ServerData local1_1_m8c3ccc2dcf3d87eb = this.ctx.minecraft().getCurrentServer();
      return local1_1_m8c3ccc2dcf3d87eb != null && local1_1_m8c3ccc2dcf3d87eb.ip.toLowerCase().contains("2b2t.org");
   }

   @Override
   public void execute(String arg0_mef341d0e301f52b5, IArgConsumer arg1_mef341d0e301f52b5) throws CommandException {
      ICustomGoalProcess local3_1_mef341d0e301f52b5 = this.baritone.getCustomGoalProcess();
      IElytraProcess local4_2_mef341d0e301f52b5 = this.baritone.getElytraProcess();
      if (arg1_mef341d0e301f52b5.hasExactlyOne() && arg1_mef341d0e301f52b5.peekString().equals("supported")) {
         this.logDirect(local4_2_mef341d0e301f52b5.isLoaded() ? "yes" : unsupportedSystemMessage());
      } else {
         if (!local4_2_mef341d0e301f52b5.isLoaded()) {
            throw new CommandInvalidStateException(unsupportedSystemMessage());
         }

         if (!arg1_mef341d0e301f52b5.hasAny()) {
            if (Baritone.settings().elytraTermsAccepted.value) {
               if (this.detectOn2b2t()) {
                  this.warn2b2t();
               }
            } else {
               this.gatekeep();
            }

            Goal local5_9_mef341d0e301f52b5 = local3_1_mef341d0e301f52b5.mostRecentGoal();
            if (local5_9_mef341d0e301f52b5 == null) {
               throw new CommandInvalidStateException("No goal has been set");
            }

            if (this.ctx.world().dimension() != Level.NETHER) {
               throw new CommandInvalidStateException("Only works in the nether");
            }

            try {
               local4_2_mef341d0e301f52b5.pathTo(local5_9_mef341d0e301f52b5);
            } catch (IllegalArgumentException local6_14_mef341d0e301f52b5) {
               throw new CommandInvalidStateException(local6_14_mef341d0e301f52b5.getMessage());
            }
         } else {
            String local5_17_mef341d0e301f52b5 = arg1_mef341d0e301f52b5.getString();
            switch (local5_17_mef341d0e301f52b5) {
               case "reset":
                  local4_2_mef341d0e301f52b5.resetState();
                  this.logDirect("Reset state but still flying to same goal");
                  break;
               case "repack":
                  local4_2_mef341d0e301f52b5.repackChunks();
                  this.logDirect("Queued all loaded chunks for repacking");
                  break;
               default:
                  throw new CommandInvalidStateException("Invalid action");
            }
         }
      }
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The elytra command tells baritone to, in the nether, automatically fly to the current goal.",
         "",
         "Usage:",
         "> elytra - fly to the current goal",
         "> elytra reset - Resets the state of the process, but will try to keep flying to the same goal.",
         "> elytra repack - Queues all of the chunks in render distance to be given to the native library.",
         "> elytra supported - Tells you if baritone ships a native library that is compatible with your PC."
      );
   }

   private static String unsupportedSystemMessage() {
      String local0_0_m4bac281e7257eb34 = System.getProperty("os.arch");
      String local1_1_m4bac281e7257eb34 = System.getProperty("os.name");
      return String.format(
         "Failed loading native library. Your CPU is %s and your operating system is %s. Supported architectures are 64 bit x86, and 64 bit ARM. Supported operating systems are Windows, Linux, and Mac",
         local0_0_m4bac281e7257eb34,
         local1_1_m4bac281e7257eb34
      );
   }

   @Override
   public String getShortDesc() {
      return "elytra time";
   }

   private Component suggest2b2tSeeds() {
      MutableComponent local1_1_m10314af2d2742360 = Component.literal("");
      local1_1_m10314af2d2742360.append(
         "Within a few hundred blocks of spawn/axis/highways/etc, the terrain is too fragmented to be predictable. Baritone Elytra will still work, just with backtracking. "
      );
      local1_1_m10314af2d2742360.append("However, once you get more than a few thousand blocks out, you should try ");
      MutableComponent local2_2_m10314af2d2742360 = Component.literal("the older seed (click here)");
      local2_2_m10314af2d2742360.setStyle(
         local2_2_m10314af2d2742360.getStyle()
            .withUnderlined(true)
            .withBold(true)
            .withHoverEvent(
               new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(Baritone.settings().prefix.value + "set elytraNetherSeed -4100785268875389365"))
            )
            .withClickEvent(
               new ClickEvent(ClickEvent.Action.RUN_COMMAND, IBaritoneChatControl.FORCE_COMMAND_PREFIX + "set elytraNetherSeed -4100785268875389365")
            )
      );
      local1_1_m10314af2d2742360.append(local2_2_m10314af2d2742360);
      local1_1_m10314af2d2742360.append(". Once you're further out into newer terrain generation (this includes everything up through 1.12), you should try ");
      MutableComponent local3_3_m10314af2d2742360 = Component.literal("the newer seed (click here)");
      local3_3_m10314af2d2742360.setStyle(
         local3_3_m10314af2d2742360.getStyle()
            .withUnderlined(true)
            .withBold(true)
            .withHoverEvent(
               new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(Baritone.settings().prefix.value + "set elytraNetherSeed 146008555100680"))
            )
            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, IBaritoneChatControl.FORCE_COMMAND_PREFIX + "set elytraNetherSeed 146008555100680"))
      );
      local1_1_m10314af2d2742360.append(local3_3_m10314af2d2742360);
      local1_1_m10314af2d2742360.append(
         ". Once you get into 1.19 terrain, the terrain becomes unpredictable again, due to custom non-vanilla generation, and you should set #elytraPredictTerrain to false. "
      );
      return local1_1_m10314af2d2742360;
   }

   private void gatekeep() {
      MutableComponent local1_1_m7e0dfe7fbafd5a48 = Component.literal("");
      local1_1_m7e0dfe7fbafd5a48.append("To disable this message, enable the setting elytraTermsAccepted\n");
      local1_1_m7e0dfe7fbafd5a48.append(
         "Baritone Elytra is an experimental feature. It is only intended for long distance travel in the Nether using fireworks for vanilla boost. It will not work with any other mods (\"hacks\") for non-vanilla boost. "
      );
      MutableComponent local2_2_m7e0dfe7fbafd5a48 = Component.literal(
         "If you want Baritone to attempt to take off from the ground for you, you can enable the elytraAutoJump setting (not advisable on laggy servers!). "
      );
      local2_2_m7e0dfe7fbafd5a48.setStyle(
         local2_2_m7e0dfe7fbafd5a48.getStyle()
            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(Baritone.settings().prefix.value + "set elytraAutoJump true")))
      );
      local1_1_m7e0dfe7fbafd5a48.append(local2_2_m7e0dfe7fbafd5a48);
      MutableComponent local3_3_m7e0dfe7fbafd5a48 = Component.literal(
         "If you want Baritone to go slower, enable the elytraConserveFireworks setting and/or decrease the elytraFireworkSpeed setting. "
      );
      local3_3_m7e0dfe7fbafd5a48.setStyle(
         local3_3_m7e0dfe7fbafd5a48.getStyle()
            .withHoverEvent(
               new HoverEvent(
                  HoverEvent.Action.SHOW_TEXT,
                  Component.literal(
                     Baritone.settings().prefix.value
                        + "set elytraConserveFireworks true\n"
                        + Baritone.settings().prefix.value
                        + "set elytraFireworkSpeed 0.6\n(the 0.6 number is just an example, tweak to your liking)"
                  )
               )
            )
      );
      local1_1_m7e0dfe7fbafd5a48.append(local3_3_m7e0dfe7fbafd5a48);
      MutableComponent local4_4_m7e0dfe7fbafd5a48 = Component.literal("Baritone Elytra ");
      MutableComponent local5_5_m7e0dfe7fbafd5a48 = Component.literal("wants to know the seed");
      local5_5_m7e0dfe7fbafd5a48.setStyle(local5_5_m7e0dfe7fbafd5a48.getStyle().withColor(ChatFormatting.RED).withUnderlined(true).withBold(true));
      local4_4_m7e0dfe7fbafd5a48.append(local5_5_m7e0dfe7fbafd5a48);
      local4_4_m7e0dfe7fbafd5a48.append(
         " of the world you are in. If it doesn't have the correct seed, it will frequently backtrack. It uses the seed to generate terrain far beyond what you can see, since terrain obstacles in the Nether can be much larger than your render distance. "
      );
      local1_1_m7e0dfe7fbafd5a48.append(local4_4_m7e0dfe7fbafd5a48);
      local1_1_m7e0dfe7fbafd5a48.append("\n");
      if (this.detectOn2b2t()) {
         MutableComponent local6_6_m7e0dfe7fbafd5a48 = Component.literal("It looks like you're on 2b2t. ");
         local6_6_m7e0dfe7fbafd5a48.append(this.suggest2b2tSeeds());
         if (!Baritone.settings().elytraPredictTerrain.value) {
            local6_6_m7e0dfe7fbafd5a48.append(Baritone.settings().prefix.value + "elytraPredictTerrain is currently disabled. ");
         } else if (Baritone.settings().elytraNetherSeed.value == 146008555100680L) {
            local6_6_m7e0dfe7fbafd5a48.append("You are using the newer seed. ");
         } else if (Baritone.settings().elytraNetherSeed.value == -4100785268875389365L) {
            local6_6_m7e0dfe7fbafd5a48.append("You are using the older seed. ");
         } else {
            local6_6_m7e0dfe7fbafd5a48.append("Defaulting to the newer seed. ");
            Baritone.settings().elytraNetherSeed.value = 146008555100680L;
         }

         local1_1_m7e0dfe7fbafd5a48.append(local6_6_m7e0dfe7fbafd5a48);
      } else if (Baritone.settings().elytraNetherSeed.value == 146008555100680L) {
         MutableComponent local6_13_m7e0dfe7fbafd5a48 = Component.literal(
            "Baritone doesn't know the seed of your world. Set it with: " + Baritone.settings().prefix.value + "set elytraNetherSeed seedgoeshere\n"
         );
         local6_13_m7e0dfe7fbafd5a48.append("For the time being, elytraPredictTerrain is defaulting to false since the seed is unknown.");
         local1_1_m7e0dfe7fbafd5a48.append(local6_13_m7e0dfe7fbafd5a48);
         Baritone.settings().elytraPredictTerrain.value = false;
      } else if (Baritone.settings().elytraPredictTerrain.value) {
         MutableComponent local6_16_m7e0dfe7fbafd5a48 = Component.literal(
            "Baritone Elytra is predicting terrain assuming that "
               + Baritone.settings().elytraNetherSeed.value
               + " is the correct seed. Change that with "
               + Baritone.settings().prefix.value
               + "set elytraNetherSeed seedgoeshere, or disable it with "
               + Baritone.settings().prefix.value
               + "set elytraPredictTerrain false"
         );
         local1_1_m7e0dfe7fbafd5a48.append(local6_16_m7e0dfe7fbafd5a48);
      } else {
         MutableComponent local6_19_m7e0dfe7fbafd5a48 = Component.literal(
            "Baritone Elytra is not predicting terrain. If you don't know the seed, this is the correct thing to do. If you do know the seed, input it with "
               + Baritone.settings().prefix.value
               + "set elytraNetherSeed seedgoeshere, and then enable it with "
               + Baritone.settings().prefix.value
               + "set elytraPredictTerrain true"
         );
         local1_1_m7e0dfe7fbafd5a48.append(local6_19_m7e0dfe7fbafd5a48);
      }

      this.logDirect(local1_1_m7e0dfe7fbafd5a48);
   }

   private void warn2b2t() {
      if (Baritone.settings().elytraPredictTerrain.value) {
         long local1_1_m4c94c2cef0d044c3 = Baritone.settings().elytraNetherSeed.value;
         if (local1_1_m4c94c2cef0d044c3 != 146008555100680L && local1_1_m4c94c2cef0d044c3 != -4100785268875389365L) {
            this.logDirect(Component.literal("It looks like you're on 2b2t, but elytraNetherSeed is incorrect."));
            this.logDirect(this.suggest2b2tSeeds());
         }
      }
   }
}
