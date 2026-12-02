package sg;

public final class ClientChangelog {
   private static final String[] VERSIONS = new String[]{sg.ClientChangelog.VERSION_2_1};
   private static final String LINE_SEPARATOR = "\n";
   private static final String VERSION_2_1 = "[2.1]\n## Улучшено\n- MineBaritone и XrayBaritone — переделаны под новый античит\n- AutoBrewing — улучшен мозг, работает продуктивнее\n- AutoLooter — обновлён\n\n## Исправлено\n- Баги в MineBaritone, XrayBaritone, AutoBrewing и AutoLooter\n- Худ больше не пропадает с экрана\n";

   public static String getMarkdown() {
      return String.join(LINE_SEPARATOR, VERSIONS);
   }

   private ClientChangelog() {
   }
}
