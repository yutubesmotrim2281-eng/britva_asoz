package britva.client.module.impl.utils;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.TextSetting;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import sg.LazyValue;

public class InfoSpoof extends Module {
   public static sg.LazyValue<InfoSpoof> INSTANCE = sg.LazyValue.of(() -> Module.getModule(InfoSpoof.class));
   public MultiSelectSetting spoofTargets;
   public TextSetting replacementName;
   public TextSetting replacementAnarchy;
   private static final char[] SCRAMBLE_CHARACTERS = InfoSpoof.SCRAMBLE_ALPHABET.toCharArray();
   private static final Random RANDOM = new Random();
   private static final long ЙО = 35L;
   private float nameProgress;
   private float nameTargetProgress;
   private long nameUpdateMillis;
   private String cachedName;
   private boolean nameEnabled;
   private float anarchyProgress;
   private float anarchyTargetProgress;
   private long anarchyUpdateMillis;
   private boolean anarchyEnabled;
   private String cachedAnarchy;
   private float donationProgress;
   private float donationTargetProgress;
   private long donationUpdateMillis;
   private boolean donationEnabled;
   private static final String MODULE_NAME = "InfoSpoof";
   private static final String MODULE_DESCRIPTION = "Скрывает информацию на клиентском уровне";
   private static final String SPOOF_TARGETS_LABEL = "Изменять";
   private static final String NAME_OPTION = "Имя";
   private static final String ANARCHY_OPTION = "Анку";
   private static final String DONATION_OPTION = "Донат";
   private static final String NAME_LABEL = "Имя";
   private static final String DEFAULT_REPLACEMENT_NAME = "!britva";
   private static final String ANARCHY_LABEL = "Анархия";
   private static final String DEFAULT_REPLACEMENT_ANARCHY = "67";
   private static final String NICKNAME_SEARCH_ALIAS = "никнейм";
   private static final String DONATION_SEARCH_ALIAS = "донат";
   private static final String HIDE_SEARCH_ALIAS = "скрыть";
   private static final String PLAYER_SEARCH_ALIAS = "игрок";
   private static final String NAME_SEARCH_ALIAS = "имя";
   private static final String INFO_SPOOF_SEARCH_ALIAS = "инфоспуф";
   private static final String SPOOFER_SEARCH_ALIAS = "Спуффер";
   private static final String NAME_PROTECT_SEARCH_ALIAS = "неймпротект";
   private static final String ENGLISH_NAME_PROTECT_SEARCH_ALIAS = "nameprotect";
   private static final String SCOREBOARD_SEARCH_ALIAS = "табличка";
   private static final String TABLE_SEARCH_ALIAS = "таблица";
   private static final String ENABLED_NAME_OPTION = "Имя";
   private static final String ENABLED_ANARCHY_OPTION = "Анку";
   private static final String ENABLED_DONATION_OPTION = "Донат";
   private static final long ANARCHY_MILLIS_PER_CHARACTER = 35L;
   private static final float ANARCHY_FORWARD_THRESHOLD = 0.5F;
   private static final long DONATION_MILLIS_PER_CHARACTER = 35L;
   private static final float DONATION_FORWARD_THRESHOLD = 0.5F;
   private static final float INACTIVE_DONATION_THRESHOLD = 0.001F;
   private static final float INACTIVE_ANARCHY_THRESHOLD = 0.001F;
   private static final float INACTIVE_NAME_THRESHOLD = 0.001F;
   private static final float NAME_REPLACEMENT_THRESHOLD = 0.001F;
   private static final long NAME_MILLIS_PER_CHARACTER = 35L;
   private static final float NAME_FORWARD_THRESHOLD = 0.5F;
   private static final String VISIBLE_ANARCHY_OPTION = "Анку";
   private static final String VISIBLE_NAME_OPTION = "Имя";
   private static final String SCRAMBLE_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789#$%&@!";

