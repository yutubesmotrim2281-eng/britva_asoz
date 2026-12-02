package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.utils.BlockOptionalMeta;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;

public enum ForBlockOptionalMeta implements IDatatypeFor<BlockOptionalMeta> {
   INSTANCE;

   private static Pattern PATTERN = Pattern.compile(
      "(?:[a-z0-9_.-]+:)?(?:[a-z0-9/_.-]+(?:\\[(?:(?:[a-z0-9_.-]+=[a-z0-9_.-]+,)*(?:[a-z0-9_.-]+(?:=(?:[a-z0-9_.-]+(?:\\])?)?)?)?|\\])?)?)?"
   );

   public BlockOptionalMeta get(IDatatypeContext arg0_m4e0dbbb9363c7acf) throws CommandException {
      return new BlockOptionalMeta(arg0_m4e0dbbb9363c7acf.getConsumer().getString());
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m30b7196bdb473353) throws CommandException {
      String local2_1_m30b7196bdb473353 = arg0_m30b7196bdb473353.getConsumer().peekString();
      if (!PATTERN.matcher(local2_1_m30b7196bdb473353).matches()) {
         arg0_m30b7196bdb473353.getConsumer().getString();
         return Stream.empty();
      } else if (local2_1_m30b7196bdb473353.endsWith("]")) {
         arg0_m30b7196bdb473353.getConsumer().getString();
         return Stream.empty();
      } else if (!local2_1_m30b7196bdb473353.contains("[")) {
         return arg0_m30b7196bdb473353.getConsumer().tabCompleteDatatype(BlockById.INSTANCE);
      } else {
         arg0_m30b7196bdb473353.getConsumer().getString();
         String[] local5_5_m30b7196bdb473353 = splitLast(local2_1_m30b7196bdb473353, '[');
         String local3_6_m30b7196bdb473353 = local5_5_m30b7196bdb473353[0];
         String local4_7_m30b7196bdb473353 = local5_5_m30b7196bdb473353[1];
         Block local5_8_m30b7196bdb473353 = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(local3_6_m30b7196bdb473353)).orElse(null);
         if (local5_8_m30b7196bdb473353 == null) {
            return Stream.empty();
         } else {
            String[] local8_10_m30b7196bdb473353 = splitLast(local4_7_m30b7196bdb473353, ',');
            String local6_11_m30b7196bdb473353 = local8_10_m30b7196bdb473353[0];
            String local7_12_m30b7196bdb473353 = local8_10_m30b7196bdb473353[1];
            if (!local7_12_m30b7196bdb473353.contains("=")) {
               Set<String> local8_13_m30b7196bdb473353 = Stream.of(local6_11_m30b7196bdb473353.split(","))
                  .map(arg0_m797671860fa6aad0 -> arg0_m797671860fa6aad0.split("=")[0])
                  .collect(Collectors.toSet());
               String local9_14_m30b7196bdb473353 = local2_1_m30b7196bdb473353.substring(
                  0, local2_1_m30b7196bdb473353.length() - local7_12_m30b7196bdb473353.length()
               );
               return new TabCompleteHelper()
                  .append(local5_8_m30b7196bdb473353.getStateDefinition().getProperties().stream().map(Property::getName))
                  .filter(arg1_md0649bdf2c2f42c3 -> !local8_13_m30b7196bdb473353.contains(arg1_md0649bdf2c2f42c3))
                  .filterPrefix(local7_12_m30b7196bdb473353)
                  .sortAlphabetically()
                  .map(arg1_m4dd4e5be3ff9aeb2 -> local9_14_m30b7196bdb473353 + arg1_m4dd4e5be3ff9aeb2)
                  .stream();
            } else {
               String[] local10_16_m30b7196bdb473353 = splitLast(local7_12_m30b7196bdb473353, '=');
               String local8_17_m30b7196bdb473353 = local10_16_m30b7196bdb473353[0];
               String local9_18_m30b7196bdb473353 = local10_16_m30b7196bdb473353[1];
               String local10_19_m30b7196bdb473353 = local2_1_m30b7196bdb473353.substring(
                  0, local2_1_m30b7196bdb473353.length() - local9_18_m30b7196bdb473353.length()
               );
               Property<?> local11_20_m30b7196bdb473353 = local5_8_m30b7196bdb473353.getStateDefinition().getProperty(local8_17_m30b7196bdb473353);
               return local11_20_m30b7196bdb473353 == null
                  ? Stream.empty()
                  : new TabCompleteHelper()
                     .append(getValues(local11_20_m30b7196bdb473353))
                     .filterPrefix(local9_18_m30b7196bdb473353)
                     .sortAlphabetically()
                     .map(arg1_mcff319394b3fff52 -> local10_19_m30b7196bdb473353 + arg1_mcff319394b3fff52)
                     .stream();
            }
         }
      }
   }

   private static String[] splitLast(String arg0_m43fe24ae91dcad5a, char arg1_m43fe24ae91dcad5a) {
      int local2_1_m43fe24ae91dcad5a = arg0_m43fe24ae91dcad5a.lastIndexOf(arg1_m43fe24ae91dcad5a);
      return local2_1_m43fe24ae91dcad5a == -1
         ? new String[]{"", arg0_m43fe24ae91dcad5a}
         : new String[]{arg0_m43fe24ae91dcad5a.substring(0, local2_1_m43fe24ae91dcad5a), arg0_m43fe24ae91dcad5a.substring(local2_1_m43fe24ae91dcad5a + 1)};
   }

   private static <T extends Comparable<T>> Stream<String> getValues(Property<T> arg0_m5c7a38a3bb740e38) {
      return arg0_m5c7a38a3bb740e38.getPossibleValues().stream().map(arg0_m5c7a38a3bb740e38::getName);
   }
}
