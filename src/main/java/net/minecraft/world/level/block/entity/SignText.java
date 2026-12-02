package net.minecraft.world.level.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;

public class SignText {
   private static final Codec<Component[]> LINES_CODEC = ComponentSerialization.FLAT_CODEC
      .listOf()
      .comapFlatMap(
         arg0_m7b7c4ddff15825f0 -> Util.fixedSize((List<Component>)arg0_m7b7c4ddff15825f0, 4)
            .map(
               arg0_mf8ab8d569ae64b64 -> new Component[]{
                  arg0_mf8ab8d569ae64b64.get(0), arg0_mf8ab8d569ae64b64.get(1), arg0_mf8ab8d569ae64b64.get(2), arg0_mf8ab8d569ae64b64.get(3)
               }
            ),
         arg0_m3db6831cee985324 -> List.of(arg0_m3db6831cee985324[0], arg0_m3db6831cee985324[1], arg0_m3db6831cee985324[2], arg0_m3db6831cee985324[3])
      );
   public static final Codec<SignText> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_ma77b938b175213e7 -> arg0_ma77b938b175213e7.group(
            LINES_CODEC.fieldOf("messages").forGetter(arg0_m2f43451bcf372c2b -> arg0_m2f43451bcf372c2b.messages),
            LINES_CODEC.lenientOptionalFieldOf("filtered_messages").forGetter(SignText::filteredMessages),
            DyeColor.CODEC.fieldOf("color").orElse(DyeColor.BLACK).forGetter(arg0_m0dc4f88d8a4e4f07 -> arg0_m0dc4f88d8a4e4f07.color),
            Codec.BOOL.fieldOf("has_glowing_text").orElse(false).forGetter(arg0_md09d175d4b63684b -> arg0_md09d175d4b63684b.hasGlowingText)
         )
         .apply(arg0_ma77b938b175213e7, SignText::load)
   );
   public static final int LINES = 4;
   private final Component[] messages;
   private final Component[] filteredMessages;
   private final DyeColor color;
   private final boolean hasGlowingText;
   @Nullable
   private FormattedCharSequence[] renderMessages;
   private boolean renderMessagedFiltered;

   private static Component[] emptyMessages() {
      return new Component[]{CommonComponents.EMPTY, CommonComponents.EMPTY, CommonComponents.EMPTY, CommonComponents.EMPTY};
   }

   public boolean hasAnyClickCommands(Player arg0_mfb97fa356a56d5ee) {
      for (Component local5_2_mfb97fa356a56d5ee : this.getMessages(arg0_mfb97fa356a56d5ee.isTextFilteringEnabled())) {
         Style local6_3_mfb97fa356a56d5ee = local5_2_mfb97fa356a56d5ee.getStyle();
         ClickEvent local7_4_mfb97fa356a56d5ee = local6_3_mfb97fa356a56d5ee.getClickEvent();
         if (local7_4_mfb97fa356a56d5ee != null && local7_4_mfb97fa356a56d5ee.getAction() == ClickEvent.Action.RUN_COMMAND) {
            return true;
         }
      }

      return false;
   }

   public Component getMessage(int arg0_m57f2e6ee581f525a, boolean arg1_m57f2e6ee581f525a) {
      return this.getMessages(arg1_m57f2e6ee581f525a)[arg0_m57f2e6ee581f525a];
   }

   public SignText setMessage(int arg0_med933679916c4840, Component arg1_med933679916c4840) {
      return this.setMessage(arg0_med933679916c4840, arg1_med933679916c4840, arg1_med933679916c4840);
   }

   public DyeColor getColor() {
      return this.color;
   }

   public SignText setMessage(int arg0_mf94a9613942f13d9, Component arg1_mf94a9613942f13d9, Component arg2_mf94a9613942f13d9) {
      Component[] local4_1_mf94a9613942f13d9 = Arrays.copyOf(this.messages, this.messages.length);
      Component[] local5_2_mf94a9613942f13d9 = Arrays.copyOf(this.filteredMessages, this.filteredMessages.length);
      local4_1_mf94a9613942f13d9[arg0_mf94a9613942f13d9] = arg1_mf94a9613942f13d9;
      local5_2_mf94a9613942f13d9[arg0_mf94a9613942f13d9] = arg2_mf94a9613942f13d9;
      return new SignText(local4_1_mf94a9613942f13d9, local5_2_mf94a9613942f13d9, this.color, this.hasGlowingText);
   }

   public FormattedCharSequence[] getRenderMessages(boolean arg0_m20cf3813a0fd1fd6, Function<Component, FormattedCharSequence> arg1_m20cf3813a0fd1fd6) {
      if (this.renderMessages == null || this.renderMessagedFiltered != arg0_m20cf3813a0fd1fd6) {
         this.renderMessagedFiltered = arg0_m20cf3813a0fd1fd6;
         this.renderMessages = new FormattedCharSequence[4];

         for (int local3_2_m20cf3813a0fd1fd6 = 0; local3_2_m20cf3813a0fd1fd6 < 4; local3_2_m20cf3813a0fd1fd6++) {
            this.renderMessages[local3_2_m20cf3813a0fd1fd6] = arg1_m20cf3813a0fd1fd6.apply(this.getMessage(local3_2_m20cf3813a0fd1fd6, arg0_m20cf3813a0fd1fd6));
         }
      }

      return this.renderMessages;
   }

   public SignText() {
      this(emptyMessages(), emptyMessages(), DyeColor.BLACK, false);
   }

   public SignText setHasGlowingText(boolean arg0_mbc09ebd746a46a8d) {
      return arg0_mbc09ebd746a46a8d == this.hasGlowingText ? this : new SignText(this.messages, this.filteredMessages, this.color, arg0_mbc09ebd746a46a8d);
   }

   public SignText setColor(DyeColor arg0_mf67109aebbfa0eb2) {
      return arg0_mf67109aebbfa0eb2 == this.getColor() ? this : new SignText(this.messages, this.filteredMessages, arg0_mf67109aebbfa0eb2, this.hasGlowingText);
   }

   private Optional<Component[]> filteredMessages() {
      for (int local1_1_m1f2d03a89d56144c = 0; local1_1_m1f2d03a89d56144c < 4; local1_1_m1f2d03a89d56144c++) {
         if (!this.filteredMessages[local1_1_m1f2d03a89d56144c].equals(this.messages[local1_1_m1f2d03a89d56144c])) {
            return Optional.of(this.filteredMessages);
         }
      }

      return Optional.empty();
   }

   public Component[] getMessages(boolean arg0_m2f18c9b4c4d76c58) {
      return arg0_m2f18c9b4c4d76c58 ? this.filteredMessages : this.messages;
   }

   public SignText(Component[] arg0_m96547593892797ad, Component[] arg1_m96547593892797ad, DyeColor arg2_m96547593892797ad, boolean arg3_m96547593892797ad) {
      this.messages = arg0_m96547593892797ad;
      this.filteredMessages = arg1_m96547593892797ad;
      this.color = arg2_m96547593892797ad;
      this.hasGlowingText = arg3_m96547593892797ad;
   }

   public boolean hasMessage(Player arg0_m9733352ac3db23a5) {
      return Arrays.stream(this.getMessages(arg0_m9733352ac3db23a5.isTextFilteringEnabled()))
         .anyMatch(arg0_m7d70ddb8f1763225 -> !arg0_m7d70ddb8f1763225.getString().isEmpty());
   }

   private static SignText load(
      Component[] arg0_mba770f3c1a1226dc, Optional<Component[]> arg1_mba770f3c1a1226dc, DyeColor arg2_mba770f3c1a1226dc, boolean arg3_mba770f3c1a1226dc
   ) {
      return new SignText(
         arg0_mba770f3c1a1226dc,
         arg1_mba770f3c1a1226dc.orElse(Arrays.copyOf(arg0_mba770f3c1a1226dc, arg0_mba770f3c1a1226dc.length)),
         arg2_mba770f3c1a1226dc,
         arg3_mba770f3c1a1226dc
      );
   }

   public boolean hasGlowingText() {
      return this.hasGlowingText;
   }
}
