package net.minecraft.world.entity.player;

import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.OptionEnum;

public enum ChatVisiblity implements OptionEnum {
   FULL(0, "options.chat.visibility.full"),
   SYSTEM(1, "options.chat.visibility.system"),
   HIDDEN(2, "options.chat.visibility.hidden");

   private static final IntFunction<ChatVisiblity> BY_ID = ByIdMap.continuous(ChatVisiblity::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
   private final int id;
   private final String key;

   ChatVisiblity(int arg2_m5cbd8018fa68c89f, String arg3_m5cbd8018fa68c89f) {
      this.id = arg2_m5cbd8018fa68c89f;
      this.key = arg3_m5cbd8018fa68c89f;
   }

   @Override
   public int getId() {
      return this.id;
   }

   @Override
   public String getKey() {
      return this.key;
   }

   public static ChatVisiblity byId(int arg0_mea10c04b3f30a8f0) {
      return BY_ID.apply(arg0_mea10c04b3f30a8f0);
   }
}
