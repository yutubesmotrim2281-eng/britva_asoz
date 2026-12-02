package net.minecraft.server.packs.repository;

import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public interface PackSource {
   UnaryOperator<Component> NO_DECORATION = UnaryOperator.identity();
   PackSource DEFAULT = create(NO_DECORATION, true);
   PackSource BUILT_IN = create(decorateWithSource("pack.source.builtin"), true);
   PackSource FEATURE = create(decorateWithSource("pack.source.feature"), false);
   PackSource WORLD = create(decorateWithSource("pack.source.world"), true);
   PackSource SERVER = create(decorateWithSource("pack.source.server"), true);

   Component decorate(Component var1);

   static PackSource create(final UnaryOperator<Component> arg0_m2f3a1483b38bae6e, final boolean arg1_m2f3a1483b38bae6e) {
      return new PackSource() {
         @Override
         public Component decorate(Component var1) {
            return arg0_m2f3a1483b38bae6e.apply(var1);
         }

         @Override
         public boolean shouldAddAutomatically() {
            return arg1_m2f3a1483b38bae6e;
         }
      };
   }

   boolean shouldAddAutomatically();

   private static UnaryOperator<Component> decorateWithSource(String arg0_mc631cf3b570f3a78) {
      Component local1_1_mc631cf3b570f3a78 = Component.translatable(arg0_mc631cf3b570f3a78);
      return arg1_ma4066c73f7b78f72 -> Component.translatable("pack.nameAndSource", arg1_ma4066c73f7b78f72, local1_1_mc631cf3b570f3a78)
         .withStyle(ChatFormatting.GRAY);
   }
}
