package britva.client.module.impl.utils;

import britva.client.audio.equalizer.EqualizerConfigManager;
import britva.client.chat.ClientChat;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.screen.equalizer.EqualizerGui;
import britva.client.setting.ActionSetting;
import sg.LazyValue;
import sg.OpenAlEqualizer;

public class Equalizer extends Module {
   public static sg.LazyValue<Equalizer> INSTANCE = sg.LazyValue.of(() -> Module.getModule(Equalizer.class));
   public final ActionSetting openMenu;
   private static final String MODULE_NAME = "Equalizer";
   private static final String DESCRIPTION = "Эквалайзер звука игры: десять полос частот и пресеты";
   private static final String MENU_LABEL = "Меню";
   private static final String OPEN_LABEL = "Открыть";
   private static final String MENU_ICON = "E";
   private static final String ALIAS_EQUALIZER_RUSSIAN = "эквалайзер";
   private static final String ALIAS_SOUND_RUSSIAN = "звук";
   private static final String ALIAS_SOUND = "sound";
   private static final String ALIAS_AUDIO = "audio";
   private static final String ALIAS_BASS = "бас";
   private static final String ALIAS_FREQUENCIES = "частоты";
   private static final String ALIAS_FOOTSTEPS = "шаги";

   @Override
   protected void onDisabled() {
      super.onDisabled();
      sg.OpenAlEqualizer.disable();
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
      if (this.isEnabled()) {
         if (!sg.OpenAlEqualizer.enable(EqualizerConfigManager.getInstance().getLiveProfile())) {
            ClientChat.send("§c[Equalizer] не работает: " + sg.OpenAlEqualizer.errorMessage());
            this.setEnabled(false);
         }
      }
   }

   public Equalizer() {
      super(MODULE_NAME, Category.Utils, -1, DESCRIPTION);
      this.openMenu = new ActionSetting(MENU_LABEL, OPEN_LABEL, EqualizerGui::toggleScreen).withIcon(MENU_ICON);
      this.addSettings(this.openMenu);
      this.addSearchAliases(ALIAS_EQUALIZER_RUSSIAN, ALIAS_SOUND_RUSSIAN, ALIAS_SOUND, ALIAS_AUDIO, ALIAS_BASS, ALIAS_FREQUENCIES, ALIAS_FOOTSTEPS);
   }
}
