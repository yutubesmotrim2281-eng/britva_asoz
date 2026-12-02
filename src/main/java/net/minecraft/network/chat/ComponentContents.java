package net.minecraft.network.chat;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;

public interface ComponentContents {
   ComponentContents.Type<?> type();

   default <T> Optional<T> visit(FormattedText.ContentConsumer<T> arg0_m4d517ceeb9dc3892) {
      return Optional.empty();
   }

   default <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> arg0_m497ad51ab9cf4bdc, Style arg1_m497ad51ab9cf4bdc) {
      return Optional.empty();
   }

   default MutableComponent resolve(@Nullable CommandSourceStack arg0_m8cda988e92f71ee8, @Nullable Entity arg1_m8cda988e92f71ee8, int arg2_m8cda988e92f71ee8) throws CommandSyntaxException {
      return MutableComponent.create(this);
   }

   record Type<T extends ComponentContents>(MapCodec<T> codec, String id) implements StringRepresentable {
      @Override
      public String getSerializedName() {
         return this.id;
      }
   }
}
