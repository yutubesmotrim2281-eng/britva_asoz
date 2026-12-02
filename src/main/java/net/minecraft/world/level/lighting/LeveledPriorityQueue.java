package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;

public class LeveledPriorityQueue {
   private final int levelCount;
   private final LongLinkedOpenHashSet[] queues;
   private int firstQueuedLevel;

   public void dequeue(long arg0_mbb52a3542fd836ba, int arg1_mbb52a3542fd836ba, int arg2_mbb52a3542fd836ba) {
      LongLinkedOpenHashSet local5_1_mbb52a3542fd836ba = this.queues[arg1_mbb52a3542fd836ba];
      local5_1_mbb52a3542fd836ba.remove(arg0_mbb52a3542fd836ba);
      if (local5_1_mbb52a3542fd836ba.isEmpty() && this.firstQueuedLevel == arg1_mbb52a3542fd836ba) {
         this.checkFirstQueuedLevel(arg2_mbb52a3542fd836ba);
      }
   }

   public long removeFirstLong() {
      LongLinkedOpenHashSet local1_1_mfce22bd522eaf493 = this.queues[this.firstQueuedLevel];
      long local2_2_mfce22bd522eaf493 = local1_1_mfce22bd522eaf493.removeFirstLong();
      if (local1_1_mfce22bd522eaf493.isEmpty()) {
         this.checkFirstQueuedLevel(this.levelCount);
      }

      return local2_2_mfce22bd522eaf493;
   }

   private void checkFirstQueuedLevel(int arg0_m2589bdf8d2a95fc1) {
      int local2_1_m2589bdf8d2a95fc1 = this.firstQueuedLevel;
      this.firstQueuedLevel = arg0_m2589bdf8d2a95fc1;

      for (int local3_2_m2589bdf8d2a95fc1 = local2_1_m2589bdf8d2a95fc1 + 1; local3_2_m2589bdf8d2a95fc1 < arg0_m2589bdf8d2a95fc1; local3_2_m2589bdf8d2a95fc1++) {
         if (!this.queues[local3_2_m2589bdf8d2a95fc1].isEmpty()) {
            this.firstQueuedLevel = local3_2_m2589bdf8d2a95fc1;
            break;
         }
      }
   }

   public void enqueue(long arg0_mbd82d0ed6875e8c1, int arg1_mbd82d0ed6875e8c1) {
      this.queues[arg1_mbd82d0ed6875e8c1].add(arg0_mbd82d0ed6875e8c1);
      if (this.firstQueuedLevel > arg1_mbd82d0ed6875e8c1) {
         this.firstQueuedLevel = arg1_mbd82d0ed6875e8c1;
      }
   }

   public LeveledPriorityQueue(int arg0_m2e7b16b226e25078, final int arg1_m2e7b16b226e25078) {
      this.levelCount = arg0_m2e7b16b226e25078;
      this.queues = new LongLinkedOpenHashSet[arg0_m2e7b16b226e25078];

      for (int local3_1_m2e7b16b226e25078 = 0; local3_1_m2e7b16b226e25078 < arg0_m2e7b16b226e25078; local3_1_m2e7b16b226e25078++) {
         this.queues[local3_1_m2e7b16b226e25078] = new LongLinkedOpenHashSet(arg1_m2e7b16b226e25078, 0.5F) {
            @Override
            protected void rehash(int arg0_m8403736a6aa99e0c) {
               if (arg0_m8403736a6aa99e0c > arg1_m2e7b16b226e25078) {
                  super.rehash(arg0_m8403736a6aa99e0c);
               }
            }
         };
      }

      this.firstQueuedLevel = arg0_m2e7b16b226e25078;
   }

   public boolean isEmpty() {
      return this.firstQueuedLevel >= this.levelCount;
   }
}
