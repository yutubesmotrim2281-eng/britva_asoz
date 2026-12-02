package britva.client.command.impl;

import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import sg.MovementTraceRecorder;

public final class MovementTraceCommand implements ClientCommand {
   private static final String COMMAND_NAME = "mtrace";
   private static final String DESCRIPTION = "запись движения по тикам для стенда baritone";
   private static final String USAGE = ".mtrace <метка> [ник бота] | .mtrace stop";
   private static final String STOP_SUBCOMMAND = "stop";
   private static final String STOP_SUBCOMMAND_RUSSIAN = "стоп";
   private static final String WORLD_REQUIRED_MESSAGE = "Запись идёт только в мире";
   private static final String PRIMARY_PLAYER_LABEL = "экран";
   private static final String STOP_PREFIX = "stop";
   private static final String STOP_SUGGESTION = ".mtrace stop";
   private static final String BOT_FIELD_SUGGESTION = "bot_field";
   private static final String MANUAL_FIELD_SUGGESTION = "man_field";
   private static final String BOT_CORRIDOR_SUGGESTION = "bot_corridor";
   private static final String MANUAL_CORRIDOR_SUGGESTION = "man_corridor";

   @Override
   public boolean isAdminOnly() {
      return true;
   }

   @Override
   public void execute(CommandContext context) {
      if (!context.has(0)) {
         context.ok(
            sg.MovementTraceRecorder.isRecording()
               ? "mtrace: пишу за "
                  + sg.MovementTraceRecorder.getTrackedPlayerName()
                  + " в "
                  + sg.MovementTraceRecorder.getRecordingFile().getName()
                  + ", тиков "
                  + sg.MovementTraceRecorder.getRecordedFrames()
                  + " — .mtrace stop чтобы остановить"
               : "mtrace: выключено. Использование: " + this.getUsage()
         );
      } else {
         String label = context.arg(0);
         if (!label.equalsIgnoreCase(STOP_SUBCOMMAND) && !label.equalsIgnoreCase(STOP_SUBCOMMAND_RUSSIAN)) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null && minecraft.player != null) {
               LocalPlayer player = minecraft.player;
               String playerLabel = PRIMARY_PLAYER_LABEL;
               if (context.has(1)) {
                  BotSession session = BotSessionManager.getInstance().findSession(context.arg(1));
                  if (session == null || session.getPlayer() == null) {
                     context.fail("mtrace: бот " + context.arg(1) + " не найден или не в мире");
                     return;
                  }

                  player = session.getPlayer();
                  playerLabel = session.getNickname();
               }

               if (sg.MovementTraceRecorder.startRecording(label, player)) {
                  context.ok(
                     "mtrace: пишу за "
                        + playerLabel
                        + " → britva/"
                        + sg.MovementTraceRecorder.getRecordingFile().getName()
                        + " (tick,x,y,z,yaw,pitch,sprint,onGround,pathing)"
                  );
               } else {
                  context.fail("mtrace: " + sg.MovementTraceRecorder.getStatus());
               }
            } else {
               context.fail(WORLD_REQUIRED_MESSAGE);
            }
         } else {
            int tickCount = sg.MovementTraceRecorder.getRecordedFrames();
            String fileName = sg.MovementTraceRecorder.getRecordingFile() == null ? "" : sg.MovementTraceRecorder.getRecordingFile().getName();
            sg.MovementTraceRecorder.stopRecording();
            context.ok(
               "mtrace: остановлено, тиков "
                  + tickCount
                  + (fileName.isEmpty() ? "" : " → britva/" + fileName)
            );
         }
      }
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   @Override
   public String getUsage() {
      return USAGE;
   }

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   @Override
   public void suggest(CommandContext context, List<String> suggestions) {
      String prefix = context.has(0) ? context.arg(0).toLowerCase() : "";
      if (context.has(0) && context.endsSpace()) {
         for (BotSession session : BotSessionManager.getInstance().getSessions()) {
            suggestions.add(".mtrace " + context.arg(0) + " " + session.getNickname());
         }
      } else {
         if (STOP_PREFIX.startsWith(prefix)) {
            suggestions.add(STOP_SUGGESTION);
         }

         for (String label : new String[]{BOT_FIELD_SUGGESTION, MANUAL_FIELD_SUGGESTION, BOT_CORRIDOR_SUGGESTION, MANUAL_CORRIDOR_SUGGESTION}) {
            if (label.startsWith(prefix)) {
               suggestions.add(".mtrace " + label);
            }
         }
      }
   }
}
