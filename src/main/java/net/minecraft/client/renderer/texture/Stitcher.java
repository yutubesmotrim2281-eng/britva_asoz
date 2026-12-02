package net.minecraft.client.renderer.texture;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Stitcher<T extends Stitcher.Entry> {
   private static final Comparator<Stitcher.Holder<?>> HOLDER_COMPARATOR = Comparator.<Stitcher.Holder<?>, Integer>comparing(
         arg0_m8f1cfc2ae8f31d90 -> -arg0_m8f1cfc2ae8f31d90.height
      )
      .thenComparing(arg0_ma92ef3a7a7554552 -> -arg0_ma92ef3a7a7554552.width)
      .thenComparing(arg0_md013b06dd52461a4 -> arg0_md013b06dd52461a4.entry.name());
   private final int mipLevel;
   private final List<Stitcher.Holder<T>> texturesToBeStitched = new ArrayList<>();
   private final List<Stitcher.Region<T>> storage = new ArrayList<>();
   private int storageX;
   private int storageY;
   private final int maxWidth;
   private final int maxHeight;

   public int getHeight() {
      return this.storageY;
   }

   public void gatherSprites(Stitcher.SpriteLoader<T> arg0_m0bb183d33ad23030) {
      for (Stitcher.Region<T> local3_2_m0bb183d33ad23030 : this.storage) {
         local3_2_m0bb183d33ad23030.walk(arg0_m0bb183d33ad23030);
      }
   }

   static int smallestFittingMinTexel(int arg0_m15f8589856d6be61, int arg1_m15f8589856d6be61) {
      return (arg0_m15f8589856d6be61 >> arg1_m15f8589856d6be61) + ((arg0_m15f8589856d6be61 & (1 << arg1_m15f8589856d6be61) - 1) == 0 ? 0 : 1)
         << arg1_m15f8589856d6be61;
   }

   public void registerSprite(T arg0_m6a7fcbbd63aa3c0b) {
      Stitcher.Holder<T> local2_1_m6a7fcbbd63aa3c0b = new Stitcher.Holder<>(arg0_m6a7fcbbd63aa3c0b, this.mipLevel);
      this.texturesToBeStitched.add(local2_1_m6a7fcbbd63aa3c0b);
   }

   public int getWidth() {
      return this.storageX;
   }

   private boolean addToStorage(Stitcher.Holder<T> arg0_m83c752db317068e3) {
      for (Stitcher.Region<T> local3_2_m83c752db317068e3 : this.storage) {
         if (local3_2_m83c752db317068e3.add(arg0_m83c752db317068e3)) {
            return true;
         }
      }

      return this.expand(arg0_m83c752db317068e3);
   }

   private boolean expand(Stitcher.Holder<T> arg0_m874104f15065d6ad) {
      int local2_1_m874104f15065d6ad = Mth.smallestEncompassingPowerOfTwo(this.storageX);
      int local3_2_m874104f15065d6ad = Mth.smallestEncompassingPowerOfTwo(this.storageY);
      int local4_3_m874104f15065d6ad = Mth.smallestEncompassingPowerOfTwo(this.storageX + arg0_m874104f15065d6ad.width);
      int local5_4_m874104f15065d6ad = Mth.smallestEncompassingPowerOfTwo(this.storageY + arg0_m874104f15065d6ad.height);
      boolean local6_7_m874104f15065d6ad = local4_3_m874104f15065d6ad <= this.maxWidth;
      boolean local7_10_m874104f15065d6ad = local5_4_m874104f15065d6ad <= this.maxHeight;
      if (!local6_7_m874104f15065d6ad && !local7_10_m874104f15065d6ad) {
         return false;
      }

      boolean local8_14_m874104f15065d6ad = local6_7_m874104f15065d6ad && local2_1_m874104f15065d6ad != local4_3_m874104f15065d6ad;
      boolean local9_17_m874104f15065d6ad = local7_10_m874104f15065d6ad && local3_2_m874104f15065d6ad != local5_4_m874104f15065d6ad;
      boolean local10_18_m874104f15065d6ad;
      if (local8_14_m874104f15065d6ad ^ local9_17_m874104f15065d6ad) {
         local10_18_m874104f15065d6ad = local8_14_m874104f15065d6ad;
      } else {
         local10_18_m874104f15065d6ad = local6_7_m874104f15065d6ad && local2_1_m874104f15065d6ad <= local3_2_m874104f15065d6ad;
      }

      Stitcher.Region<T> local11_24_m874104f15065d6ad;
      if (local10_18_m874104f15065d6ad) {
         if (this.storageY == 0) {
            this.storageY = local5_4_m874104f15065d6ad;
         }

         local11_24_m874104f15065d6ad = new Stitcher.Region<>(this.storageX, 0, local4_3_m874104f15065d6ad - this.storageX, this.storageY);
         this.storageX = local4_3_m874104f15065d6ad;
      } else {
         local11_24_m874104f15065d6ad = new Stitcher.Region<>(0, this.storageY, this.storageX, local5_4_m874104f15065d6ad - this.storageY);
         this.storageY = local5_4_m874104f15065d6ad;
      }

      local11_24_m874104f15065d6ad.add(arg0_m874104f15065d6ad);
      this.storage.add(local11_24_m874104f15065d6ad);
      return true;
   }

   public void stitch() {
      List<Stitcher.Holder<T>> local1_1_m3aa9cbe703b6eec6 = new ArrayList<>(this.texturesToBeStitched);
      local1_1_m3aa9cbe703b6eec6.sort(HOLDER_COMPARATOR);

      for (Stitcher.Holder<T> local3_3_m3aa9cbe703b6eec6 : local1_1_m3aa9cbe703b6eec6) {
         if (!this.addToStorage(local3_3_m3aa9cbe703b6eec6)) {
            throw new StitcherException(
               local3_3_m3aa9cbe703b6eec6.entry,
               local1_1_m3aa9cbe703b6eec6.stream().map(arg0_m5e3fac52a50153f8 -> arg0_m5e3fac52a50153f8.entry).collect(ImmutableList.toImmutableList())
            );
         }
      }
   }

   public Stitcher(int arg0_m34a2b8dc17510169, int arg1_m34a2b8dc17510169, int arg2_m34a2b8dc17510169) {
      this.mipLevel = arg2_m34a2b8dc17510169;
      this.maxWidth = arg0_m34a2b8dc17510169;
      this.maxHeight = arg1_m34a2b8dc17510169;
   }

   @OnlyIn(Dist.CLIENT)
   public interface Entry {
      int height();

      int width();

      ResourceLocation name();
   }

   @OnlyIn(Dist.CLIENT)
   record Holder<T extends Stitcher.Entry>(T entry, int width, int height) {
      public Holder(T arg0_mbad576b395542458, int arg1_mbad576b395542458) {
         this(
            arg0_mbad576b395542458,
            Stitcher.smallestFittingMinTexel(arg0_mbad576b395542458.width(), arg1_mbad576b395542458),
            Stitcher.smallestFittingMinTexel(arg0_mbad576b395542458.height(), arg1_mbad576b395542458)
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Region<T extends Stitcher.Entry> {
      private final int originX;
      private final int originY;
      private final int width;
      private final int height;
      @Nullable
      private List<Stitcher.Region<T>> subSlots;
      @Nullable
      private Stitcher.Holder<T> holder;

      public void walk(Stitcher.SpriteLoader<T> arg0_m1832db9953a0411f) {
         if (this.holder != null) {
            arg0_m1832db9953a0411f.load(this.holder.entry, this.getX(), this.getY());
         } else if (this.subSlots != null) {
            for (Stitcher.Region<T> local3_3_m1832db9953a0411f : this.subSlots) {
               local3_3_m1832db9953a0411f.walk(arg0_m1832db9953a0411f);
            }
         }
      }

      public int getX() {
         return this.originX;
      }

      public int getY() {
         return this.originY;
      }

      public Region(int arg0_m9fc51677dce09b83, int arg1_m9fc51677dce09b83, int arg2_m9fc51677dce09b83, int arg3_m9fc51677dce09b83) {
         this.originX = arg0_m9fc51677dce09b83;
         this.originY = arg1_m9fc51677dce09b83;
         this.width = arg2_m9fc51677dce09b83;
         this.height = arg3_m9fc51677dce09b83;
      }

      @Override
      public String toString() {
         return "Slot{originX="
            + this.originX
            + ", originY="
            + this.originY
            + ", width="
            + this.width
            + ", height="
            + this.height
            + ", texture="
            + this.holder
            + ", subSlots="
            + this.subSlots
            + "}";
      }

      public boolean add(Stitcher.Holder<T> arg0_mea5cf443a2200829) {
         if (this.holder != null) {
            return false;
         }

         int local2_2_mea5cf443a2200829 = arg0_mea5cf443a2200829.width;
         int local3_3_mea5cf443a2200829 = arg0_mea5cf443a2200829.height;
         if (local2_2_mea5cf443a2200829 <= this.width && local3_3_mea5cf443a2200829 <= this.height) {
            if (local2_2_mea5cf443a2200829 == this.width && local3_3_mea5cf443a2200829 == this.height) {
               this.holder = arg0_mea5cf443a2200829;
               return true;
            }

            if (this.subSlots == null) {
               this.subSlots = new ArrayList<>(1);
               this.subSlots.add(new Stitcher.Region<>(this.originX, this.originY, local2_2_mea5cf443a2200829, local3_3_mea5cf443a2200829));
               int local4_5_mea5cf443a2200829 = this.width - local2_2_mea5cf443a2200829;
               int local5_6_mea5cf443a2200829 = this.height - local3_3_mea5cf443a2200829;
               if (local5_6_mea5cf443a2200829 > 0 && local4_5_mea5cf443a2200829 > 0) {
                  int local6_7_mea5cf443a2200829 = Math.max(this.height, local4_5_mea5cf443a2200829);
                  int local7_8_mea5cf443a2200829 = Math.max(this.width, local5_6_mea5cf443a2200829);
                  if (local6_7_mea5cf443a2200829 >= local7_8_mea5cf443a2200829) {
                     this.subSlots
                        .add(
                           new Stitcher.Region<>(
                              this.originX, this.originY + local3_3_mea5cf443a2200829, local2_2_mea5cf443a2200829, local5_6_mea5cf443a2200829
                           )
                        );
                     this.subSlots.add(new Stitcher.Region<>(this.originX + local2_2_mea5cf443a2200829, this.originY, local4_5_mea5cf443a2200829, this.height));
                  } else {
                     this.subSlots
                        .add(
                           new Stitcher.Region<>(
                              this.originX + local2_2_mea5cf443a2200829, this.originY, local4_5_mea5cf443a2200829, local3_3_mea5cf443a2200829
                           )
                        );
                     this.subSlots.add(new Stitcher.Region<>(this.originX, this.originY + local3_3_mea5cf443a2200829, this.width, local5_6_mea5cf443a2200829));
                  }
               } else if (local4_5_mea5cf443a2200829 == 0) {
                  this.subSlots
                     .add(
                        new Stitcher.Region<>(this.originX, this.originY + local3_3_mea5cf443a2200829, local2_2_mea5cf443a2200829, local5_6_mea5cf443a2200829)
                     );
               } else if (local5_6_mea5cf443a2200829 == 0) {
                  this.subSlots
                     .add(
                        new Stitcher.Region<>(this.originX + local2_2_mea5cf443a2200829, this.originY, local4_5_mea5cf443a2200829, local3_3_mea5cf443a2200829)
                     );
               }
            }

            for (Stitcher.Region<T> local5_15_mea5cf443a2200829 : this.subSlots) {
               if (local5_15_mea5cf443a2200829.add(arg0_mea5cf443a2200829)) {
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface SpriteLoader<T extends Stitcher.Entry> {
      void load(T var1, int var2, int var3);
   }
}
