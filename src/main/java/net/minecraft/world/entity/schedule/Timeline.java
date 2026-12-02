package net.minecraft.world.entity.schedule;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import java.util.Collection;
import java.util.List;

public class Timeline {
   private final List<Keyframe> keyframes = Lists.newArrayList();
   private int previousIndex;

   public ImmutableList<Keyframe> getKeyframes() {
      return ImmutableList.copyOf(this.keyframes);
   }

   private void sortAndDeduplicateKeyframes() {
      Int2ObjectSortedMap<Keyframe> local1_1_mbad5bc3507cf5684 = new Int2ObjectAVLTreeMap<>();
      this.keyframes.forEach(arg1_mee14b75f14a424b0 -> local1_1_mbad5bc3507cf5684.put(arg1_mee14b75f14a424b0.getTimeStamp(), arg1_mee14b75f14a424b0));
      this.keyframes.clear();
      this.keyframes.addAll(local1_1_mbad5bc3507cf5684.values());
      this.previousIndex = 0;
   }

   public Timeline addKeyframe(int arg0_m240ff5104edfc42f, float arg1_m240ff5104edfc42f) {
      this.keyframes.add(new Keyframe(arg0_m240ff5104edfc42f, arg1_m240ff5104edfc42f));
      this.sortAndDeduplicateKeyframes();
      return this;
   }

   public Timeline addKeyframes(Collection<Keyframe> arg0_m5e8fe26ce272b7d6) {
      this.keyframes.addAll(arg0_m5e8fe26ce272b7d6);
      this.sortAndDeduplicateKeyframes();
      return this;
   }

   public float getValueAt(int arg0_m6bf9ef92d3667c1c) {
      if (this.keyframes.size() <= 0) {
         return 0.0F;
      }

      Keyframe local2_2_m6bf9ef92d3667c1c = this.keyframes.get(this.previousIndex);
      Keyframe local3_3_m6bf9ef92d3667c1c = this.keyframes.get(this.keyframes.size() - 1);
      boolean local4_6_m6bf9ef92d3667c1c = arg0_m6bf9ef92d3667c1c < local2_2_m6bf9ef92d3667c1c.getTimeStamp();
      int local5_9_m6bf9ef92d3667c1c = local4_6_m6bf9ef92d3667c1c ? 0 : this.previousIndex;
      float local6_12_m6bf9ef92d3667c1c = local4_6_m6bf9ef92d3667c1c ? local3_3_m6bf9ef92d3667c1c.getValue() : local2_2_m6bf9ef92d3667c1c.getValue();

      for (int local7_13_m6bf9ef92d3667c1c = local5_9_m6bf9ef92d3667c1c; local7_13_m6bf9ef92d3667c1c < this.keyframes.size(); local7_13_m6bf9ef92d3667c1c++) {
         Keyframe local8_14_m6bf9ef92d3667c1c = this.keyframes.get(local7_13_m6bf9ef92d3667c1c);
         if (local8_14_m6bf9ef92d3667c1c.getTimeStamp() > arg0_m6bf9ef92d3667c1c) {
            break;
         }

         this.previousIndex = local7_13_m6bf9ef92d3667c1c;
         local6_12_m6bf9ef92d3667c1c = local8_14_m6bf9ef92d3667c1c.getValue();
      }

      return local6_12_m6bf9ef92d3667c1c;
   }
}
