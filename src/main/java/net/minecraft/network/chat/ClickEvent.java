package net.minecraft.network.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;

public class ClickEvent {
   public static final Codec<ClickEvent> CODEC = RecordCodecBuilder.create(
      arg0_m3ecad9386a4bf8f4 -> arg0_m3ecad9386a4bf8f4.group(
            ClickEvent.Action.CODEC.forGetter(arg0_m8a78e52b31e84955 -> arg0_m8a78e52b31e84955.action),
            Codec.STRING.fieldOf("value").forGetter(arg0_me13cbb18365c1a4e -> arg0_me13cbb18365c1a4e.value)
         )
         .apply(arg0_m3ecad9386a4bf8f4, ClickEvent::new)
   );
   private final ClickEvent.Action action;
   private final String value;

   public ClickEvent.Action getAction() {
      return this.action;
   }

   @Override
   public String toString() {
      return "ClickEvent{action=" + this.action + ", value='" + this.value + "'}";
   }

   public ClickEvent(ClickEvent.Action arg0_mec01ec53e118d347, String arg1_mec01ec53e118d347) {
      this.action = arg0_mec01ec53e118d347;
      this.value = arg1_mec01ec53e118d347;
   }

   public String getValue() {
      return this.value;
   }

   @Override
   public int hashCode() {
      int local1_1_m483a126d0c3374ab = this.action.hashCode();
      return 31 * local1_1_m483a126d0c3374ab + this.value.hashCode();
   }

   @Override
   public boolean equals(Object arg0_m7ab9ea8047c2938a) {
      if (this == arg0_m7ab9ea8047c2938a) {
         return true;
      } else if (arg0_m7ab9ea8047c2938a != null && this.getClass() == arg0_m7ab9ea8047c2938a.getClass()) {
         ClickEvent local2_2_m7ab9ea8047c2938a = (ClickEvent)arg0_m7ab9ea8047c2938a;
         return this.action == local2_2_m7ab9ea8047c2938a.action && this.value.equals(local2_2_m7ab9ea8047c2938a.value);
      } else {
         return false;
      }
   }

   public enum Action implements StringRepresentable {
      OPEN_URL("open_url", true),
      OPEN_FILE("open_file", false),
      RUN_COMMAND("run_command", true),
      SUGGEST_COMMAND("suggest_command", true),
      CHANGE_PAGE("change_page", true),
      COPY_TO_CLIPBOARD("copy_to_clipboard", true);

      public static final MapCodec<ClickEvent.Action> UNSAFE_CODEC = StringRepresentable.fromEnum(ClickEvent.Action::values).fieldOf("action");
      public static final MapCodec<ClickEvent.Action> CODEC = UNSAFE_CODEC.validate(ClickEvent.Action::filterForSerialization);
      private final boolean allowFromServer;
      private final String name;

      Action(String arg2_m1757b5c8723e6a30, boolean arg3_m1757b5c8723e6a30) {
         this.name = arg2_m1757b5c8723e6a30;
         this.allowFromServer = arg3_m1757b5c8723e6a30;
      }

      public boolean isAllowedFromServer() {
         return this.allowFromServer;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public static DataResult<ClickEvent.Action> filterForSerialization(ClickEvent.Action arg0_m48b7a85ff7f589c0) {
         return !arg0_m48b7a85ff7f589c0.isAllowedFromServer()
            ? DataResult.error(() -> "Action not allowed: " + arg0_m48b7a85ff7f589c0)
            : DataResult.success(arg0_m48b7a85ff7f589c0, Lifecycle.stable());
      }
   }
}
