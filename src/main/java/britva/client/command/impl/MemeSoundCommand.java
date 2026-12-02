package britva.client.command.impl;

import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.List;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineListener;
import javax.sound.sampled.LineEvent.Type;
import net.minecraft.client.Minecraft;
import sg.GeometryDashCoordinator;
import sg.SnowEffectController;
import sg.FpvDroneController;
import sg.DroneCoordinator;
import sg.NeuroBoostCoordinator;
import sg.AnimeAuraRenderer;
import sg.MemeCardRoulette;

public final class MemeSoundCommand implements ClientCommand {
   public static boolean sixSevenEnabled = false;
   public static boolean animeEnabled = false;
   public static boolean coldSequencePlaying = false;
   public static boolean coldEffectActive = false;
   public static boolean toplesEnabled = false;
   public static boolean cardRouletteActive = false;
   private static Clip activeClip = null;
   private static LineListener lineListener = null;
   private static int coldSequenceIndex = 0;
   private static float coldSequenceVolumePercent = MemeSoundCommand.INITIAL_COLD_VOLUME_PERCENT;
   private static String activeColdName = null;
   private static final String[] coldNames = new String[]{
      MemeSoundCommand.COLD_NAME_BUM,
      MemeSoundCommand.COLD_NAME_GRANDFATHER,
      MemeSoundCommand.COLD_NAME_GRANDMOTHER,
      MemeSoundCommand.COLD_NAME_TINA_KANDELAKI,
      MemeSoundCommand.COLD_NAME_HOLO_IRY_BANG,
      MemeSoundCommand.COLD_NAME_SANTA_CLAUS,
      MemeSoundCommand.COLD_NAME_INTRIGUES,
      MemeSoundCommand.COLD_NAME_DIRECTOR,
      MemeSoundCommand.COLD_NAME_COLOGNE,
      MemeSoundCommand.COLD_NAME_CHOLERA,
      MemeSoundCommand.COLD_NAME_KAYFARIK,
      MemeSoundCommand.COLD_NAME_EXPERIENCE
   };
   private static final String COMMAND_NAME = "meme";
   private static final String DESCRIPTION = "мемные звуки";
   private static final String USAGE = ".meme <sixseven|anime|fpi|cold|toples|test|neuro|geometryDash> ...";
   private static final String USAGE_MESSAGE = "Использование: .meme <sixseven|anime|fpi|cold|toples|test|neuro|geometryDash>";
   private static final String SIX_SEVEN_MODE = "sixseven";
   private static final String ANIME_MODE = "anime";
   private static final String DRONE_MODE = "fpi";
   private static final String DRONE_MODE_ALIAS = "fpv";
   private static final String COLD_MODE = "cold";
   private static final String TOPLES_MODE = "toples";
   private static final String CARD_TEST_MODE = "test";
   private static final String NEURO_MODE = "neuro";
   private static final String NEURO_MODE_ALIAS = "neuroboost";
   private static final String GEOMETRY_DASH_MODE = "geometrydash";
   private static final String GEOMETRY_DASH_ALIAS = "gd";
   private static final String UNKNOWN_MODE_MESSAGE = "Неизвестный режим. Доступно: sixseven, anime, fpi, cold, toples, test, neuro, geometryDash";
   private static final String SIX_SEVEN_INVALID_VOLUME_MESSAGE = "Громкость должна быть числом от 1 до 10";
   private static final float SIX_SEVEN_MAX_VOLUME = 10.0F;
   private static final String SIX_SEVEN_VOLUME_RANGE_MESSAGE = "Громкость от 1 до 10";
   private static final float SIX_SEVEN_VOLUME_PERCENT_SCALE = 10.0F;
   private static final String SIX_SEVEN_VOLUME_SOUND = "67";
   private static final String SIX_SEVEN_DEFAULT_SOUND = "67";
   private static final float SIX_SEVEN_DEFAULT_VOLUME_PERCENT = 60.0F;
   private static final String SIX_SEVEN_ENABLED_MESSAGE = "67: on (громкость 6/10)";
   private static final String SIX_SEVEN_DISABLED_MESSAGE = "67: off";
   private static final String DRONE_REQUIRES_WORLD_MESSAGE = "Дрон запускается только в мире";
   private static final String DRONE_OTHER_SESSION_MESSAGE = "Дрон уже запущен с другого аккаунта — отзови его оттуда";
   private static final String DRONE_RETURN_MESSAGE = "дрон: возврат";
   private static final String DRONE_START_MESSAGE = "дрон: пуск (мышь — курс, WASD — тяга, Ctrl+W — турбо, G — БЧ, R/V — трюки)";
   private static final String NEURO_REQUIRES_WORLD_MESSAGE = "Комната открывается только в мире";
   private static final String NEURO_DRONE_CONFLICT_MESSAGE = "Сначала отзови дрон: .meme fpi";
   private static final String NEURO_GEOMETRY_CONFLICT_MESSAGE = "Сначала выйди из Geometry Dash: .meme geometryDash";
   private static final String NEURO_OPEN_MESSAGE = "НейроБуст: комната открыта, кнопки на стене за спиной";
   private static final String NEURO_EXIT_MESSAGE = "НейроБуст: выход";
   private static final String GEOMETRY_REQUIRES_WORLD_MESSAGE = "Комната открывается только в мире";
   private static final String GEOMETRY_DRONE_CONFLICT_MESSAGE = "Сначала отзови дрон: .meme fpi";
   private static final String GEOMETRY_NEURO_CONFLICT_MESSAGE = "Сначала выйди из НейроБуста: .meme neuro";
   private static final String GEOMETRY_OPEN_MESSAGE = "Geometry Dash: комната открыта (кнопки на стене за спиной)";
   private static final String GEOMETRY_EXIT_MESSAGE = "Geometry Dash: выход";
   private static final String ANIME_INVALID_VOLUME_MESSAGE = "Громкость должна быть числом от 1 до 10";
   private static final float ANIME_MAX_VOLUME = 10.0F;
   private static final String ANIME_VOLUME_RANGE_MESSAGE = "Громкость от 1 до 10";
   private static final float ANIME_VOLUME_PERCENT_SCALE = 10.0F;
   private static final String ANIME_VOLUME_SOUND = "anime";
   private static final String ANIME_DEFAULT_SOUND = "anime";
   private static final float ANIME_DEFAULT_VOLUME_PERCENT = 60.0F;
   private static final String ANIME_ENABLED_MESSAGE = "anime: on (громкость 6/10)";
   private static final String ANIME_DISABLED_MESSAGE = "anime: off";
   private static final String COLD_ALL_RUSSIAN = "всё";
   private static final String COLD_ALL_RUSSIAN_ALIAS = "все";
   private static final String COLD_ALL_ENGLISH = "all";
   private static final String COLD_ALL_DISPLAY_NAME = "всё";
   private static final float COLD_DEFAULT_VOLUME = 6.0F;
   private static final String COLD_INVALID_VOLUME_MESSAGE = "Громкость должна быть числом от 1 до 10";
   private static final float COLD_MAX_VOLUME = 10.0F;
   private static final String COLD_VOLUME_RANGE_MESSAGE = "Громкость от 1 до 10";
   private static final float COLD_VOLUME_PERCENT_SCALE = 10.0F;
   private static final float COLD_INITIAL_EFFECT_STRENGTH = 0.15F;
   private static final float COLD_FINAL_EFFECT_STRENGTH = 0.6F;
   private static final String TOPLES_INVALID_VOLUME_MESSAGE = "Громкость должна быть числом от 1 до 10";
   private static final float TOPLES_MAX_VOLUME = 10.0F;
   private static final String TOPLES_VOLUME_RANGE_MESSAGE = "Громкость от 1 до 10";
   private static final float TOPLES_VOLUME_PERCENT_SCALE = 10.0F;
   private static final String TOPLES_VOLUME_SOUND = "toples";
   private static final String TOPLES_DEFAULT_SOUND = "toples";
   private static final float TOPLES_DEFAULT_VOLUME_PERCENT = 60.0F;
   private static final String TOPLES_ENABLED_MESSAGE = "toples: on (громкость 6/10)";
   private static final String TOPLES_DISABLED_MESSAGE = "toples: off";
   private static final String CARD_TEST_ALREADY_ACTIVE_MESSAGE = "тест не пройден";
   private static final String CARD_TEST_SUCCESS_SOUND = "kek";
   private static final float CARD_TEST_SUCCESS_VOLUME_PERCENT = 80.0F;
   private static final String CARD_TEST_START_MESSAGE = "запускаю тест";
   private static final String CARD_TEST_FAILURE_MESSAGE = "тест не пройден";
   private static final String COLD_SEQUENCE_STATUS_MESSAGE = "очень холодно";
   private static final float COLD_SEQUENCE_INITIAL_EFFECT_STRENGTH = 0.4F;
   private static final float COLD_SEQUENCE_EFFECT_DIVISOR = 12.0F;
   private static final float COLD_SEQUENCE_EFFECT_INCREMENT = 0.6F;
   private static final double COLD_VOLUME_PERCENT_DIVISOR = 100.0;
   private static final double STANDALONE_VOLUME_PERCENT_DIVISOR = 100.0;
   private static final String COLD_NAMES_PREFIX = "Имена: ";
   private static final String COLD_NAMES_SEPARATOR = " ";
   private static final String COLD_NAMES_ALL_SUFFIX = "| всё";
   private static final String SUGGESTION_SIX_SEVEN_MODE = "sixseven";
   private static final String SUGGESTION_ANIME_MODE = "anime";
   private static final String SUGGESTION_DRONE_MODE = "fpi";
   private static final String SUGGESTION_COLD_MODE = "cold";
   private static final String SUGGESTION_TOPLES_MODE = "toples";
   private static final String SUGGESTION_CARD_MODE = "test";
   private static final String SUGGESTION_NEURO_MODE = "neuro";
   private static final String SUGGESTION_GEOMETRY_MODE = "geometryDash";
   private static final String SIX_SEVEN_VOLUME_SUGGESTION_MODE = "sixseven";
   private static final String ANIME_VOLUME_SUGGESTION_MODE = "anime";
   private static final String TOPLES_VOLUME_SUGGESTION_MODE = "toples";
   private static final String COLD_ARGUMENT_SUGGESTION_MODE = "cold";
   private static final String COLD_ALL_SUGGESTION = "всё";
   private static final String COLD_ALL_SUGGESTION_ALIAS = "все";
   private static final String COLD_ALL_COMMAND_SUGGESTION = ".meme cold всё";
   private static final float INITIAL_COLD_VOLUME_PERCENT = 60.0F;
   private static final String COLD_NAME_BUM = "Бич";
   private static final String COLD_NAME_GRANDFATHER = "Дедушка";
   private static final String COLD_NAME_GRANDMOTHER = "Бабушка";
   private static final String COLD_NAME_TINA_KANDELAKI = "ТинаКанделаки";
   private static final String COLD_NAME_HOLO_IRY_BANG = "ХолоЫрыБанг";
   private static final String COLD_NAME_SANTA_CLAUS = "СантаКлаус";
   private static final String COLD_NAME_INTRIGUES = "Интриги";
   private static final String COLD_NAME_DIRECTOR = "Директор";
   private static final String COLD_NAME_COLOGNE = "Одеколон";
   private static final String COLD_NAME_CHOLERA = "Холера";
   private static final String COLD_NAME_KAYFARIK = "Кайфарик";
   private static final String COLD_NAME_EXPERIENCE = "Опыт";

