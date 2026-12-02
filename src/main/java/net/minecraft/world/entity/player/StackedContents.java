package net.minecraft.world.entity.player;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.ObjectIterable;
import it.unimi.dsi.fastutil.objects.Reference2IntMaps;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMap.Entry;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nullable;

public class StackedContents<T> {
   public final Reference2IntOpenHashMap<T> amounts = new Reference2IntOpenHashMap<>();

   public boolean tryPick(
      List<? extends StackedContents.IngredientInfo<T>> arg0_m0697c9a4815682ad,
      int arg1_m0697c9a4815682ad,
      @Nullable StackedContents.Output<T> arg2_m0697c9a4815682ad
   ) {
      return new StackedContents.RecipePicker(arg0_m0697c9a4815682ad).tryPick(arg1_m0697c9a4815682ad, arg2_m0697c9a4815682ad);
   }

   public int tryPickAll(
      List<? extends StackedContents.IngredientInfo<T>> arg0_m6c48cd5d6acc076d,
      int arg1_m6c48cd5d6acc076d,
      @Nullable StackedContents.Output<T> arg2_m6c48cd5d6acc076d
   ) {
      return new StackedContents.RecipePicker(arg0_m6c48cd5d6acc076d).tryPickAll(arg1_m6c48cd5d6acc076d, arg2_m6c48cd5d6acc076d);
   }

   public void clear() {
      this.amounts.clear();
   }

   boolean hasAtLeast(T arg0_maa64c3de4358dd27, int arg1_maa64c3de4358dd27) {
      return this.amounts.getInt(arg0_maa64c3de4358dd27) >= arg1_maa64c3de4358dd27;
   }

   List<T> getUniqueAvailableIngredientItems(Iterable<? extends StackedContents.IngredientInfo<T>> arg0_m56ae74869e4c3187) {
      List<T> local2_1_m56ae74869e4c3187 = new ArrayList<>();

      for (Entry<T> local4_3_m56ae74869e4c3187 : Reference2IntMaps.fastIterable(this.amounts)) {
         if (local4_3_m56ae74869e4c3187.getIntValue() > 0 && anyIngredientMatches(arg0_m56ae74869e4c3187, local4_3_m56ae74869e4c3187.getKey())) {
            local2_1_m56ae74869e4c3187.add(local4_3_m56ae74869e4c3187.getKey());
         }
      }

      return local2_1_m56ae74869e4c3187;
   }

   private static <T> boolean anyIngredientMatches(Iterable<? extends StackedContents.IngredientInfo<T>> arg0_m2c26ab3c1dcbc5b2, T arg1_m2c26ab3c1dcbc5b2) {
      for (StackedContents.IngredientInfo<T> local3_2_m2c26ab3c1dcbc5b2 : arg0_m2c26ab3c1dcbc5b2) {
         if (local3_2_m2c26ab3c1dcbc5b2.acceptsItem(arg1_m2c26ab3c1dcbc5b2)) {
            return true;
         }
      }

      return false;
   }

   void put(T arg0_mea556cd07fb13f6c, int arg1_mea556cd07fb13f6c) {
      this.amounts.addTo(arg0_mea556cd07fb13f6c, arg1_mea556cd07fb13f6c);
   }

   void take(T arg0_m01ab1dcc4d50a561, int arg1_m01ab1dcc4d50a561) {
      int local3_1_m01ab1dcc4d50a561 = this.amounts.addTo(arg0_m01ab1dcc4d50a561, -arg1_m01ab1dcc4d50a561);
      if (local3_1_m01ab1dcc4d50a561 < arg1_m01ab1dcc4d50a561) {
         throw new IllegalStateException("Took " + arg1_m01ab1dcc4d50a561 + " items, but only had " + local3_1_m01ab1dcc4d50a561);
      }
   }

