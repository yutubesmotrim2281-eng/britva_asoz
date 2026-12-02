package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.stream.Collectors;

public class OptionsKeyLwjgl3Fix extends DataFix {
   public static final String KEY_UNKNOWN = "key.unknown";
   private static final Int2ObjectMap<String> MAP = DataFixUtils.make(new Int2ObjectOpenHashMap<>(), arg0_mca795f1108132d05 -> {
      arg0_mca795f1108132d05.put(0, "key.unknown");
      arg0_mca795f1108132d05.put(11, "key.0");
      arg0_mca795f1108132d05.put(2, "key.1");
      arg0_mca795f1108132d05.put(3, "key.2");
      arg0_mca795f1108132d05.put(4, "key.3");
      arg0_mca795f1108132d05.put(5, "key.4");
      arg0_mca795f1108132d05.put(6, "key.5");
      arg0_mca795f1108132d05.put(7, "key.6");
      arg0_mca795f1108132d05.put(8, "key.7");
      arg0_mca795f1108132d05.put(9, "key.8");
      arg0_mca795f1108132d05.put(10, "key.9");
      arg0_mca795f1108132d05.put(30, "key.a");
      arg0_mca795f1108132d05.put(40, "key.apostrophe");
      arg0_mca795f1108132d05.put(48, "key.b");
      arg0_mca795f1108132d05.put(43, "key.backslash");
      arg0_mca795f1108132d05.put(14, "key.backspace");
      arg0_mca795f1108132d05.put(46, "key.c");
      arg0_mca795f1108132d05.put(58, "key.caps.lock");
      arg0_mca795f1108132d05.put(51, "key.comma");
      arg0_mca795f1108132d05.put(32, "key.d");
      arg0_mca795f1108132d05.put(211, "key.delete");
      arg0_mca795f1108132d05.put(208, "key.down");
      arg0_mca795f1108132d05.put(18, "key.e");
      arg0_mca795f1108132d05.put(207, "key.end");
      arg0_mca795f1108132d05.put(28, "key.enter");
      arg0_mca795f1108132d05.put(13, "key.equal");
      arg0_mca795f1108132d05.put(1, "key.escape");
      arg0_mca795f1108132d05.put(33, "key.f");
      arg0_mca795f1108132d05.put(59, "key.f1");
      arg0_mca795f1108132d05.put(68, "key.f10");
      arg0_mca795f1108132d05.put(87, "key.f11");
      arg0_mca795f1108132d05.put(88, "key.f12");
      arg0_mca795f1108132d05.put(100, "key.f13");
      arg0_mca795f1108132d05.put(101, "key.f14");
      arg0_mca795f1108132d05.put(102, "key.f15");
      arg0_mca795f1108132d05.put(103, "key.f16");
      arg0_mca795f1108132d05.put(104, "key.f17");
      arg0_mca795f1108132d05.put(105, "key.f18");
      arg0_mca795f1108132d05.put(113, "key.f19");
      arg0_mca795f1108132d05.put(60, "key.f2");
      arg0_mca795f1108132d05.put(61, "key.f3");
      arg0_mca795f1108132d05.put(62, "key.f4");
      arg0_mca795f1108132d05.put(63, "key.f5");
      arg0_mca795f1108132d05.put(64, "key.f6");
      arg0_mca795f1108132d05.put(65, "key.f7");
      arg0_mca795f1108132d05.put(66, "key.f8");
      arg0_mca795f1108132d05.put(67, "key.f9");
      arg0_mca795f1108132d05.put(34, "key.g");
      arg0_mca795f1108132d05.put(41, "key.grave.accent");
      arg0_mca795f1108132d05.put(35, "key.h");
      arg0_mca795f1108132d05.put(199, "key.home");
      arg0_mca795f1108132d05.put(23, "key.i");
      arg0_mca795f1108132d05.put(210, "key.insert");
      arg0_mca795f1108132d05.put(36, "key.j");
      arg0_mca795f1108132d05.put(37, "key.k");
      arg0_mca795f1108132d05.put(82, "key.keypad.0");
      arg0_mca795f1108132d05.put(79, "key.keypad.1");
      arg0_mca795f1108132d05.put(80, "key.keypad.2");
      arg0_mca795f1108132d05.put(81, "key.keypad.3");
      arg0_mca795f1108132d05.put(75, "key.keypad.4");
      arg0_mca795f1108132d05.put(76, "key.keypad.5");
      arg0_mca795f1108132d05.put(77, "key.keypad.6");
      arg0_mca795f1108132d05.put(71, "key.keypad.7");
      arg0_mca795f1108132d05.put(72, "key.keypad.8");
      arg0_mca795f1108132d05.put(73, "key.keypad.9");
      arg0_mca795f1108132d05.put(78, "key.keypad.add");
      arg0_mca795f1108132d05.put(83, "key.keypad.decimal");
      arg0_mca795f1108132d05.put(181, "key.keypad.divide");
      arg0_mca795f1108132d05.put(156, "key.keypad.enter");
      arg0_mca795f1108132d05.put(141, "key.keypad.equal");
      arg0_mca795f1108132d05.put(55, "key.keypad.multiply");
      arg0_mca795f1108132d05.put(74, "key.keypad.subtract");
      arg0_mca795f1108132d05.put(38, "key.l");
      arg0_mca795f1108132d05.put(203, "key.left");
      arg0_mca795f1108132d05.put(56, "key.left.alt");
      arg0_mca795f1108132d05.put(26, "key.left.bracket");
      arg0_mca795f1108132d05.put(29, "key.left.control");
      arg0_mca795f1108132d05.put(42, "key.left.shift");
      arg0_mca795f1108132d05.put(219, "key.left.win");
      arg0_mca795f1108132d05.put(50, "key.m");
      arg0_mca795f1108132d05.put(12, "key.minus");
      arg0_mca795f1108132d05.put(49, "key.n");
      arg0_mca795f1108132d05.put(69, "key.num.lock");
      arg0_mca795f1108132d05.put(24, "key.o");
      arg0_mca795f1108132d05.put(25, "key.p");
      arg0_mca795f1108132d05.put(209, "key.page.down");
      arg0_mca795f1108132d05.put(201, "key.page.up");
      arg0_mca795f1108132d05.put(197, "key.pause");
      arg0_mca795f1108132d05.put(52, "key.period");
      arg0_mca795f1108132d05.put(183, "key.print.screen");
      arg0_mca795f1108132d05.put(16, "key.q");
      arg0_mca795f1108132d05.put(19, "key.r");
      arg0_mca795f1108132d05.put(205, "key.right");
      arg0_mca795f1108132d05.put(184, "key.right.alt");
      arg0_mca795f1108132d05.put(27, "key.right.bracket");
      arg0_mca795f1108132d05.put(157, "key.right.control");
      arg0_mca795f1108132d05.put(54, "key.right.shift");
      arg0_mca795f1108132d05.put(220, "key.right.win");
      arg0_mca795f1108132d05.put(31, "key.s");
      arg0_mca795f1108132d05.put(70, "key.scroll.lock");
      arg0_mca795f1108132d05.put(39, "key.semicolon");
      arg0_mca795f1108132d05.put(53, "key.slash");
      arg0_mca795f1108132d05.put(57, "key.space");
      arg0_mca795f1108132d05.put(20, "key.t");
      arg0_mca795f1108132d05.put(15, "key.tab");
      arg0_mca795f1108132d05.put(22, "key.u");
      arg0_mca795f1108132d05.put(200, "key.up");
      arg0_mca795f1108132d05.put(47, "key.v");
      arg0_mca795f1108132d05.put(17, "key.w");
      arg0_mca795f1108132d05.put(45, "key.x");
      arg0_mca795f1108132d05.put(21, "key.y");
      arg0_mca795f1108132d05.put(44, "key.z");
   });

   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "OptionsKeyLwjgl3Fix",
         this.getInputSchema().getType(References.OPTIONS),
         arg0_m08e59ab9b503af34 -> arg0_m08e59ab9b503af34.update(
            DSL.remainderFinder(),
            arg0_m37fb14d114d0953d -> arg0_m37fb14d114d0953d.getMapValues()
               .<com.mojang.serialization.Dynamic<?>>map(arg1_m51b5979f6d2dd665 -> arg0_m37fb14d114d0953d.createMap(arg1_m51b5979f6d2dd665.entrySet().stream().map(arg0_m85325f7a01473887 -> {
                  if (arg0_m85325f7a01473887.getKey().asString("").startsWith("key_")) {
                     int local1_1_m85325f7a01473887 = Integer.parseInt(arg0_m85325f7a01473887.getValue().asString(""));
                     if (local1_1_m85325f7a01473887 < 0) {
                        int local2_2_m85325f7a01473887 = local1_1_m85325f7a01473887 + 100;
                        String local3_3_m85325f7a01473887;
                        if (local2_2_m85325f7a01473887 == 0) {
                           local3_3_m85325f7a01473887 = "key.mouse.left";
                        } else if (local2_2_m85325f7a01473887 == 1) {
                           local3_3_m85325f7a01473887 = "key.mouse.right";
                        } else if (local2_2_m85325f7a01473887 == 2) {
                           local3_3_m85325f7a01473887 = "key.mouse.middle";
                        } else {
                           local3_3_m85325f7a01473887 = "key.mouse." + (local2_2_m85325f7a01473887 + 1);
                        }

                        return Pair.of(arg0_m85325f7a01473887.getKey(), arg0_m85325f7a01473887.getValue().createString(local3_3_m85325f7a01473887));
                     } else {
                        String local2_11_m85325f7a01473887 = MAP.getOrDefault(local1_1_m85325f7a01473887, "key.unknown");
                        return Pair.of(arg0_m85325f7a01473887.getKey(), arg0_m85325f7a01473887.getValue().createString(local2_11_m85325f7a01473887));
                     }
                  } else {
                     return Pair.of(arg0_m85325f7a01473887.getKey(), arg0_m85325f7a01473887.getValue());
                  }
               }).collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))))
               .result()
               .orElse(arg0_m37fb14d114d0953d)
         )
      );
   }

   public OptionsKeyLwjgl3Fix(Schema arg0_mf6cf157b3b9ae7d9, boolean arg1_mf6cf157b3b9ae7d9) {
      super(arg0_mf6cf157b3b9ae7d9, arg1_mf6cf157b3b9ae7d9);
   }
}