   public static void stopCold() {
      coldSequencePlaying = false;
      sg.SnowEffectController.fadeOut();
      stopAudio();
   }

   private void toggleCardTest(CommandContext context) {
      if (sg.MemeCardRoulette.INSTANCE.isActive()) {
         stopAllMemeEffects();
         context.fail(CARD_TEST_ALREADY_ACTIVE_MESSAGE);
      } else {
         stopAllMemeEffects();
         boolean cardTestPassed = sg.MemeCardRoulette.INSTANCE.start();
         if (cardTestPassed) {
            playSound(CARD_TEST_SUCCESS_SOUND, CARD_TEST_SUCCESS_VOLUME_PERCENT, false);
            context.ok(CARD_TEST_START_MESSAGE);
         } else {
            context.fail(CARD_TEST_FAILURE_MESSAGE);
         }
      }
   }

   @Override
   public void suggest(CommandContext context, List<String> suggestions) {
      if (context.has(0) && (!context.has(0) || context.has(1) || context.endsSpace())) {
         String mode = context.arg(0).toLowerCase();
         if (mode.equals(SIX_SEVEN_VOLUME_SUGGESTION_MODE)) {
            if (!context.has(1) || !context.endsSpace()) {
               String volumePrefix = context.has(1) ? context.arg(1) : "";

               for (int volume = 1; volume <= 10; volume++) {
                  String volumeSuggestion = String.valueOf(volume);
                  if (volumeSuggestion.startsWith(volumePrefix)) {
                     suggestions.add(".meme sixseven " + volumeSuggestion);
                  }
               }
            }
         } else if (mode.equals(ANIME_VOLUME_SUGGESTION_MODE)) {
            if (!context.has(1) || !context.endsSpace()) {
               String volumePrefix = context.has(1) ? context.arg(1) : "";

               for (int volume = 1; volume <= 10; volume++) {
                  String volumeSuggestion = String.valueOf(volume);
                  if (volumeSuggestion.startsWith(volumePrefix)) {
                     suggestions.add(".meme anime " + volumeSuggestion);
                  }
               }
            }
         } else if (mode.equals(TOPLES_VOLUME_SUGGESTION_MODE)) {
            if (!context.has(1) || !context.endsSpace()) {
               String volumePrefix = context.has(1) ? context.arg(1) : "";

               for (int volume = 1; volume <= 10; volume++) {
                  String volumeSuggestion = String.valueOf(volume);
                  if (volumeSuggestion.startsWith(volumePrefix)) {
                     suggestions.add(".meme toples " + volumeSuggestion);
                  }
               }
            }
         } else if (mode.equals(COLD_ARGUMENT_SUGGESTION_MODE)) {
            if (context.has(1) && context.endsSpace()) {
               String volumePrefix = context.has(2) ? context.arg(2) : "";

               for (int volume = 1; volume <= 10; volume++) {
                  String volumeSuggestion = String.valueOf(volume);
                  if (volumeSuggestion.startsWith(volumePrefix)) {
                     suggestions.add(".meme cold " + context.arg(1) + " " + volumeSuggestion);
                  }
               }
            } else {
               String coldNamePrefix = context.has(1) ? context.arg(1).toLowerCase() : "";

               for (String coldName : coldNames) {
                  if (coldName.toLowerCase().startsWith(coldNamePrefix)) {
                     suggestions.add(".meme cold " + coldName);
                  }
               }

               if (COLD_ALL_SUGGESTION.startsWith(coldNamePrefix) || COLD_ALL_SUGGESTION_ALIAS.startsWith(coldNamePrefix)) {
                  suggestions.add(COLD_ALL_COMMAND_SUGGESTION);
               }
            }
         }
      } else {
         String modePrefix = context.has(0) ? context.arg(0) : "";

         for (String modeSuggestion : new String[]{SUGGESTION_SIX_SEVEN_MODE, SUGGESTION_ANIME_MODE, SUGGESTION_DRONE_MODE, SUGGESTION_COLD_MODE, SUGGESTION_TOPLES_MODE, SUGGESTION_CARD_MODE, SUGGESTION_NEURO_MODE, SUGGESTION_GEOMETRY_MODE}) {
            if (modeSuggestion.toLowerCase().startsWith(modePrefix.toLowerCase())) {
               suggestions.add(".meme " + modeSuggestion);
            }
         }
      }
   }

