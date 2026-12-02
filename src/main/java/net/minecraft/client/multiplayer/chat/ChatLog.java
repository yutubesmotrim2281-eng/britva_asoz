package net.minecraft.client.multiplayer.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChatLog {
   private final LoggedChatEvent[] buffer;
   private int nextId;

   public ChatLog(int arg0_mea7269d5c16a49d8) {
      this.buffer = new LoggedChatEvent[arg0_mea7269d5c16a49d8];
   }

   private int size() {
      return this.end() - this.start() + 1;
   }

   private int index(int arg0_m2da5e1662d8c5566) {
      return arg0_m2da5e1662d8c5566 % this.buffer.length;
   }

   public static Codec<ChatLog> codec(int arg0_m9db02b101a5c5e51) {
      return Codec.list(LoggedChatEvent.CODEC)
         .comapFlatMap(
            arg1_ma04ada80ea1269aa -> {
               int local2_1_ma04ada80ea1269aa = arg1_ma04ada80ea1269aa.size();
               return local2_1_ma04ada80ea1269aa > arg0_m9db02b101a5c5e51
                  ? DataResult.error(
                     () -> "Expected: a buffer of size less than or equal to "
                        + arg0_m9db02b101a5c5e51
                        + " but: "
                        + local2_1_ma04ada80ea1269aa
                        + " is greater than "
                        + arg0_m9db02b101a5c5e51
                  )
                  : DataResult.success(new ChatLog(arg0_m9db02b101a5c5e51, (List<LoggedChatEvent>)arg1_ma04ada80ea1269aa));
            },
            ChatLog::loggedChatEvents
         );
   }

   public void push(LoggedChatEvent arg0_mcd5fee1312047db1) {
      this.buffer[this.index(this.nextId++)] = arg0_mcd5fee1312047db1;
   }

   public int end() {
      return this.nextId - 1;
   }

   @Nullable
   public LoggedChatEvent lookup(int arg0_m4a05ba2a9437de7e) {
      return arg0_m4a05ba2a9437de7e >= this.start() && arg0_m4a05ba2a9437de7e <= this.end() ? this.buffer[this.index(arg0_m4a05ba2a9437de7e)] : null;
   }

   private List<LoggedChatEvent> loggedChatEvents() {
      List<LoggedChatEvent> local1_1_m91bdc7289bf76470 = new ArrayList<>(this.size());

      for (int local2_2_m91bdc7289bf76470 = this.start(); local2_2_m91bdc7289bf76470 <= this.end(); local2_2_m91bdc7289bf76470++) {
         local1_1_m91bdc7289bf76470.add(this.lookup(local2_2_m91bdc7289bf76470));
      }

      return local1_1_m91bdc7289bf76470;
   }

   private ChatLog(int arg0_m3409247409b70c7c, List<LoggedChatEvent> arg1_m3409247409b70c7c) {
      this.buffer = arg1_m3409247409b70c7c.toArray(LoggedChatEvent[]::new);
      this.nextId = arg1_m3409247409b70c7c.size();
   }

   public int start() {
      return Math.max(this.nextId - this.buffer.length, 0);
   }
}
