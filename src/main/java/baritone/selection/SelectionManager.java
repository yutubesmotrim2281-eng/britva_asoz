package baritone.selection;

import baritone.Baritone;
import baritone.api.selection.ISelection;
import baritone.api.selection.ISelectionManager;
import baritone.api.utils.BetterBlockPos;
import java.util.LinkedList;
import java.util.ListIterator;
import net.minecraft.core.Direction;

public class SelectionManager implements ISelectionManager {
   private final LinkedList<ISelection> selections = new LinkedList<>();
   private ISelection[] selectionsArr = new ISelection[0];

   @Override
   public synchronized ISelection expand(ISelection arg0_mb3c6541ddde45a65, Direction arg1_mb3c6541ddde45a65, int arg2_mb3c6541ddde45a65) {
      ListIterator<ISelection> local4_1_mb3c6541ddde45a65 = this.selections.listIterator();

      while (local4_1_mb3c6541ddde45a65.hasNext()) {
         ISelection local5_2_mb3c6541ddde45a65 = local4_1_mb3c6541ddde45a65.next();
         if (local5_2_mb3c6541ddde45a65 == arg0_mb3c6541ddde45a65) {
            local4_1_mb3c6541ddde45a65.remove();
            local4_1_mb3c6541ddde45a65.add(local5_2_mb3c6541ddde45a65.expand(arg1_mb3c6541ddde45a65, arg2_mb3c6541ddde45a65));
            this.resetSelectionsArr();
            return local4_1_mb3c6541ddde45a65.previous();
         }
      }

      return null;
   }

   @Override
   public synchronized ISelection removeSelection(ISelection arg0_m7a6eaac5a29a14ef) {
      this.selections.remove(arg0_m7a6eaac5a29a14ef);
      this.resetSelectionsArr();
      return arg0_m7a6eaac5a29a14ef;
   }

   @Override
   public synchronized ISelection contract(ISelection arg0_m429463aa4d31a2c5, Direction arg1_m429463aa4d31a2c5, int arg2_m429463aa4d31a2c5) {
      ListIterator<ISelection> local4_1_m429463aa4d31a2c5 = this.selections.listIterator();

      while (local4_1_m429463aa4d31a2c5.hasNext()) {
         ISelection local5_2_m429463aa4d31a2c5 = local4_1_m429463aa4d31a2c5.next();
         if (local5_2_m429463aa4d31a2c5 == arg0_m429463aa4d31a2c5) {
            local4_1_m429463aa4d31a2c5.remove();
            local4_1_m429463aa4d31a2c5.add(local5_2_m429463aa4d31a2c5.contract(arg1_m429463aa4d31a2c5, arg2_m429463aa4d31a2c5));
            this.resetSelectionsArr();
            return local4_1_m429463aa4d31a2c5.previous();
         }
      }

      return null;
   }

   @Override
   public ISelection getLastSelection() {
      return this.selections.peekLast();
   }

   private void resetSelectionsArr() {
      this.selectionsArr = this.selections.toArray(new ISelection[0]);
   }

   @Override
   public synchronized ISelection getOnlySelection() {
      return this.selections.size() == 1 ? this.selections.peekFirst() : null;
   }

   @Override
   public ISelection addSelection(BetterBlockPos arg0_mf61166e3327015e6, BetterBlockPos arg1_mf61166e3327015e6) {
      return this.addSelection(new Selection(arg0_mf61166e3327015e6, arg1_mf61166e3327015e6));
   }

   @Override
   public ISelection[] getSelections() {
      return this.selectionsArr;
   }

   @Override
   public synchronized ISelection addSelection(ISelection arg0_m3f65f1e65a8cef48) {
      this.selections.add(arg0_m3f65f1e65a8cef48);
      this.resetSelectionsArr();
      return arg0_m3f65f1e65a8cef48;
   }

   @Override
   public synchronized ISelection shift(ISelection arg0_m33f6632f7291b55f, Direction arg1_m33f6632f7291b55f, int arg2_m33f6632f7291b55f) {
      ListIterator<ISelection> local4_1_m33f6632f7291b55f = this.selections.listIterator();

      while (local4_1_m33f6632f7291b55f.hasNext()) {
         ISelection local5_2_m33f6632f7291b55f = local4_1_m33f6632f7291b55f.next();
         if (local5_2_m33f6632f7291b55f == arg0_m33f6632f7291b55f) {
            local4_1_m33f6632f7291b55f.remove();
            local4_1_m33f6632f7291b55f.add(local5_2_m33f6632f7291b55f.shift(arg1_m33f6632f7291b55f, arg2_m33f6632f7291b55f));
            this.resetSelectionsArr();
            return local4_1_m33f6632f7291b55f.previous();
         }
      }

      return null;
   }

   @Override
   public synchronized ISelection[] removeAllSelections() {
      ISelection[] local1_1_mc3c4db3745b4e164 = this.getSelections();
      this.selections.clear();
      this.resetSelectionsArr();
      return local1_1_mc3c4db3745b4e164;
   }

   public SelectionManager(Baritone arg0_m69882fbb2ebf058e) {
      new SelectionRenderer(arg0_m69882fbb2ebf058e, this);
   }
}