   private void handleCold(CommandContext context) {
      if (!context.has(1)) {
         context.fail("Выбор: имя или 'всё'. " + formatColdNames());
      } else {
         String coldArgument = context.arg(1);
         boolean allColdSounds = coldArgument.equalsIgnoreCase(COLD_ALL_RUSSIAN)
            || coldArgument.equalsIgnoreCase(COLD_ALL_RUSSIAN_ALIAS)
            || coldArgument.equalsIgnoreCase(COLD_ALL_ENGLISH);
         int coldIndex = -1;
         String coldDisplayName;
         if (allColdSounds) {
            coldDisplayName = COLD_ALL_DISPLAY_NAME;
         } else {
            for (int index = 0; index < coldNames.length; index++) {
               if (coldNames[index].equalsIgnoreCase(coldArgument)) {
                  coldIndex = index;
                  break;
               }
            }

            if (coldIndex == -1) {
               context.fail("Неизвестное имя. " + formatColdNames());
               return;
            }

            coldDisplayName = coldNames[coldIndex];
         }

         if (coldDisplayName.equals(activeColdName) && !context.has(2)) {
            stopCold();
            context.ok("cold: " + coldDisplayName + " off");
         } else {
            float volume = COLD_DEFAULT_VOLUME;
            if (context.has(2)) {
               try {
                  volume = Float.parseFloat(context.arg(2));
               } catch (NumberFormatException invalidVolume) {
                  context.fail(COLD_INVALID_VOLUME_MESSAGE);
                  return;
               }

               if (volume < 1.0F || volume > COLD_MAX_VOLUME) {
                  context.fail(COLD_VOLUME_RANGE_MESSAGE);
                  return;
               }
            }

            float volumePercent = volume * COLD_VOLUME_PERCENT_SCALE;
            sixSevenEnabled = false;
            animeEnabled = false;
            sg.AnimeAuraRenderer.deactivate();
            toplesEnabled = false;
            sg.MemeCardRoulette.INSTANCE.stop();
            if (allColdSounds) {
               stopAudio();
               coldSequencePlaying = true;
               coldSequenceIndex = 0;
               coldSequenceVolumePercent = volumePercent;
               this.playNextColdSound(context);
               activeColdName = coldDisplayName;
               coldEffectActive = true;
               sg.SnowEffectController.setIntensity(COLD_INITIAL_EFFECT_STRENGTH);
               context.ok("cold: всё сразу (громкость " + (int)volume + "/10)");
            } else {
               int soundId = soundIdForColdIndex(coldIndex);
               stopCold();
               sixSevenEnabled = false;
               animeEnabled = false;
               sg.AnimeAuraRenderer.deactivate();
               toplesEnabled = false;
               coldSequencePlaying = false;
               playSound(String.valueOf(soundId), volumePercent, false);
               activeColdName = coldDisplayName;
               coldEffectActive = true;
               sg.SnowEffectController.setIntensity(COLD_FINAL_EFFECT_STRENGTH);
               context.ok(
                  "cold: "
                     + coldNames[coldIndex]
                     + " (звук "
                     + soundId
                     + ", громкость "
                     + (int)volume
                     + "/10)"
               );
            }
         }
      }
   }

