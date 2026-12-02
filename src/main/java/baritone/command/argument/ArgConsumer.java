package baritone.command.argument;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.argument.ICommandArgument;
import baritone.api.command.datatypes.IDatatype;
import baritone.api.command.datatypes.IDatatypeContext;
import baritone.api.command.datatypes.IDatatypeFor;
import baritone.api.command.datatypes.IDatatypePost;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.command.exception.CommandNotEnoughArgumentsException;
import baritone.api.command.exception.CommandTooManyArgumentsException;
import baritone.api.command.manager.ICommandManager;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;

public class ArgConsumer implements IArgConsumer {
   private final ICommandManager manager;
   private final IDatatypeContext context;
   private final LinkedList<ICommandArgument> args;
   private final Deque<ICommandArgument> consumed;

   @Override
   public ICommandArgument peek() throws CommandNotEnoughArgumentsException {
      return this.peek(0);
   }

   @Override
   public <E extends Enum<?>> E peekEnumOrNull(Class<E> arg0_m970c7f0d2790211f, int arg1_m970c7f0d2790211f) throws CommandNotEnoughArgumentsException {
      try {
         return this.peekEnum(arg0_m970c7f0d2790211f, arg1_m970c7f0d2790211f);
      } catch (CommandInvalidTypeException local3_3_m970c7f0d2790211f) {
         return null;
      }
   }

   @Override
   public void requireExactly(int arg0_mdef024919a708ff6) throws CommandException {
      this.requireMin(arg0_mdef024919a708ff6);
      this.requireMax(arg0_mdef024919a708ff6);
   }

   @Override
   public <T> T peekAs(Class<T> arg0_m8210fe559b3327dd) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException {
      return this.peekAs(arg0_m8210fe559b3327dd, 0);
   }

   @Override
   public <T> T peekAsOrNull(Class<T> arg0_m71a4d14a693baabe, int arg1_m71a4d14a693baabe) throws CommandNotEnoughArgumentsException {
      return this.peekAsOrDefault(arg0_m71a4d14a693baabe, null, arg1_m71a4d14a693baabe);
   }

   @Override
   public <E extends Enum<?>> E getEnumOrNull(Class<E> arg0_mb1f165cf5bb09fd2) throws CommandNotEnoughArgumentsException {
      return this.getEnumOrDefault(arg0_mb1f165cf5bb09fd2, null);
   }

   @Override
   public String peekString(int arg0_m3eae30afe51dd70b) throws CommandNotEnoughArgumentsException {
      return this.peek(arg0_m3eae30afe51dd70b).getValue();
   }

   @Override
   public <T, D extends IDatatypeFor<T>> T peekDatatypeFor(Class<D> arg0_m5eed9028ee760255) {
      return this.copy().peekDatatypeFor(arg0_m5eed9028ee760255);
   }

   @Override
   public <T> T getAs(Class<T> arg0_m8ef139193aedc548) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException {
      return this.get().getAs(arg0_m8ef139193aedc548);
   }

   @Override
   public <T> T getAsOrDefault(Class<T> arg0_m34d600ddce917d85, T arg1_m34d600ddce917d85) throws CommandNotEnoughArgumentsException {
      try {
         T local3_1_m34d600ddce917d85 = this.peek().getAs(arg0_m34d600ddce917d85);
         this.get();
         return local3_1_m34d600ddce917d85;
      } catch (CommandInvalidTypeException local3_4_m34d600ddce917d85) {
         return arg1_m34d600ddce917d85;
      }
   }

   @Override
   public <E extends Enum<?>> E peekEnumOrNull(Class<E> arg0_mce73ffdbec43e77e) throws CommandNotEnoughArgumentsException {
      return this.peekEnumOrNull(arg0_mce73ffdbec43e77e, 0);
   }

   @Override
   public ICommandArgument consumed() {
      return this.consumed.size() > 0 ? this.consumed.getLast() : CommandArguments.unknown();
   }

   @Override
   public String rawRest() {
      return this.args.size() > 0 ? this.args.getFirst().getRawRest() : "";
   }

   @Override
   public void requireMax(int arg0_m91c193020e682a45) throws CommandTooManyArgumentsException {
      if (this.args.size() > arg0_m91c193020e682a45) {
         throw new CommandTooManyArgumentsException(arg0_m91c193020e682a45 + this.consumed.size());
      }
   }

   @Override
   public boolean hasAtMostOne() {
      return this.hasAtMost(1);
   }

   @Override
   public boolean is(Class<?> arg0_m4564aaa75c35d162, int arg1_m4564aaa75c35d162) throws CommandNotEnoughArgumentsException {
      return this.peek(arg1_m4564aaa75c35d162).is(arg0_m4564aaa75c35d162);
   }

