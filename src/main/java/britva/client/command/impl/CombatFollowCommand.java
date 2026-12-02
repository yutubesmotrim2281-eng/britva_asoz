package britva.client.command.impl;

import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import sg.CombatFollowRecorder;
import sg.CombatMovementModel;
import sg.CombatTrainingBot;

public final class CombatFollowCommand implements ClientCommand {
   private static final String COMMAND_NAME = "follow";
   private static final String DESCRIPTION = "запись боевого поведения игрока";
   private static final String USAGE = ".follow <ник> [ник2] | .follow stop | .follow check | .follow train";
   private static final String TRAIN_SUBCOMMAND = "train";
   private static final String TRAIN_SUBCOMMAND_RUSSIAN = "учи";
   private static final String TRAINING_MESSAGE = "follow: учу сеть движения, подожди...";
   private static final String TRAIN_THREAD_NAME = "MoveNet-Train";
   private static final String CHECK_SUBCOMMAND = "check";
   private static final String CHECK_SUBCOMMAND_RUSSIAN = "проверь";
   private static final String STOP_SUBCOMMAND = "stop";
   private static final String STOP_SUBCOMMAND_RUSSIAN = "стоп";
   private static final String WORLD_REQUIRED_MESSAGE = "Запись идёт только в мире";
   private static final String STOP_PREFIX = "stop";
   private static final String STOP_SUGGESTION = ".follow stop";
   private static final String CHECK_PREFIX = "check";
   private static final String CHECK_SUGGESTION = ".follow check";
   private static final String TRAIN_PREFIX = "train";
   private static final String TRAIN_SUGGESTION = ".follow train";
   private static final String WEIGHTS_SAVED_MESSAGE = "веса сохранены, боец подхватит их сразу";

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   @Override
   public String getUsage() {
      return USAGE;
   }

   @Override
   public void suggest(CommandContext context, List<String> suggestions) {
      if (!context.has(0) || !context.endsSpace()) {
         String prefix = context.has(0) ? context.arg(0).toLowerCase() : "";
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level != null) {
            for (Player player : minecraft.level.players()) {
               if (player != minecraft.player) {
                  String playerName = player.getGameProfile().getName();
                  if (playerName.toLowerCase().startsWith(prefix)) {
                     suggestions.add(".follow " + playerName);
                  }
               }
            }

            if (STOP_PREFIX.startsWith(prefix)) {
               suggestions.add(STOP_SUGGESTION);
            }

            if (CHECK_PREFIX.startsWith(prefix)) {
               suggestions.add(CHECK_SUGGESTION);
            }

            if (TRAIN_PREFIX.startsWith(prefix)) {
               suggestions.add(TRAIN_SUGGESTION);
            }
         }
      }
   }

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   @Override
   public void execute(CommandContext context) {
      if (!context.has(0)) {
         context.ok(
            sg.CombatFollowRecorder.isRecording()
               ? "follow: " + sg.CombatFollowRecorder.getTrackedPlayerNames() + ", кадров " + sg.CombatFollowRecorder.getRecordedFrames() + " — .follow stop чтобы остановить"
               : "follow: выключено. Использование: " + this.getUsage()
         );
      } else {
         String firstArgument = context.arg(0);
         if (firstArgument.equalsIgnoreCase(TRAIN_SUBCOMMAND) || firstArgument.equalsIgnoreCase(TRAIN_SUBCOMMAND_RUSSIAN)) {
            context.ok(TRAINING_MESSAGE);
            Thread trainingThread = new Thread(() -> {
               List<String> messages = new ArrayList<>();

               try {
                  sg.CombatMovementModel model = sg.CombatMovementModel.trainFromCsv(sg.CombatFollowRecorder.getRecordingFile(), messages);
                  if (model != null) {
                     model.saveModel(sg.CombatMovementModel.getModelFile());
                     sg.CombatTrainingBot.resetLearnedMovementModel();
                     messages.add(WEIGHTS_SAVED_MESSAGE);
                  }
               } catch (Exception trainingFailure) {
                  messages.add("ошибка обучения: " + trainingFailure);
               }

               for (String message : messages) {
                  String chatMessage = message;
                  Minecraft.getInstance().execute(() -> {
                     Minecraft minecraft = Minecraft.getInstance();
                     if (minecraft.gui != null) {
                        minecraft.gui.getChat().addMessage(Component.literal(chatMessage));
                     }
                  });
               }
            }, TRAIN_THREAD_NAME);
            trainingThread.setDaemon(true);
            trainingThread.start();
         } else if (firstArgument.equalsIgnoreCase(CHECK_SUBCOMMAND) || firstArgument.equalsIgnoreCase(CHECK_SUBCOMMAND_RUSSIAN)) {
            for (String checkMessage : sg.CombatFollowRecorder.summarizeRecording()) {
               context.ok(checkMessage);
            }
         } else if (!firstArgument.equalsIgnoreCase(STOP_SUBCOMMAND) && !firstArgument.equalsIgnoreCase(STOP_SUBCOMMAND_RUSSIAN)) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null && minecraft.player != null) {
               List<String> playerNames = new ArrayList<>();

               for (int argumentIndex = 0; context.has(argumentIndex); argumentIndex++) {
                  String playerName = context.arg(argumentIndex);
                  if (!playerName.isEmpty() && !playerNames.contains(playerName)) {
                     playerNames.add(playerName);
                  }
               }

               if (sg.CombatFollowRecorder.startRecording(playerNames.toArray(new String[0]))) {
                  context.ok("follow: пишу за " + sg.CombatFollowRecorder.getTrackedPlayerNames() + " → britva/follow_moves.csv (стой рядом с боем)");
               } else {
                  context.fail("follow: " + sg.CombatFollowRecorder.getStatus());
               }
            } else {
               context.fail(WORLD_REQUIRED_MESSAGE);
            }
         } else {
            int frameCount = sg.CombatFollowRecorder.getRecordedFrames();
            sg.CombatFollowRecorder.stopRecording();
            context.ok("follow: остановлено, кадров " + frameCount);
         }
      }
   }
}