   private static int soundIdForColdIndex(int coldIndex) {
      switch (coldIndex) {
         case 0:
            return 1;
         case 1:
            return 2;
         case 2:
            return 3;
         default:
            return coldIndex + 1;
      }
   }

   private void playNextColdSound(CommandContext context) {
      if (coldSequencePlaying) {
         if (coldSequenceIndex >= 12) {
            coldSequencePlaying = false;
            activeColdName = null;
            coldEffectActive = false;
            sg.SnowEffectController.fadeOut();
            stopAudio();
            context.ok(COLD_SEQUENCE_STATUS_MESSAGE);
         } else {
            int soundId = soundIdForColdIndex(coldSequenceIndex);
            coldSequenceIndex++;
            sg.SnowEffectController.setIntensity(COLD_SEQUENCE_INITIAL_EFFECT_STRENGTH + coldSequenceIndex / COLD_SEQUENCE_EFFECT_DIVISOR * COLD_SEQUENCE_EFFECT_INCREMENT);
            this.playColdSequenceSound(String.valueOf(soundId), coldSequenceVolumePercent, context);
         }
      }
   }

   private void handleAnime(CommandContext context) {
      if (context.has(1)) {
         float volume;
         try {
            volume = Float.parseFloat(context.arg(1));
         } catch (NumberFormatException invalidVolume) {
            context.fail(ANIME_INVALID_VOLUME_MESSAGE);
            return;
         }

         if (!(volume < 1.0F) && !(volume > ANIME_MAX_VOLUME)) {
            float volumePercent = volume * ANIME_VOLUME_PERCENT_SCALE;
            stopAllMemeEffects();
            animeEnabled = true;
            sg.AnimeAuraRenderer.activate(1.0F);
            playSound(ANIME_VOLUME_SOUND, volumePercent, true);
            context.ok("anime: on (громкость " + (int)volume + "/10)");
         } else {
            context.fail(ANIME_VOLUME_RANGE_MESSAGE);
         }
      } else {
         boolean wasEnabled = animeEnabled;
         stopAllMemeEffects();
         if (!wasEnabled) {
            animeEnabled = true;
            sg.AnimeAuraRenderer.activate(1.0F);
            playSound(ANIME_DEFAULT_SOUND, ANIME_DEFAULT_VOLUME_PERCENT, true);
            context.ok(ANIME_ENABLED_MESSAGE);
         } else {
            context.ok(ANIME_DISABLED_MESSAGE);
         }
      }
   }