   @VisibleForTesting
   public int getResultUpperBound(List<? extends StackedContents.IngredientInfo<T>> arg0_md52cdfaa82204445) {
      int local2_1_md52cdfaa82204445 = Integer.MAX_VALUE;
      ObjectIterable<Entry<T>> local3_2_md52cdfaa82204445 = Reference2IntMaps.fastIterable(this.amounts);

      label30:
      for (StackedContents.IngredientInfo<T> local5_4_md52cdfaa82204445 : arg0_md52cdfaa82204445) {
         int local6_5_md52cdfaa82204445 = 0;

         for (Entry<T> local8_7_md52cdfaa82204445 : local3_2_md52cdfaa82204445) {
            int local9_8_md52cdfaa82204445 = local8_7_md52cdfaa82204445.getIntValue();
            if (local9_8_md52cdfaa82204445 > local6_5_md52cdfaa82204445) {
               if (local5_4_md52cdfaa82204445.acceptsItem(local8_7_md52cdfaa82204445.getKey())) {
                  local6_5_md52cdfaa82204445 = local9_8_md52cdfaa82204445;
               }

               if (local6_5_md52cdfaa82204445 >= local2_1_md52cdfaa82204445) {
                  continue label30;
               }
            }
         }

         local2_1_md52cdfaa82204445 = local6_5_md52cdfaa82204445;
         if (local6_5_md52cdfaa82204445 == 0) {
            break;
         }
      }

      return local2_1_md52cdfaa82204445;
   }

   public void account(T arg0_m50ca82f621665874, int arg1_m50ca82f621665874) {
      this.put(arg0_m50ca82f621665874, arg1_m50ca82f621665874);
   }

   @FunctionalInterface
   public interface IngredientInfo<T> {
      boolean acceptsItem(T var1);
   }

   @FunctionalInterface
   public interface Output<T> {
      void accept(T var1);
   }

   class RecipePicker {
      private final List<? extends StackedContents.IngredientInfo<T>> ingredients;
      private final int ingredientCount;
      private final List<T> items;
      private final int itemCount;
      private final BitSet data;
      private final IntList path = new IntArrayList();

      private int getConnectionIndex(int arg0_m2710b436a45111da, int arg1_m2710b436a45111da) {
         assert arg0_m2710b436a45111da >= 0 && arg0_m2710b436a45111da < this.itemCount;
         assert arg1_m2710b436a45111da >= 0 && arg1_m2710b436a45111da < this.ingredientCount;
         return this.connectionOffset() + arg0_m2710b436a45111da * this.ingredientCount + arg1_m2710b436a45111da;
      }

      private boolean isAssigned(int arg0_m0d0878f32f0642c2, int arg1_m0d0878f32f0642c2) {
         return this.data.get(this.getResidualIndex(arg0_m0d0878f32f0642c2, arg1_m0d0878f32f0642c2));
      }

      private void clearRange(int arg0_m7c29d7f4476dc6a1, int arg1_m7c29d7f4476dc6a1) {
         this.data.clear(arg0_m7c29d7f4476dc6a1, arg0_m7c29d7f4476dc6a1 + arg1_m7c29d7f4476dc6a1);
      }

      private int connectionOffset() {
         return this.satisfiedOffset() + this.satisfiedCount();
      }

      private boolean hasVisitedItem(int arg0_m25715474ddd464b9) {
         return this.data.get(this.getVisitiedItemIndex(arg0_m25715474ddd464b9));
      }

      @Nullable
      private IntList tryAssigningNewItem(int arg0_mdcf22d03c1a77dca) {
         this.clearAllVisited();

         for (int local2_1_mdcf22d03c1a77dca = 0; local2_1_mdcf22d03c1a77dca < this.itemCount; local2_1_mdcf22d03c1a77dca++) {
            if (StackedContents.this.hasAtLeast(this.items.get(local2_1_mdcf22d03c1a77dca), arg0_mdcf22d03c1a77dca)) {
               IntList local3_2_mdcf22d03c1a77dca = this.findNewItemAssignmentPath(local2_1_mdcf22d03c1a77dca);
               if (local3_2_mdcf22d03c1a77dca != null) {
                  return local3_2_mdcf22d03c1a77dca;
               }
            }
         }

         return null;
      }

      private boolean hasConnection(int arg0_mc7796d697deed3b5, int arg1_mc7796d697deed3b5) {
         return this.data.get(this.getConnectionIndex(arg0_mc7796d697deed3b5, arg1_mc7796d697deed3b5));
      }

      private int getVisitedIngredientIndex(int arg0_mc9f25de69f697018) {
         assert arg0_mc9f25de69f697018 >= 0 && arg0_mc9f25de69f697018 < this.ingredientCount;
         return this.visitedIngredientOffset() + arg0_mc9f25de69f697018;
      }

      private void assign(int arg0_mb044c148a83a92ed, int arg1_mb044c148a83a92ed) {
         int local3_1_mb044c148a83a92ed = this.getResidualIndex(arg0_mb044c148a83a92ed, arg1_mb044c148a83a92ed);
         assert !this.data.get(local3_1_mb044c148a83a92ed);
         this.data.set(local3_1_mb044c148a83a92ed);
      }

