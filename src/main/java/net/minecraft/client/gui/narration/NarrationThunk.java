package net.minecraft.client.gui.narration;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class NarrationThunk<T> {
   private final T contents;
   private final BiConsumer<Consumer<String>, T> converter;
   public static final NarrationThunk<?> EMPTY = new NarrationThunk<>(Unit.INSTANCE, (arg0_m4df937430dc3fee3, arg1_m4df937430dc3fee3) -> {});

   public void getText(Consumer<String> arg0_m9878bcb5a9ae21c8) {
      this.converter.accept(arg0_m9878bcb5a9ae21c8, this.contents);
   }

   @Override
   public int hashCode() {
      int local1_1_maa55daa51650a581 = this.contents.hashCode();
      return 31 * local1_1_maa55daa51650a581 + this.converter.hashCode();
   }

   public static NarrationThunk<?> from(String arg0_m310a33a3b1f1cece) {
      return new NarrationThunk<>(arg0_m310a33a3b1f1cece, Consumer::accept);
   }

   private NarrationThunk(T arg0_ma13b4e9b9f3bf767, BiConsumer<Consumer<String>, T> arg1_ma13b4e9b9f3bf767) {
      this.contents = arg0_ma13b4e9b9f3bf767;
      this.converter = arg1_ma13b4e9b9f3bf767;
   }

   public static NarrationThunk<?> from(Component arg0_maa84507b6660114c) {
      return new NarrationThunk<>(
         arg0_maa84507b6660114c, (arg0_ma5991805b6703dd0, arg1_ma5991805b6703dd0) -> arg0_ma5991805b6703dd0.accept(arg1_ma5991805b6703dd0.getString())
      );
   }

   @Override
   public boolean equals(Object arg0_mce01d3d1956a9675) {
      if (this == arg0_mce01d3d1956a9675) {
         return true;
      } else {
         return arg0_mce01d3d1956a9675 instanceof NarrationThunk<?> local2_2_mce01d3d1956a9675
            ? local2_2_mce01d3d1956a9675.converter == this.converter && local2_2_mce01d3d1956a9675.contents.equals(this.contents)
            : false;
      }
   }

   public static NarrationThunk<?> from(List<Component> arg0_m7b6ba656a4f765df) {
      return new NarrationThunk<>(
         arg0_m7b6ba656a4f765df,
         (arg1_m96ff79901926790c, arg2_m96ff79901926790c) -> arg0_m7b6ba656a4f765df.stream().map(Component::getString).forEach(arg1_m96ff79901926790c)
      );
   }
}