   public static void stopAudio() {
      if (activeClip != null) {
         if (lineListener != null) {
            activeClip.removeLineListener(lineListener);
            lineListener = null;
         }

         if (activeClip.isRunning()) {
            activeClip.stop();
         }

         activeClip.flush();
         activeClip.close();
         activeClip = null;
      }

      activeColdName = null;
      coldEffectActive = false;
   }

   private void handleSixSeven(CommandContext context) {
      if (context.has(1)) {
         float volume;
         try {
            volume = Float.parseFloat(context.arg(1));
         } catch (NumberFormatException invalidVolume) {
            context.fail(SIX_SEVEN_INVALID_VOLUME_MESSAGE);
            return;
         }

         if (!(volume < 1.0F) && !(volume > SIX_SEVEN_MAX_VOLUME)) {
            float volumePercent = volume * SIX_SEVEN_VOLUME_PERCENT_SCALE;
            stopAllMemeEffects();
            sixSevenEnabled = true;
            playSound(SIX_SEVEN_VOLUME_SOUND, volumePercent, true);
            context.ok("67: on (громкость " + (int)volume + "/10)");
         } else {
            context.fail(SIX_SEVEN_VOLUME_RANGE_MESSAGE);
         }
      } else {
         boolean wasEnabled = sixSevenEnabled;
         stopAllMemeEffects();
         if (!wasEnabled) {
            sixSevenEnabled = true;
            playSound(SIX_SEVEN_DEFAULT_SOUND, SIX_SEVEN_DEFAULT_VOLUME_PERCENT, true);
            context.ok(SIX_SEVEN_ENABLED_MESSAGE);
         } else {
            context.ok(SIX_SEVEN_DISABLED_MESSAGE);
         }
      }
   }