      private int visitedIngredientCount() {
         return this.ingredientCount;
      }

      public int tryPickAll(int arg0_m895ed98f0e470117, @Nullable StackedContents.Output<T> arg1_m895ed98f0e470117) {
         int local3_1_m895ed98f0e470117 = 0;
         int local4_2_m895ed98f0e470117 = Math.min(arg0_m895ed98f0e470117, StackedContents.this.getResultUpperBound(this.ingredients)) + 1;

         while (true) {
            int local5_3_m895ed98f0e470117 = (local3_1_m895ed98f0e470117 + local4_2_m895ed98f0e470117) / 2;
            if (this.tryPick(local5_3_m895ed98f0e470117, null)) {
               if (local4_2_m895ed98f0e470117 - local3_1_m895ed98f0e470117 <= 1) {
                  if (local5_3_m895ed98f0e470117 > 0) {
                     this.tryPick(local5_3_m895ed98f0e470117, arg1_m895ed98f0e470117);
                  }

                  return local5_3_m895ed98f0e470117;
               }

               local3_1_m895ed98f0e470117 = local5_3_m895ed98f0e470117;
            } else {
               local4_2_m895ed98f0e470117 = local5_3_m895ed98f0e470117;
            }
         }
      }

      private int getSatisfiedIndex(int arg0_m748cf244566fa306) {
         assert arg0_m748cf244566fa306 >= 0 && arg0_m748cf244566fa306 < this.ingredientCount;
         return this.satisfiedOffset() + arg0_m748cf244566fa306;
      }

      private void visitIngredient(int arg0_m17ebd32ec5414355) {
         this.data.set(this.getVisitedIngredientIndex(arg0_m17ebd32ec5414355));
      }

      private int visitedItemCount() {
         return this.itemCount;
      }

      private int satisfiedOffset() {
         return this.visitedItemOffset() + this.visitedItemCount();
      }

      public RecipePicker(List<? extends StackedContents.IngredientInfo<T>> arg1_mb7cf77c3679c7d1e) {
         this.ingredients = arg1_mb7cf77c3679c7d1e;
         this.ingredientCount = arg1_mb7cf77c3679c7d1e.size();
         this.items = StackedContents.this.getUniqueAvailableIngredientItems(arg1_mb7cf77c3679c7d1e);
         this.itemCount = this.items.size();
         this.data = new BitSet(this.visitedIngredientCount() + this.visitedItemCount() + this.satisfiedCount() + this.connectionCount() + this.residualCount());
         this.setInitialConnections();
      }

      private boolean isSatisfied(int arg0_m7b2314735ca20e2d) {
         return this.data.get(this.getSatisfiedIndex(arg0_m7b2314735ca20e2d));
      }

      private void setConnection(int arg0_mbf654b90511c5560, int arg1_mbf654b90511c5560) {
         this.data.set(this.getConnectionIndex(arg0_mbf654b90511c5560, arg1_mbf654b90511c5560));
      }

      private int residualOffset() {
         return this.connectionOffset() + this.connectionCount();
      }

      private void unassign(int arg0_meeafea170cb10656, int arg1_meeafea170cb10656) {
         int local3_1_meeafea170cb10656 = this.getResidualIndex(arg0_meeafea170cb10656, arg1_meeafea170cb10656);
         assert this.data.get(local3_1_meeafea170cb10656);
         this.data.clear(local3_1_meeafea170cb10656);
      }

      private void clearSatisfied() {
         this.clearRange(this.satisfiedOffset(), this.satisfiedCount());
      }

      private int satisfiedCount() {
         return this.ingredientCount;
      }

      private int visitedIngredientOffset() {
         return 0;
      }

      private void setInitialConnections() {
         for (int local1_1_mca6d8871dd59051d = 0; local1_1_mca6d8871dd59051d < this.ingredientCount; local1_1_mca6d8871dd59051d++) {
            StackedContents.IngredientInfo<T> local2_2_mca6d8871dd59051d = (StackedContents.IngredientInfo<T>)this.ingredients.get(local1_1_mca6d8871dd59051d);

            for (int local3_3_mca6d8871dd59051d = 0; local3_3_mca6d8871dd59051d < this.itemCount; local3_3_mca6d8871dd59051d++) {
               if (local2_2_mca6d8871dd59051d.acceptsItem(this.items.get(local3_3_mca6d8871dd59051d))) {
                  this.setConnection(local3_3_mca6d8871dd59051d, local1_1_mca6d8871dd59051d);
               }
            }
         }
      }