   public InfoSpoof() {
      super(MODULE_NAME, Category.Utils, -1, MODULE_DESCRIPTION);
      this.spoofTargets = new MultiSelectSetting(SPOOF_TARGETS_LABEL, NAME_OPTION, ANARCHY_OPTION, DONATION_OPTION);
      this.replacementName = new TextSetting(NAME_LABEL, DEFAULT_REPLACEMENT_NAME).visibleWhen(() -> this.spoofTargets.isSelected(VISIBLE_NAME_OPTION));
      this.replacementAnarchy = new TextSetting(ANARCHY_LABEL, DEFAULT_REPLACEMENT_ANARCHY).numbersOnly().visibleWhen(() -> this.spoofTargets.isSelected(VISIBLE_ANARCHY_OPTION));
      this.nameProgress = 0.0F;
      this.nameTargetProgress = 0.0F;
      this.nameUpdateMillis = System.currentTimeMillis();
      this.cachedName = "";
      this.nameEnabled = false;
      this.anarchyProgress = 0.0F;
      this.anarchyTargetProgress = 0.0F;
      this.anarchyUpdateMillis = System.currentTimeMillis();
      this.anarchyEnabled = false;
      this.cachedAnarchy = "";
      this.donationProgress = 0.0F;
      this.donationTargetProgress = 0.0F;
      this.donationUpdateMillis = System.currentTimeMillis();
      this.donationEnabled = false;
      this.addSearchAliases(NICKNAME_SEARCH_ALIAS, DONATION_SEARCH_ALIAS, HIDE_SEARCH_ALIAS, PLAYER_SEARCH_ALIAS, NAME_SEARCH_ALIAS, INFO_SPOOF_SEARCH_ALIAS, SPOOFER_SEARCH_ALIAS, NAME_PROTECT_SEARCH_ALIAS, ENGLISH_NAME_PROTECT_SEARCH_ALIAS, SCOREBOARD_SEARCH_ALIAS, TABLE_SEARCH_ALIAS);
      this.addSettings(this.spoofTargets, this.replacementName, this.replacementAnarchy);
   }

   public boolean isAnarchyInactive() {
      return this.anarchyProgress <= INACTIVE_ANARCHY_THRESHOLD && !this.isAnarchyEnabled();
   }

   public String animateDonation(String originalText, String replacementText, String animationKey) {
      boolean enabled = this.isDonationEnabled();
      if (enabled != this.donationEnabled) {
         this.donationTargetProgress = enabled ? 1.0F : 0.0F;
         this.donationEnabled = enabled;
         this.donationUpdateMillis = System.currentTimeMillis();
      }

      int maxLength = Math.max(originalText.length(), replacementText.length());
      long nowMillis = System.currentTimeMillis();
      float progressDelta = (float)(nowMillis - this.donationUpdateMillis) / (float)(DONATION_MILLIS_PER_CHARACTER * Math.max(1, maxLength));
      this.donationUpdateMillis = nowMillis;
      if (this.donationProgress < this.donationTargetProgress) {
         this.donationProgress = Math.min(this.donationTargetProgress, this.donationProgress + progressDelta);
      } else if (this.donationProgress > this.donationTargetProgress) {
         this.donationProgress = Math.max(this.donationTargetProgress, this.donationProgress - progressDelta);
      }

      return this.scrambleDonation(originalText, replacementText, this.donationProgress);
   }

   private void updateNameAnimation(String originalText, String replacementText) {
      boolean enabled = this.isNameEnabled();
      if (enabled != this.nameEnabled) {
         this.nameTargetProgress = enabled ? 1.0F : 0.0F;
         this.nameEnabled = enabled;
         this.nameUpdateMillis = System.currentTimeMillis();
      }

      int maxLength = Math.max(originalText.length(), replacementText.length());
      long nowMillis = System.currentTimeMillis();
      float progressDelta = (float)(nowMillis - this.nameUpdateMillis) / (float)(NAME_MILLIS_PER_CHARACTER * Math.max(1, maxLength));
      this.nameUpdateMillis = nowMillis;
      if (this.nameProgress < this.nameTargetProgress) {
         this.nameProgress = Math.min(this.nameTargetProgress, this.nameProgress + progressDelta);
      } else if (this.nameProgress > this.nameTargetProgress) {
         this.nameProgress = Math.max(this.nameTargetProgress, this.nameProgress - progressDelta);
      }

      this.cachedName = this.scrambleName(originalText, replacementText, this.nameProgress);
   }

   public float getDonationProgress() {
      return this.donationProgress;
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
   }

   public String animateAnarchy(String originalText, String replacementText) {
      boolean enabled = this.isAnarchyEnabled();
      if (enabled != this.anarchyEnabled) {
         this.anarchyTargetProgress = enabled ? 1.0F : 0.0F;
         this.anarchyEnabled = enabled;
         this.anarchyUpdateMillis = System.currentTimeMillis();
      }

      int maxLength = Math.max(originalText.length(), replacementText.length());
      long nowMillis = System.currentTimeMillis();
      float progressDelta = (float)(nowMillis - this.anarchyUpdateMillis) / (float)(ANARCHY_MILLIS_PER_CHARACTER * Math.max(1, maxLength));
      this.anarchyUpdateMillis = nowMillis;
      if (this.anarchyProgress < this.anarchyTargetProgress) {
         this.anarchyProgress = Math.min(this.anarchyTargetProgress, this.anarchyProgress + progressDelta);
      } else if (this.anarchyProgress > this.anarchyTargetProgress) {
         this.anarchyProgress = Math.max(this.anarchyTargetProgress, this.anarchyProgress - progressDelta);
      }

      this.cachedAnarchy = this.scrambleAnarchy(originalText, replacementText, this.anarchyProgress);
      return this.cachedAnarchy;
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
   }

   private boolean isNameEnabled() {
      return this.isEnabled() && this.spoofTargets.isSelected(ENABLED_NAME_OPTION);
   }

