package net.minecraft.world.scores;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;

public record PlayerScoreEntry(String owner, int value, @Nullable Component display, @Nullable NumberFormat numberFormatOverride) {
   public boolean isHidden() {
      return this.owner.startsWith("#");
   }

   public MutableComponent formatValue(NumberFormat arg0_mfb3815b07b684266) {
      return Objects.requireNonNullElse(this.numberFormatOverride, arg0_mfb3815b07b684266).format(this.value);
   }

   public Component ownerName() {
      return this.display != null ? this.display : Component.literal(this.owner());
   }
}