      private int visitedItemOffset() {
         return this.visitedIngredientOffset() + this.visitedIngredientCount();
      }

      private void clearAllVisited() {
         this.clearRange(this.visitedIngredientOffset(), this.visitedIngredientCount());
         this.clearRange(this.visitedItemOffset(), this.visitedItemCount());
      }

      private static boolean isPathIndexItem(int arg0_m074370068d47be0f) {
         return (arg0_m074370068d47be0f & 1) == 0;
      }

      private int connectionCount() {
         return this.ingredientCount * this.itemCount;
      }

      private void setSatisfied(int arg0_mdc2118d93f01f54d) {
         this.data.set(this.getSatisfiedIndex(arg0_mdc2118d93f01f54d));
      }

      private void visitItem(int arg0_m60380e696e48b2cd) {
         this.data.set(this.getVisitiedItemIndex(arg0_m60380e696e48b2cd));
      }

      public boolean tryPick(int arg0_me2b4c6b87f30a3ce, @Nullable StackedContents.Output<T> arg1_me2b4c6b87f30a3ce) {
         if (arg0_me2b4c6b87f30a3ce <= 0) {
            return true;
         }

         int local3_2_me2b4c6b87f30a3ce = 0;

         while (true) {
            IntList local4_3_me2b4c6b87f30a3ce = this.tryAssigningNewItem(arg0_me2b4c6b87f30a3ce);
            if (local4_3_me2b4c6b87f30a3ce == null) {
               boolean local5_6_me2b4c6b87f30a3ce = local3_2_me2b4c6b87f30a3ce == this.ingredientCount;
               boolean local6_9_me2b4c6b87f30a3ce = local5_6_me2b4c6b87f30a3ce && arg1_me2b4c6b87f30a3ce != null;
               this.clearAllVisited();
               this.clearSatisfied();

               for (int local7_10_me2b4c6b87f30a3ce = 0; local7_10_me2b4c6b87f30a3ce < this.ingredientCount; local7_10_me2b4c6b87f30a3ce++) {
                  for (int local8_11_me2b4c6b87f30a3ce = 0; local8_11_me2b4c6b87f30a3ce < this.itemCount; local8_11_me2b4c6b87f30a3ce++) {
                     if (this.isAssigned(local8_11_me2b4c6b87f30a3ce, local7_10_me2b4c6b87f30a3ce)) {
                        this.unassign(local8_11_me2b4c6b87f30a3ce, local7_10_me2b4c6b87f30a3ce);
                        StackedContents.this.put(this.items.get(local8_11_me2b4c6b87f30a3ce), arg0_me2b4c6b87f30a3ce);
                        if (local6_9_me2b4c6b87f30a3ce) {
                           arg1_me2b4c6b87f30a3ce.accept(this.items.get(local8_11_me2b4c6b87f30a3ce));
                        }
                        break;
                     }
                  }
               }

               assert this.data.get(this.residualOffset(), this.residualOffset() + this.residualCount()).isEmpty();
               return local5_6_me2b4c6b87f30a3ce;
            }

            int local5_17_me2b4c6b87f30a3ce = local4_3_me2b4c6b87f30a3ce.getInt(0);
            StackedContents.this.take(this.items.get(local5_17_me2b4c6b87f30a3ce), arg0_me2b4c6b87f30a3ce);
            int local6_18_me2b4c6b87f30a3ce = local4_3_me2b4c6b87f30a3ce.size() - 1;
            this.setSatisfied(local4_3_me2b4c6b87f30a3ce.getInt(local6_18_me2b4c6b87f30a3ce));
            local3_2_me2b4c6b87f30a3ce++;

            for (int local7_19_me2b4c6b87f30a3ce = 0; local7_19_me2b4c6b87f30a3ce < local4_3_me2b4c6b87f30a3ce.size() - 1; local7_19_me2b4c6b87f30a3ce++) {
               if (isPathIndexItem(local7_19_me2b4c6b87f30a3ce)) {
                  int local8_20_me2b4c6b87f30a3ce = local4_3_me2b4c6b87f30a3ce.getInt(local7_19_me2b4c6b87f30a3ce);
                  int local9_21_me2b4c6b87f30a3ce = local4_3_me2b4c6b87f30a3ce.getInt(local7_19_me2b4c6b87f30a3ce + 1);
                  this.assign(local8_20_me2b4c6b87f30a3ce, local9_21_me2b4c6b87f30a3ce);
               } else {
                  int local8_24_me2b4c6b87f30a3ce = local4_3_me2b4c6b87f30a3ce.getInt(local7_19_me2b4c6b87f30a3ce + 1);
                  int local9_25_me2b4c6b87f30a3ce = local4_3_me2b4c6b87f30a3ce.getInt(local7_19_me2b4c6b87f30a3ce);
                  this.unassign(local8_24_me2b4c6b87f30a3ce, local9_25_me2b4c6b87f30a3ce);
               }
            }
         }
      }