   @Override
   public <T> T peekDatatypeOrNull(IDatatypeFor<T> arg0_me36c7f8805340672) {
      return this.copy().getDatatypeForOrNull(arg0_me36c7f8805340672);
   }

   @Override
   public <T, D extends IDatatypeFor<T>> T getDatatypeForOrDefault(D arg0_m75a907138224ebcf, T arg1_m75a907138224ebcf) {
      List<ICommandArgument> local3_1_m75a907138224ebcf = new ArrayList<>(this.args);
      List<ICommandArgument> local4_2_m75a907138224ebcf = new ArrayList<>(this.consumed);

      try {
         return this.getDatatypeFor(arg0_m75a907138224ebcf);
      } catch (Exception local5_5_m75a907138224ebcf) {
         this.args.clear();
         this.args.addAll(local3_1_m75a907138224ebcf);
         this.consumed.clear();
         this.consumed.addAll(local4_2_m75a907138224ebcf);
         return arg1_m75a907138224ebcf;
      }
   }

   @Override
   public <T> T peekAsOrNull(Class<T> arg0_m676202c862525c39) throws CommandNotEnoughArgumentsException {
      return this.peekAsOrNull(arg0_m676202c862525c39, 0);
   }

   @Override
   public <T> T getAsOrNull(Class<T> arg0_ma9b72113caca7aeb) throws CommandNotEnoughArgumentsException {
      return this.getAsOrDefault(arg0_ma9b72113caca7aeb, null);
   }

   @Override
   public boolean hasConsumed() {
      return !this.consumed.isEmpty();
   }

   @Override
   public <T> T peekAsOrDefault(Class<T> arg0_mbe6281c3f6f664b4, T arg1_mbe6281c3f6f664b4, int arg2_mbe6281c3f6f664b4) throws CommandNotEnoughArgumentsException {
      try {
         return this.peekAs(arg0_mbe6281c3f6f664b4, arg2_mbe6281c3f6f664b4);
      } catch (CommandInvalidTypeException local4_3_mbe6281c3f6f664b4) {
         return arg1_mbe6281c3f6f664b4;
      }
   }

   @Override
   public ICommandArgument peek(int arg0_me3b78d5e95a22ac4) throws CommandNotEnoughArgumentsException {
      this.requireMin(arg0_me3b78d5e95a22ac4 + 1);
      return this.args.get(arg0_me3b78d5e95a22ac4);
   }

   @Override
   public <E extends Enum<?>> E peekEnum(Class<E> arg0_mbbab5f6a3c6f33dd) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException {
      return this.peekEnum(arg0_mbbab5f6a3c6f33dd, 0);
   }

   @Override
   public boolean has(int arg0_ma83287f24d3ab311) {
      return this.args.size() >= arg0_ma83287f24d3ab311;
   }

   @Override
   public <T> T peekAsOrDefault(Class<T> arg0_m5d162b0d3eedc96f, T arg1_m5d162b0d3eedc96f) throws CommandNotEnoughArgumentsException {
      return this.peekAsOrDefault(arg0_m5d162b0d3eedc96f, arg1_m5d162b0d3eedc96f, 0);
   }

   @Override
   public boolean hasExactlyOne() {
      return this.hasExactly(1);
   }

   public ArgConsumer copy() {
      return new ArgConsumer(this.manager, this.args, this.consumed);
   }

   private ArgConsumer(ICommandManager arg0_m96ee9e7782f4e5e5, Deque<ICommandArgument> arg1_m96ee9e7782f4e5e5, Deque<ICommandArgument> arg2_m96ee9e7782f4e5e5) {
      this.manager = arg0_m96ee9e7782f4e5e5;
      this.context = new ArgConsumer.Context();
      this.args = new LinkedList<>(arg1_m96ee9e7782f4e5e5);
      this.consumed = new LinkedList<>(arg2_m96ee9e7782f4e5e5);
   }

   @Override
   public <T, O, D extends IDatatypePost<T, O>> T peekDatatypePostOrDefault(D arg0_m5e25a4ee3a85205a, O arg1_m5e25a4ee3a85205a, T arg2_m5e25a4ee3a85205a) {
      return this.copy().getDatatypePostOrDefault(arg0_m5e25a4ee3a85205a, arg1_m5e25a4ee3a85205a, arg2_m5e25a4ee3a85205a);
   }

   @Override
   public <T, O> T peekDatatype(IDatatypePost<T, O> arg0_mf1a0ce3156db041c, O arg1_mf1a0ce3156db041c) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException {
      return this.copy().getDatatypePost(arg0_mf1a0ce3156db041c, arg1_mf1a0ce3156db041c);
   }

