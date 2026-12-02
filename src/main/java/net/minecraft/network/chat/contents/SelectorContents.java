package net.minecraft.network.chat.contents;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.SelectorPattern;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;

public record SelectorContents(SelectorPattern selector, Optional<Component> separator) implements ComponentContents {
   public static final MapCodec<SelectorContents> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m48ed7ea6c5d37af4 -> arg0_m48ed7ea6c5d37af4.group(
            SelectorPattern.CODEC.fieldOf("selector").forGetter(SelectorContents::selector),
            ComponentSerialization.CODEC.optionalFieldOf("separator").forGetter(SelectorContents::separator)
         )
         .apply(arg0_m48ed7ea6c5d37af4, SelectorContents::new)
   );
   public static final ComponentContents.Type<SelectorContents> TYPE = new ComponentContents.Type<>(CODEC, "selector");

   @Override
   public <T> Optional<T> visit(FormattedText.ContentConsumer<T> arg0_m607d9dc4b0c0decd) {
      return arg0_m607d9dc4b0c0decd.accept(this.selector.pattern());
   }

   @Override
   public ComponentContents.Type<?> type() {
      return TYPE;
   }

   @Override
   public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> arg0_m31687aec233a5bb0, Style arg1_m31687aec233a5bb0) {
      return arg0_m31687aec233a5bb0.accept(arg1_m31687aec233a5bb0, this.selector.pattern());
   }

   @Override
   public MutableComponent resolve(@Nullable CommandSourceStack arg0_md071373aadce9eca, @Nullable Entity arg1_md071373aadce9eca, int arg2_md071373aadce9eca) throws CommandSyntaxException {
      if (arg0_md071373aadce9eca == null) {
         return Component.empty();
      }

      Optional<? extends Component> local4_2_md071373aadce9eca = ComponentUtils.updateForEntity(
         arg0_md071373aadce9eca, this.separator, arg1_md071373aadce9eca, arg2_md071373aadce9eca
      );
      return ComponentUtils.formatList(this.selector.resolved().findEntities(arg0_md071373aadce9eca), local4_2_md071373aadce9eca, Entity::getDisplayName);
   }

   @Override
   public String toString() {
      return "pattern{" + this.selector + "}";
   }
}
