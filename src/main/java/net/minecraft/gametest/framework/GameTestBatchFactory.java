package net.minecraft.gametest.framework;

import com.google.common.collect.Lists;
import com.google.common.collect.Streams;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.server.level.ServerLevel;

public class GameTestBatchFactory {
   private static final int MAX_TESTS_PER_BATCH = 50;

   public static GameTestBatch toGameTestBatch(Collection<GameTestInfo> arg0_mfafd221567337573, String arg1_mfafd221567337573, long arg2_mfafd221567337573) {
      Consumer<ServerLevel> local4_1_mfafd221567337573 = GameTestRegistry.getBeforeBatchFunction(arg1_mfafd221567337573);
      Consumer<ServerLevel> local5_2_mfafd221567337573 = GameTestRegistry.getAfterBatchFunction(arg1_mfafd221567337573);
      return new GameTestBatch(
         arg1_mfafd221567337573 + ":" + arg2_mfafd221567337573, arg0_mfafd221567337573, local4_1_mfafd221567337573, local5_2_mfafd221567337573
      );
   }

   public static GameTestRunner.GameTestBatcher fromGameTestInfo() {
      return fromGameTestInfo(50);
   }

   public static Collection<GameTestBatch> fromTestFunction(Collection<TestFunction> arg0_m6788b55fced491d8, ServerLevel arg1_m6788b55fced491d8) {
      Map<String, List<TestFunction>> local2_1_m6788b55fced491d8 = arg0_m6788b55fced491d8.stream().collect(Collectors.groupingBy(TestFunction::batchName));
      return local2_1_m6788b55fced491d8.entrySet()
         .stream()
         .flatMap(
            arg1_m6c48309c47416307 -> {
               String local2_1_m6c48309c47416307 = arg1_m6c48309c47416307.getKey();
               List<TestFunction> local3_2_m6c48309c47416307 = arg1_m6c48309c47416307.getValue();
               return Streams.mapWithIndex(
                  Lists.partition(local3_2_m6c48309c47416307, 50).stream(),
                  (arg2_m324b0feb8fed9bce, arg3_m324b0feb8fed9bce) -> toGameTestBatch(
                     arg2_m324b0feb8fed9bce.stream().map(arg1_md9af08abbc943963 -> toGameTestInfo(arg1_md9af08abbc943963, 0, arg1_m6788b55fced491d8)).toList(),
                     local2_1_m6c48309c47416307,
                     arg3_m324b0feb8fed9bce
                  )
               );
            }
         )
         .toList();
   }

   public static GameTestRunner.GameTestBatcher fromGameTestInfo(int arg0_me176cd78fafb0bee) {
      return arg1_m193232bd43e939d9 -> {
         Map<String, List<GameTestInfo>> local2_1_m193232bd43e939d9 = arg1_m193232bd43e939d9.stream()
            .filter(Objects::nonNull)
            .collect(Collectors.groupingBy(arg0_m87f4d9f9e8ccf098 -> arg0_m87f4d9f9e8ccf098.getTestFunction().batchName()));
         return local2_1_m193232bd43e939d9.entrySet()
            .stream()
            .flatMap(
               arg1_mc0d17877fad3f6ec -> {
                  String local2_1_mc0d17877fad3f6ec = arg1_mc0d17877fad3f6ec.getKey();
                  List<GameTestInfo> local3_2_mc0d17877fad3f6ec = arg1_mc0d17877fad3f6ec.getValue();
                  return Streams.mapWithIndex(
                     Lists.partition(local3_2_mc0d17877fad3f6ec, arg0_me176cd78fafb0bee).stream(),
                     (arg1_mcba9068a7f3469d8, arg2_mcba9068a7f3469d8) -> toGameTestBatch(
                        List.copyOf((Collection<? extends GameTestInfo>)arg1_mcba9068a7f3469d8), local2_1_mc0d17877fad3f6ec, arg2_mcba9068a7f3469d8
                     )
                  );
               }
            )
            .toList();
      };
   }

   public static GameTestInfo toGameTestInfo(TestFunction arg0_m68a3143f2e3e70ec, int arg1_m68a3143f2e3e70ec, ServerLevel arg2_m68a3143f2e3e70ec) {
      return new GameTestInfo(
         arg0_m68a3143f2e3e70ec, StructureUtils.getRotationForRotationSteps(arg1_m68a3143f2e3e70ec), arg2_m68a3143f2e3e70ec, RetryOptions.noRetries()
      );
   }
}