   @Override
   public ICommandArgument get() throws CommandNotEnoughArgumentsException {
      this.requireMin(1);
      ICommandArgument local1_1_m432bec0a0a49c94a = this.args.removeFirst();
      this.consumed.add(local1_1_m432bec0a0a49c94a);
      return local1_1_m432bec0a0a49c94a;
   }

   @Override
   public void requireMin(int arg0_m07870b4f4102360c) throws CommandNotEnoughArgumentsException {
      if (this.args.size() < arg0_m07870b4f4102360c) {
         throw new CommandNotEnoughArgumentsException(arg0_m07870b4f4102360c + this.consumed.size());
      }
   }

   @Override
   public <T, D extends IDatatypeFor<T>> T peekDatatypeForOrNull(Class<D> arg0_m7cf0ed7b37cb8801) {
      return this.peekDatatypeForOrDefault(arg0_m7cf0ed7b37cb8801, null);
   }

   @Override
   public String consumedString() {
      return this.consumed().getValue();
   }

   @Override
   public <T, O> T peekDatatype(IDatatypePost<T, O> arg0_m62738403ee141818) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException {
      return this.peekDatatype(arg0_m62738403ee141818, null);
   }

   @Override
   public boolean hasAny() {
      return this.has(1);
   }

   @Override
   public String peekString() throws CommandNotEnoughArgumentsException {
      return this.peekString(0);
   }

   @Override
   public <T, D extends IDatatypeFor<T>> T getDatatypeForOrNull(D arg0_mb20b7c4cd256ed4d) {
      return this.getDatatypeForOrDefault(arg0_mb20b7c4cd256ed4d, null);
   }

   @Override
   public <T, O, D extends IDatatypePost<T, O>> T peekDatatypePostOrNull(D arg0_me030dd41a1cd5548, O arg1_me030dd41a1cd5548) {
      return this.peekDatatypePostOrDefault(arg0_me030dd41a1cd5548, arg1_me030dd41a1cd5548, null);
   }

   @Override
   public <T, O, D extends IDatatypePost<T, O>> T getDatatypePost(D arg0_mfba3778239a5de56, O arg1_mfba3778239a5de56) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException {
      try {
         return arg0_mfba3778239a5de56.apply(this.context, arg1_mfba3778239a5de56);
      } catch (Exception local3_3_mfba3778239a5de56) {
         if (Baritone.settings().verboseCommandExceptions.value) {
            local3_3_mfba3778239a5de56.printStackTrace();
         }

         throw new CommandInvalidTypeException(
            this.hasAny() ? this.peek() : this.consumed(), arg0_mfba3778239a5de56.getClass().getSimpleName(), local3_3_mfba3778239a5de56
         );
      }
   }

   @Override
   public <T, O, D extends IDatatypePost<T, O>> T peekDatatypePost(D arg0_m5dd3d28b2ed18fda, O arg1_m5dd3d28b2ed18fda) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException {
      return this.copy().getDatatypePost(arg0_m5dd3d28b2ed18fda, arg1_m5dd3d28b2ed18fda);
   }

   @Override
   public <E extends Enum<?>> E getEnumOrDefault(Class<E> arg0_me2da0c539f2a6fe0, E arg1_me2da0c539f2a6fe0) throws CommandNotEnoughArgumentsException {
      try {
         this.peekEnum(arg0_me2da0c539f2a6fe0);
         return this.getEnum(arg0_me2da0c539f2a6fe0);
      } catch (CommandInvalidTypeException local3_3_me2da0c539f2a6fe0) {
         return arg1_me2da0c539f2a6fe0;
      }
   }

   @Override
   public <T, O> T peekDatatypeOrNull(IDatatypePost<T, O> arg0_m70fa7b4e5339daf8) {
      return this.copy().getDatatypePostOrNull(arg0_m70fa7b4e5339daf8, null);
   }

   @Override
   public <T, D extends IDatatypeFor<T>> T peekDatatypeForOrDefault(Class<D> arg0_m660296eac7fcc0fb, T arg1_m660296eac7fcc0fb) {
      return this.copy().peekDatatypeForOrDefault(arg0_m660296eac7fcc0fb, arg1_m660296eac7fcc0fb);
   }

   @Override
   public boolean hasExactly(int arg0_m35cc0da6349b4ef3) {
      return this.args.size() == arg0_m35cc0da6349b4ef3;
   }

