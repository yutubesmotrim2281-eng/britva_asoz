package net.minecraft.server.advancements;

import it.unimi.dsi.fastutil.Stack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.DisplayInfo;

public class AdvancementVisibilityEvaluator {
   private static final int VISIBILITY_DEPTH = 2;

   private static AdvancementVisibilityEvaluator.VisibilityRule evaluateVisibilityRule(Advancement arg0_m215a4b4e9179d7b7, boolean arg1_m215a4b4e9179d7b7) {
      Optional<DisplayInfo> local2_1_m215a4b4e9179d7b7 = arg0_m215a4b4e9179d7b7.display();
      if (local2_1_m215a4b4e9179d7b7.isEmpty()) {
         return AdvancementVisibilityEvaluator.VisibilityRule.HIDE;
      } else if (arg1_m215a4b4e9179d7b7) {
         return AdvancementVisibilityEvaluator.VisibilityRule.SHOW;
      } else {
         return local2_1_m215a4b4e9179d7b7.get().isHidden()
            ? AdvancementVisibilityEvaluator.VisibilityRule.HIDE
            : AdvancementVisibilityEvaluator.VisibilityRule.NO_CHANGE;
      }
   }

   public static void evaluateVisibility(
      AdvancementNode arg0_mdfd308571acd1ef6, Predicate<AdvancementNode> arg1_mdfd308571acd1ef6, AdvancementVisibilityEvaluator.Output arg2_mdfd308571acd1ef6
   ) {
      AdvancementNode local3_1_mdfd308571acd1ef6 = arg0_mdfd308571acd1ef6.root();
      Stack<AdvancementVisibilityEvaluator.VisibilityRule> local4_2_mdfd308571acd1ef6 = new ObjectArrayList<>();

      for (int local5_3_mdfd308571acd1ef6 = 0; local5_3_mdfd308571acd1ef6 <= 2; local5_3_mdfd308571acd1ef6++) {
         local4_2_mdfd308571acd1ef6.push(AdvancementVisibilityEvaluator.VisibilityRule.NO_CHANGE);
      }

      evaluateVisibility(local3_1_mdfd308571acd1ef6, local4_2_mdfd308571acd1ef6, arg1_mdfd308571acd1ef6, arg2_mdfd308571acd1ef6);
   }

   private static boolean evaluateVisiblityForUnfinishedNode(Stack<AdvancementVisibilityEvaluator.VisibilityRule> arg0_mf9dc6c4ae7fc657e) {
      for (int local1_1_mf9dc6c4ae7fc657e = 0; local1_1_mf9dc6c4ae7fc657e <= 2; local1_1_mf9dc6c4ae7fc657e++) {
         AdvancementVisibilityEvaluator.VisibilityRule local2_2_mf9dc6c4ae7fc657e = arg0_mf9dc6c4ae7fc657e.peek(local1_1_mf9dc6c4ae7fc657e);
         if (local2_2_mf9dc6c4ae7fc657e == AdvancementVisibilityEvaluator.VisibilityRule.SHOW) {
            return true;
         }

         if (local2_2_mf9dc6c4ae7fc657e == AdvancementVisibilityEvaluator.VisibilityRule.HIDE) {
            return false;
         }
      }

      return false;
   }

   private static boolean evaluateVisibility(
      AdvancementNode arg0_m57150d1d05f79e6c,
      Stack<AdvancementVisibilityEvaluator.VisibilityRule> arg1_m57150d1d05f79e6c,
      Predicate<AdvancementNode> arg2_m57150d1d05f79e6c,
      AdvancementVisibilityEvaluator.Output arg3_m57150d1d05f79e6c
   ) {
      boolean local4_1_m57150d1d05f79e6c = arg2_m57150d1d05f79e6c.test(arg0_m57150d1d05f79e6c);
      AdvancementVisibilityEvaluator.VisibilityRule local5_2_m57150d1d05f79e6c = evaluateVisibilityRule(
         arg0_m57150d1d05f79e6c.advancement(), local4_1_m57150d1d05f79e6c
      );
      boolean local6_3_m57150d1d05f79e6c = local4_1_m57150d1d05f79e6c;
      arg1_m57150d1d05f79e6c.push(local5_2_m57150d1d05f79e6c);

      for (AdvancementNode local8_5_m57150d1d05f79e6c : arg0_m57150d1d05f79e6c.children()) {
         local6_3_m57150d1d05f79e6c |= evaluateVisibility(local8_5_m57150d1d05f79e6c, arg1_m57150d1d05f79e6c, arg2_m57150d1d05f79e6c, arg3_m57150d1d05f79e6c);
      }

      boolean local7_11_m57150d1d05f79e6c = local6_3_m57150d1d05f79e6c || evaluateVisiblityForUnfinishedNode(arg1_m57150d1d05f79e6c);
      arg1_m57150d1d05f79e6c.pop();
      arg3_m57150d1d05f79e6c.accept(arg0_m57150d1d05f79e6c, local7_11_m57150d1d05f79e6c);
      return local6_3_m57150d1d05f79e6c;
   }

   @FunctionalInterface
   public interface Output {
      void accept(AdvancementNode var1, boolean var2);
   }

   enum VisibilityRule {
      SHOW,
      HIDE,
      NO_CHANGE;
   }
}