   public boolean isDonationInactive() {
      return this.donationProgress <= INACTIVE_DONATION_THRESHOLD && !this.isDonationEnabled();
   }

   public boolean shouldReplaceName() {
      return this.isNameEnabled() || !this.isNameInactive();
   }

   private boolean isDonationEnabled() {
      return this.isEnabled() && this.spoofTargets.isSelected(ENABLED_DONATION_OPTION);
   }

   public boolean isNameInactive() {
      return this.nameProgress <= INACTIVE_NAME_THRESHOLD && !this.isNameEnabled();
   }

   private String scrambleAnarchy(String originalText, String replacementText, float progress) {
      boolean forward = this.anarchyTargetProgress >= ANARCHY_FORWARD_THRESHOLD;
      String fromText = forward ? originalText : replacementText;
      String toText = forward ? replacementText : originalText;
      float transitionProgress = forward ? progress : 1.0F - progress;
      if (transitionProgress <= 0.0F) {
         return fromText;
      }

      if (transitionProgress >= 1.0F) {
         return toText;
      }

      int outputLength = Math.round(
         fromText.length() + (toText.length() - fromText.length()) * transitionProgress
      );
      int revealedCharacters = (int)Math.floor(transitionProgress * toText.length());
      StringBuilder result = new StringBuilder(outputLength);

      for (int index = 0; index < outputLength; index++) {
         char targetCharacter = index < toText.length()
            ? toText.charAt(index)
            : '\u0000';
         if (index < revealedCharacters && targetCharacter != 0) {
            result.append(targetCharacter);
         } else {
            result.append(SCRAMBLE_CHARACTERS[RANDOM.nextInt(SCRAMBLE_CHARACTERS.length)]);
         }
      }

      return result.toString();
   }

   private boolean isAnarchyEnabled() {
      return this.isEnabled() && this.spoofTargets.isSelected(ENABLED_ANARCHY_OPTION);
   }

   public String replaceName(String text) {
      if (Minecraft.getInstance() == null) {
         return text;
      }

      String playerName = Minecraft.getInstance().getGameProfile().getName();
      if (playerName != null && !playerName.isEmpty()) {
         this.updateNameAnimation(playerName, this.replacementName.getValue());
         if (this.nameProgress <= NAME_REPLACEMENT_THRESHOLD && !this.isNameEnabled()) {
            return text;
         } else {
            return !text.contains(playerName)
               ? text
               : text.replaceAll(Pattern.quote(playerName), Matcher.quoteReplacement(this.cachedName));
         }
      } else {
         return text;
      }
   }

   private String scrambleDonation(String originalText, String replacementText, float progress) {
      boolean forward = this.donationTargetProgress >= DONATION_FORWARD_THRESHOLD;
      String fromText = forward ? originalText : replacementText;
      String toText = forward ? replacementText : originalText;
      float transitionProgress = forward ? progress : 1.0F - progress;
      if (transitionProgress <= 0.0F) {
         return fromText;
      }

      if (transitionProgress >= 1.0F) {
         return toText;
      }

      int outputLength = Math.round(
         fromText.length() + (toText.length() - fromText.length()) * transitionProgress
      );
      int revealedCharacters = (int)Math.floor(transitionProgress * toText.length());
      StringBuilder result = new StringBuilder(outputLength);

      for (int index = 0; index < outputLength; index++) {
         char targetCharacter = index < toText.length()
            ? toText.charAt(index)
            : '\u0000';
         if (index < revealedCharacters && targetCharacter != 0) {
            result.append(targetCharacter);
         } else {
            result.append(SCRAMBLE_CHARACTERS[RANDOM.nextInt(SCRAMBLE_CHARACTERS.length)]);
         }
      }

      return result.toString();
   }

   private String scrambleName(String originalText, String replacementText, float progress) {
      boolean forward = this.nameTargetProgress >= NAME_FORWARD_THRESHOLD;
      String fromText = forward ? originalText : replacementText;
      String toText = forward ? replacementText : originalText;
      float transitionProgress = forward ? progress : 1.0F - progress;
      if (transitionProgress <= 0.0F) {
         return fromText;
      }

      if (transitionProgress >= 1.0F) {
         return toText;
      }

      int outputLength = Math.round(
         Mth.lerp(transitionProgress, fromText.length(), toText.length())
      );
      int revealedCharacters = (int)Math.floor(transitionProgress * toText.length());
      StringBuilder result = new StringBuilder(outputLength);

      for (int index = 0; index < outputLength; index++) {
         char targetCharacter = index < toText.length()
            ? toText.charAt(index)
            : '\u0000';
         if (index < revealedCharacters && targetCharacter != 0) {
            result.append(targetCharacter);
         } else {
            result.append(SCRAMBLE_CHARACTERS[RANDOM.nextInt(SCRAMBLE_CHARACTERS.length)]);
         }
      }

      return result.toString();
   }
}