   private void toggleNeuroBoost(CommandContext context) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null) {
         context.fail(NEURO_REQUIRES_WORLD_MESSAGE);
      } else if (sg.DroneCoordinator.isLocallyControlled()) {
         context.fail(NEURO_DRONE_CONFLICT_MESSAGE);
      } else if (sg.GeometryDashCoordinator.isActive()) {
         context.fail(NEURO_GEOMETRY_CONFLICT_MESSAGE);
      } else {
         boolean roomOpened = sg.NeuroBoostCoordinator.toggle();
         context.ok(roomOpened ? NEURO_OPEN_MESSAGE : NEURO_EXIT_MESSAGE);
      }
   }

   private static String formatColdNames() {
      StringBuilder message = new StringBuilder(COLD_NAMES_PREFIX);

      for (String coldName : coldNames) {
         message.append(coldName).append(COLD_NAMES_SEPARATOR);
      }

      message.append(COLD_NAMES_ALL_SUFFIX);
      return message.toString();
   }

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   private void toggleDrone(CommandContext context) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null) {
         context.fail(DRONE_REQUIRES_WORLD_MESSAGE);
      } else if (sg.FpvDroneController.isOwnedByAnotherPlayer()) {
         context.fail(DRONE_OTHER_SESSION_MESSAGE);
      } else {
         boolean wasLocallyControlled = sg.DroneCoordinator.isLocallyControlled();
         sg.DroneCoordinator.toggleLaunchRecall();
         if (wasLocallyControlled) {
            context.ok(DRONE_RETURN_MESSAGE);
         } else {
            context.ok(DRONE_START_MESSAGE);
         }
      }
   }

   public static void stopAllMemeEffects() {
      sixSevenEnabled = false;
      animeEnabled = false;
      toplesEnabled = false;
      coldSequencePlaying = false;
      sg.SnowEffectController.fadeOut();
      sg.AnimeAuraRenderer.deactivate();
      sg.MemeCardRoulette.INSTANCE.stop();
      stopAudio();
   }

   private void playColdSequenceSound(String soundName, float volumePercent, CommandContext context) {
      stopAudio();

      try {
         activeClip = AudioSystem.getClip();
         String resourcePath = "/assets/britva/sound/" + soundName + ".wav";
         InputStream resourceStream = MemeSoundCommand.class.getResourceAsStream(resourcePath);
         if (resourceStream == null) {
            System.out.println("Sound not found: " + resourcePath);
            this.playNextColdSound(context);
            return;
         }

         BufferedInputStream bufferedStream = new BufferedInputStream(resourceStream);
         AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedStream);
         activeClip.open(audioStream);
         activeClip.start();
         setVolumePercent(volumePercent);
         lineListener = lineEvent -> {
            if (lineEvent.getType() == Type.STOP && coldSequencePlaying) {
               this.playNextColdSound(context);
            }
         };
         activeClip.addLineListener(lineListener);
      } catch (Exception audioFailure) {
         audioFailure.printStackTrace();
      }
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   private void toggleGeometryDash(CommandContext context) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null) {
         context.fail(GEOMETRY_REQUIRES_WORLD_MESSAGE);
      } else if (sg.DroneCoordinator.isLocallyControlled()) {
         context.fail(GEOMETRY_DRONE_CONFLICT_MESSAGE);
      } else if (sg.NeuroBoostCoordinator.isActive()) {
         context.fail(GEOMETRY_NEURO_CONFLICT_MESSAGE);
      } else {
         boolean roomOpened = sg.GeometryDashCoordinator.toggle();
         context.ok(roomOpened ? GEOMETRY_OPEN_MESSAGE : GEOMETRY_EXIT_MESSAGE);
      }
   }

   @Override
   public void execute(CommandContext context) {
      if (!context.has(0)) {
         context.fail(USAGE_MESSAGE);
      } else {
         String mode = context.arg(0).toLowerCase();
         if (mode.equals(SIX_SEVEN_MODE)) {
            this.handleSixSeven(context);
         } else if (mode.equals(ANIME_MODE)) {
            this.handleAnime(context);
         } else if (mode.equals(DRONE_MODE) || mode.equals(DRONE_MODE_ALIAS)) {
            this.toggleDrone(context);
         } else if (mode.equals(COLD_MODE)) {
            this.handleCold(context);
         } else if (mode.equals(TOPLES_MODE)) {
            this.handleToples(context);
         } else if (mode.equals(CARD_TEST_MODE)) {
            this.toggleCardTest(context);
         } else if (mode.equals(NEURO_MODE) || mode.equals(NEURO_MODE_ALIAS)) {
            this.toggleNeuroBoost(context);
         } else if (!mode.equals(GEOMETRY_DASH_MODE) && !mode.equals(GEOMETRY_DASH_ALIAS)) {
            context.fail(UNKNOWN_MODE_MESSAGE);
         } else {
            this.toggleGeometryDash(context);
         }
      }
   }

   private void handleToples(CommandContext context) {
      if (context.has(1)) {
         float volume;
         try {
            volume = Float.parseFloat(context.arg(1));
         } catch (NumberFormatException invalidVolume) {
            context.fail(TOPLES_INVALID_VOLUME_MESSAGE);
            return;
         }

         if (!(volume < 1.0F) && !(volume > TOPLES_MAX_VOLUME)) {
            float volumePercent = volume * TOPLES_VOLUME_PERCENT_SCALE;
            stopAllMemeEffects();
            toplesEnabled = true;
            playSound(TOPLES_VOLUME_SOUND, volumePercent, true);
            context.ok("toples: on (громкость " + (int)volume + "/10)");
         } else {
            context.fail(TOPLES_VOLUME_RANGE_MESSAGE);
         }
      } else {
         boolean wasEnabled = toplesEnabled;
         stopAllMemeEffects();
         if (!wasEnabled) {
            toplesEnabled = true;
            playSound(TOPLES_DEFAULT_SOUND, TOPLES_DEFAULT_VOLUME_PERCENT, true);
            context.ok(TOPLES_ENABLED_MESSAGE);
         } else {
            context.ok(TOPLES_DISABLED_MESSAGE);
         }
      }
   }

   private static void setVolumePercent(float volumePercent) {
      if (activeClip != null) {
         FloatControl gainControl = (FloatControl)activeClip.getControl(javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
         float minimumGain = gainControl.getMinimum();
         float maximumGain = gainControl.getMaximum();
         float gainDecibels = (float)(
            minimumGain * (1.0 - volumePercent / COLD_VOLUME_PERCENT_DIVISOR) + maximumGain * (volumePercent / STANDALONE_VOLUME_PERCENT_DIVISOR)
         );
         gainControl.setValue(gainDecibels);
      }
   }

   @Override
   public String getUsage() {
      return USAGE;
   }

   public static void playSound(String soundName, float volumePercent, boolean loop) {
      stopAudio();

      try {
         activeClip = AudioSystem.getClip();
         String resourcePath = "/assets/britva/sound/" + soundName + ".wav";
         InputStream resourceStream = MemeSoundCommand.class.getResourceAsStream(resourcePath);
         if (resourceStream == null) {
            System.out.println("Sound not found: " + resourcePath);
            return;
         }

         BufferedInputStream bufferedStream = new BufferedInputStream(resourceStream);
         AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedStream);
         activeClip.open(audioStream);
         activeClip.start();
         setVolumePercent(volumePercent);
         if (loop) {
            lineListener = lineEvent -> {
               if (lineEvent.getType() == Type.STOP && (sixSevenEnabled || animeEnabled || coldSequencePlaying || toplesEnabled)) {
                  activeClip.setFramePosition(0);
                  activeClip.start();
               }
            };
            activeClip.addLineListener(lineListener);
         } else {
            lineListener = lineEvent -> {
               if (lineEvent.getType() == Type.STOP) {
                  activeColdName = null;
                  coldEffectActive = false;
                  sg.SnowEffectController.fadeOut();
               }
            };
            activeClip.addLineListener(lineListener);
         }
      } catch (Exception audioFailure) {
         audioFailure.printStackTrace();
      }
   }
}