   @Override
   public <E extends Enum<?>> E getEnum(Class<E> arg0_m85fe04c47f807e93) throws CommandInvalidTypeException, CommandNotEnoughArgumentsException {
      return this.get().getEnum(arg0_m85fe04c47f807e93);
   }

   @Override
   public <T, O, D extends IDatatypePost<T, O>> T getDatatypePostOrNull(D arg0_m09676bce7b8f7550, O arg1_m09676bce7b8f7550) {
      return this.getDatatypePostOrDefault(arg0_m09676bce7b8f7550, arg1_m09676bce7b8f7550, null);
   }

   @Override
   public String getString() throws CommandNotEnoughArgumentsException {
      return this.get().getValue();
   }

   @Override
   public <T, D extends IDatatypeFor<T>> T getDatatypeFor(D arg0_m0d6a4fd72b44d9cf) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException {
      try {
         return arg0_m0d6a4fd72b44d9cf.get(this.context);
      } catch (Exception local2_3_m0d6a4fd72b44d9cf) {
         if (Baritone.settings().verboseCommandExceptions.value) {
            local2_3_m0d6a4fd72b44d9cf.printStackTrace();
         }

         throw new CommandInvalidTypeException(
            this.hasAny() ? this.peek() : this.consumed(), arg0_m0d6a4fd72b44d9cf.getClass().getSimpleName(), local2_3_m0d6a4fd72b44d9cf
         );
      }
   }

   public ArgConsumer(ICommandManager arg0_me988a2aa0c94ac12, List<ICommandArgument> arg1_me988a2aa0c94ac12) {
      this(arg0_me988a2aa0c94ac12, new LinkedList<>(arg1_me988a2aa0c94ac12), new LinkedList<>());
   }

   @Override
   public <T, O, D extends IDatatypePost<T, O>> T getDatatypePostOrDefault(D arg0_m596ac74144efce98, O arg1_m596ac74144efce98, T arg2_m596ac74144efce98) {
      List<ICommandArgument> local4_1_m596ac74144efce98 = new ArrayList<>(this.args);
      List<ICommandArgument> local5_2_m596ac74144efce98 = new ArrayList<>(this.consumed);

      try {
         return this.getDatatypePost(arg0_m596ac74144efce98, arg1_m596ac74144efce98);
      } catch (Exception local6_5_m596ac74144efce98) {
         this.args.clear();
         this.args.addAll(local4_1_m596ac74144efce98);
         this.consumed.clear();
         this.consumed.addAll(local5_2_m596ac74144efce98);
         return arg2_m596ac74144efce98;
      }
   }

   @Override
   public boolean hasAtMost(int arg0_me628918e27c27be5) {
      return this.args.size() <= arg0_me628918e27c27be5;
   }

   @Override
   public <T> T peekAs(Class<T> arg0_m8e98a4831a6a1fad, int arg1_m8e98a4831a6a1fad) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException {
      return this.peek(arg1_m8e98a4831a6a1fad).getAs(arg0_m8e98a4831a6a1fad);
   }

   @Override
   public <E extends Enum<?>> E peekEnum(Class<E> arg0_ma2ae75b1b67871b5, int arg1_ma2ae75b1b67871b5) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException {
      return this.peek(arg1_ma2ae75b1b67871b5).getEnum(arg0_ma2ae75b1b67871b5);
   }

   @Override
   public <T extends IDatatype> Stream<String> tabCompleteDatatype(T arg0_mf5f81717adf98fc1) {
      try {
         return arg0_mf5f81717adf98fc1.tabComplete(this.context);
      } catch (CommandException var3) {
      } catch (Exception local2_4_mf5f81717adf98fc1) {
         local2_4_mf5f81717adf98fc1.printStackTrace();
      }

      return Stream.empty();
   }

   @Override
   public Deque<ICommandArgument> getConsumed() {
      return this.consumed;
   }

   @Override
   public boolean is(Class<?> arg0_m83fb3e368918d1bd) throws CommandNotEnoughArgumentsException {
      return this.is(arg0_m83fb3e368918d1bd, 0);
   }

   @Override
   public LinkedList<ICommandArgument> getArgs() {
      return this.args;
   }

   @Override
   public <T> T peekDatatype(IDatatypeFor<T> arg0_m22186211a7cfcbf1) throws CommandNotEnoughArgumentsException, CommandInvalidTypeException {
      return this.copy().getDatatypeFor(arg0_m22186211a7cfcbf1);
   }

   private final class Context implements IDatatypeContext {
      @Override
      public final IBaritone getBaritone() {
         return ArgConsumer.this.manager.getBaritone();
      }

      public final ArgConsumer getConsumer() {
         return ArgConsumer.this;
      }
   }
}