      private int residualCount() {
         return this.ingredientCount * this.itemCount;
      }

      private int getVisitiedItemIndex(int arg0_m4f46df647edc43b9) {
         assert arg0_m4f46df647edc43b9 >= 0 && arg0_m4f46df647edc43b9 < this.itemCount;
         return this.visitedItemOffset() + arg0_m4f46df647edc43b9;
      }

      private boolean hasVisitedIngredient(int arg0_m477a4646070388df) {
         return this.data.get(this.getVisitedIngredientIndex(arg0_m477a4646070388df));
      }

      private int getResidualIndex(int arg0_m8605b4b85d27f3d1, int arg1_m8605b4b85d27f3d1) {
         assert arg0_m8605b4b85d27f3d1 >= 0 && arg0_m8605b4b85d27f3d1 < this.itemCount;
         assert arg1_m8605b4b85d27f3d1 >= 0 && arg1_m8605b4b85d27f3d1 < this.ingredientCount;
         return this.residualOffset() + arg0_m8605b4b85d27f3d1 * this.ingredientCount + arg1_m8605b4b85d27f3d1;
      }

      @Nullable
      private IntList findNewItemAssignmentPath(int arg0_mf5bbd47a61e7bb15) {
         this.path.clear();
         this.visitItem(arg0_mf5bbd47a61e7bb15);
         this.path.add(arg0_mf5bbd47a61e7bb15);

         while (!this.path.isEmpty()) {
            int local2_2_mf5bbd47a61e7bb15 = this.path.size();
            if (isPathIndexItem(local2_2_mf5bbd47a61e7bb15 - 1)) {
               int local3_3_mf5bbd47a61e7bb15 = this.path.getInt(local2_2_mf5bbd47a61e7bb15 - 1);

               for (int local4_4_mf5bbd47a61e7bb15 = 0; local4_4_mf5bbd47a61e7bb15 < this.ingredientCount; local4_4_mf5bbd47a61e7bb15++) {
                  if (!this.hasVisitedIngredient(local4_4_mf5bbd47a61e7bb15)
                     && this.hasConnection(local3_3_mf5bbd47a61e7bb15, local4_4_mf5bbd47a61e7bb15)
                     && !this.isAssigned(local3_3_mf5bbd47a61e7bb15, local4_4_mf5bbd47a61e7bb15)) {
                     this.visitIngredient(local4_4_mf5bbd47a61e7bb15);
                     this.path.add(local4_4_mf5bbd47a61e7bb15);
                     break;
                  }
               }
            } else {
               int local3_8_mf5bbd47a61e7bb15 = this.path.getInt(local2_2_mf5bbd47a61e7bb15 - 1);
               if (!this.isSatisfied(local3_8_mf5bbd47a61e7bb15)) {
                  return this.path;
               }

               for (int local4_10_mf5bbd47a61e7bb15 = 0; local4_10_mf5bbd47a61e7bb15 < this.itemCount; local4_10_mf5bbd47a61e7bb15++) {
                  if (!this.hasVisitedItem(local4_10_mf5bbd47a61e7bb15) && this.isAssigned(local4_10_mf5bbd47a61e7bb15, local3_8_mf5bbd47a61e7bb15)) {
                     assert this.hasConnection(local4_10_mf5bbd47a61e7bb15, local3_8_mf5bbd47a61e7bb15);
                     this.visitItem(local4_10_mf5bbd47a61e7bb15);
                     this.path.add(local4_10_mf5bbd47a61e7bb15);
                     break;
                  }
               }
            }

            int local3_14_mf5bbd47a61e7bb15 = this.path.size();
            if (local3_14_mf5bbd47a61e7bb15 == local2_2_mf5bbd47a61e7bb15) {
               this.path.removeInt(local3_14_mf5bbd47a61e7bb15 - 1);
            }
         }

         return null;
      }
   }
}
