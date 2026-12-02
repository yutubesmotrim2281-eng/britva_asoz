package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List.ListType;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import org.slf4j.Logger;

public class TrappedChestBlockEntityFix extends DataFix {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int SIZE = 4096;
   private static final short SIZE_BITS = 12;

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_me15c899d105a7a90 = this.getOutputSchema().getType(References.CHUNK);
      Type<?> local2_2_me15c899d105a7a90 = local1_1_me15c899d105a7a90.findFieldType("Level");
      if (local2_2_me15c899d105a7a90.findFieldType("TileEntities") instanceof ListType<?> local3_3_me15c899d105a7a90) {
         OpticFinder var11 = DSL.fieldFinder("TileEntities", local3_3_me15c899d105a7a90);
         Type<?> local5_7_me15c899d105a7a90 = this.getInputSchema().getType(References.CHUNK);
         OpticFinder<?> local6_8_me15c899d105a7a90 = local5_7_me15c899d105a7a90.findField("Level");
         OpticFinder<?> local7_9_me15c899d105a7a90 = local6_8_me15c899d105a7a90.type().findField("Sections");
         Type<?> local8_10_me15c899d105a7a90 = local7_9_me15c899d105a7a90.type();
         if (!(local8_10_me15c899d105a7a90 instanceof ListType)) {
            throw new IllegalStateException("Expecting sections to be a list.");
         }

         Type<?> local9_12_me15c899d105a7a90 = ((ListType)local8_10_me15c899d105a7a90).getElement();
         OpticFinder<?> local10_13_me15c899d105a7a90 = DSL.typeFinder(local9_12_me15c899d105a7a90);
         return TypeRewriteRule.seq(
            new AddNewChoices(this.getOutputSchema(), "AddTrappedChestFix", References.BLOCK_ENTITY).makeRule(),
            this.fixTypeEverywhereTyped(
               "Trapped Chest fix",
               local5_7_me15c899d105a7a90,
               arg4_m7ae94cbb2994f58b -> arg4_m7ae94cbb2994f58b.updateTyped(
                  local6_8_me15c899d105a7a90,
                  arg3_me765818e100dcfaa -> {
                     Optional<? extends Typed<?>> local5_1_me765818e100dcfaa = arg3_me765818e100dcfaa.getOptionalTyped(local7_9_me15c899d105a7a90);
                     if (local5_1_me765818e100dcfaa.isEmpty()) {
                        return arg3_me765818e100dcfaa;
                     }

                     List<? extends Typed<?>> local6_3_me765818e100dcfaa = local5_1_me765818e100dcfaa.get().getAllTyped(local10_13_me15c899d105a7a90);
                     IntSet local7_4_me765818e100dcfaa = new IntOpenHashSet();

                     for (Typed<?> local9_6_me765818e100dcfaa : local6_3_me765818e100dcfaa) {
                        TrappedChestBlockEntityFix.TrappedChestSection local10_7_me765818e100dcfaa = new TrappedChestBlockEntityFix.TrappedChestSection(
                           local9_6_me765818e100dcfaa, this.getInputSchema()
                        );
                        if (!local10_7_me765818e100dcfaa.isSkippable()) {
                           for (int local11_8_me765818e100dcfaa = 0; local11_8_me765818e100dcfaa < 4096; local11_8_me765818e100dcfaa++) {
                              int local12_9_me765818e100dcfaa = local10_7_me765818e100dcfaa.getBlock(local11_8_me765818e100dcfaa);
                              if (local10_7_me765818e100dcfaa.isTrappedChest(local12_9_me765818e100dcfaa)) {
                                 local7_4_me765818e100dcfaa.add(local10_7_me765818e100dcfaa.getIndex() << 12 | local11_8_me765818e100dcfaa);
                              }
                           }
                        }
                     }

                     Dynamic<?> local8_13_me765818e100dcfaa = arg3_me765818e100dcfaa.get(DSL.remainderFinder());
                     int local9_14_me765818e100dcfaa = local8_13_me765818e100dcfaa.get("xPos").asInt(0);
                     int local10_15_me765818e100dcfaa = local8_13_me765818e100dcfaa.get("zPos").asInt(0);
                     TaggedChoiceType<String> local11_16_me765818e100dcfaa = (TaggedChoiceType<String>)this.getInputSchema()
                        .findChoiceType(References.BLOCK_ENTITY);
                     return arg3_me765818e100dcfaa.updateTyped(
                        var11,
                        arg4_m43bee3d76936fdd5 -> arg4_m43bee3d76936fdd5.updateTyped(
                           local11_16_me765818e100dcfaa.finder(),
                           arg4_m1cde57cfa92a6512 -> {
                              Dynamic<?> local5_1_m1cde57cfa92a6512 = arg4_m1cde57cfa92a6512.getOrCreate(DSL.remainderFinder());
                              int local6_2_m1cde57cfa92a6512 = local5_1_m1cde57cfa92a6512.get("x").asInt(0) - (local9_14_me765818e100dcfaa << 4);
                              int local7_3_m1cde57cfa92a6512 = local5_1_m1cde57cfa92a6512.get("y").asInt(0);
                              int local8_4_m1cde57cfa92a6512 = local5_1_m1cde57cfa92a6512.get("z").asInt(0) - (local10_15_me765818e100dcfaa << 4);
                              return local7_4_me765818e100dcfaa.contains(
                                    LeavesFix.getIndex(local6_2_m1cde57cfa92a6512, local7_3_m1cde57cfa92a6512, local8_4_m1cde57cfa92a6512)
                                 )
                                 ? arg4_m1cde57cfa92a6512.update(
                                    local11_16_me765818e100dcfaa.finder(),
                                    arg0_mdff28c03f26a27bc -> arg0_mdff28c03f26a27bc.mapFirst(arg0_m891c3d83b7912be6 -> {
                                       if (!Objects.equals(arg0_m891c3d83b7912be6, "minecraft:chest")) {
                                          LOGGER.warn("Block Entity was expected to be a chest");
                                       }

                                       return "minecraft:trapped_chest";
                                    })
                                 )
                                 : arg4_m1cde57cfa92a6512;
                           }
                        )
                     );
                  }
               )
            )
         );
      } else {
         throw new IllegalStateException("Tile entity type is not a list type.");
      }
   }

   public TrappedChestBlockEntityFix(Schema arg0_mf662b75cb10719ba, boolean arg1_mf662b75cb10719ba) {
      super(arg0_mf662b75cb10719ba, arg1_mf662b75cb10719ba);
   }

   public static final class TrappedChestSection extends LeavesFix.Section {
      @Nullable
      private IntSet chestIds;

      @Override
      protected boolean skippable() {
         this.chestIds = new IntOpenHashSet();

         for (int local1_1_m8ec207ebfc0bf09a = 0; local1_1_m8ec207ebfc0bf09a < this.palette.size(); local1_1_m8ec207ebfc0bf09a++) {
            Dynamic<?> local2_2_m8ec207ebfc0bf09a = this.palette.get(local1_1_m8ec207ebfc0bf09a);
            String local3_3_m8ec207ebfc0bf09a = local2_2_m8ec207ebfc0bf09a.get("Name").asString("");
            if (Objects.equals(local3_3_m8ec207ebfc0bf09a, "minecraft:trapped_chest")) {
               this.chestIds.add(local1_1_m8ec207ebfc0bf09a);
            }
         }

         return this.chestIds.isEmpty();
      }

      public boolean isTrappedChest(int arg0_m286bf4ea9bd3d4c4) {
         return this.chestIds.contains(arg0_m286bf4ea9bd3d4c4);
      }

      public TrappedChestSection(Typed<?> arg0_m59a8f7c404bdfd3e, Schema arg1_m59a8f7c404bdfd3e) {
         super(arg0_m59a8f7c404bdfd3e, arg1_m59a8f7c404bdfd3e);
      }
   }
}
