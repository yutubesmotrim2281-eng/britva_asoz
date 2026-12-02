package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Streams;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.datafix.ComponentDataFixUtils;

public class BlockEntitySignDoubleSidedEditableTextFix extends NamedEntityFix {
   public static final String FILTERED_CORRECT = "_filtered_correct";
   private static final String DEFAULT_COLOR = "black";

   private static <T> Dynamic<T> createEmptyLines(Dynamic<T> arg0_m492e3cd8e1997e8f) {
      Dynamic<T> local1_1_m492e3cd8e1997e8f = ComponentDataFixUtils.createEmptyComponent(arg0_m492e3cd8e1997e8f.getOps());
      return arg0_m492e3cd8e1997e8f.createList(
         Stream.of(local1_1_m492e3cd8e1997e8f, local1_1_m492e3cd8e1997e8f, local1_1_m492e3cd8e1997e8f, local1_1_m492e3cd8e1997e8f)
      );
   }

   private static <T> Dynamic<T> createDefaultText(Dynamic<T> arg0_mc409c4fb30284a4e) {
      return arg0_mc409c4fb30284a4e.emptyMap()
         .set("messages", createEmptyLines(arg0_mc409c4fb30284a4e))
         .set("color", arg0_mc409c4fb30284a4e.createString("black"))
         .set("has_glowing_text", arg0_mc409c4fb30284a4e.createBoolean(false));
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m5785c63b1bbc82d7) {
      return arg0_m5785c63b1bbc82d7.update(DSL.remainderFinder(), BlockEntitySignDoubleSidedEditableTextFix::fixTag);
   }

   private static <T> Stream<Optional<Dynamic<T>>> getLines(Dynamic<T> arg0_m45dadb2b3a56e51d, String arg1_m45dadb2b3a56e51d) {
      return Stream.of(
         arg0_m45dadb2b3a56e51d.get(arg1_m45dadb2b3a56e51d + "1").result(),
         arg0_m45dadb2b3a56e51d.get(arg1_m45dadb2b3a56e51d + "2").result(),
         arg0_m45dadb2b3a56e51d.get(arg1_m45dadb2b3a56e51d + "3").result(),
         arg0_m45dadb2b3a56e51d.get(arg1_m45dadb2b3a56e51d + "4").result()
      );
   }

   public BlockEntitySignDoubleSidedEditableTextFix(Schema arg0_m000bedf060edfa2b, String arg1_m000bedf060edfa2b, String arg2_m000bedf060edfa2b) {
      super(arg0_m000bedf060edfa2b, false, arg1_m000bedf060edfa2b, References.BLOCK_ENTITY, arg2_m000bedf060edfa2b);
   }

   private static <T> Dynamic<T> fixTag(Dynamic<T> arg0_m9865caa3d5dbbdb1) {
      return arg0_m9865caa3d5dbbdb1.set("front_text", fixFrontTextTag(arg0_m9865caa3d5dbbdb1))
         .set("back_text", createDefaultText(arg0_m9865caa3d5dbbdb1))
         .set("is_waxed", arg0_m9865caa3d5dbbdb1.createBoolean(false));
   }

   private static <T> Dynamic<T> fixFrontTextTag(Dynamic<T> arg0_m857a96dcd0ac4753) {
      Dynamic<T> local1_1_m857a96dcd0ac4753 = ComponentDataFixUtils.createEmptyComponent(arg0_m857a96dcd0ac4753.getOps());
      List<Dynamic<T>> local2_2_m857a96dcd0ac4753 = getLines(arg0_m857a96dcd0ac4753, "Text")
         .map(arg1_m275e0b3b8be3bb3a -> arg1_m275e0b3b8be3bb3a.orElse(local1_1_m857a96dcd0ac4753))
         .toList();
      Dynamic<T> local3_3_m857a96dcd0ac4753 = arg0_m857a96dcd0ac4753.emptyMap()
         .set("messages", arg0_m857a96dcd0ac4753.createList(local2_2_m857a96dcd0ac4753.stream()))
         .set("color", arg0_m857a96dcd0ac4753.get("Color").result().orElse(arg0_m857a96dcd0ac4753.createString("black")))
         .set("has_glowing_text", arg0_m857a96dcd0ac4753.get("GlowingText").result().orElse(arg0_m857a96dcd0ac4753.createBoolean(false)))
         .set("_filtered_correct", arg0_m857a96dcd0ac4753.createBoolean(true));
      List<Optional<Dynamic<T>>> local4_4_m857a96dcd0ac4753 = getLines(arg0_m857a96dcd0ac4753, "FilteredText").toList();
      if (local4_4_m857a96dcd0ac4753.stream().anyMatch(Optional::isPresent)) {
         local3_3_m857a96dcd0ac4753 = local3_3_m857a96dcd0ac4753.set(
            "filtered_messages",
            arg0_m857a96dcd0ac4753.createList(Streams.mapWithIndex(local4_4_m857a96dcd0ac4753.stream(), (arg1_m1da85ec2b3d11b16, arg2_m1da85ec2b3d11b16) -> {
               Dynamic<T> local4_1_m1da85ec2b3d11b16 = local2_2_m857a96dcd0ac4753.get((int)arg2_m1da85ec2b3d11b16);
               return arg1_m1da85ec2b3d11b16.orElse(local4_1_m1da85ec2b3d11b16);
            }))
         );
      }

      return local3_3_m857a96dcd0ac4753;
   }
}
