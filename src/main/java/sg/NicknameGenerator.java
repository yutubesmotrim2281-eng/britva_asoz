package sg;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

public final class NicknameGenerator {
   public static final int MIN_LENGTH = 3;
   public static final int MAX_LENGTH = 16;
   private static final int MAX_ATTEMPTS = 160;
   private static final String ADJECTIVE_CALM = "calm";
   private static final String ADJECTIVE_VIVID = "vivid";
   private static final String ADJECTIVE_LUNAR = "lunar";
   private static final String ADJECTIVE_SOLAR = "solar";
   private static final String ADJECTIVE_NEON = "neon";
   private static final String ADJECTIVE_HAZEL = "hazel";
   private static final String ADJECTIVE_IVORY = "ivory";
   private static final String ADJECTIVE_VELVET = "velvet";
   private static final String ADJECTIVE_URBAN = "urban";
   private static final String ADJECTIVE_QUIET = "quiet";
   private static final String ADJECTIVE_RAPID = "rapid";
   private static final String ADJECTIVE_MELLOW = "mellow";
   private static final String ADJECTIVE_PIXEL = "pixel";
   private static final String ADJECTIVE_FRESH = "fresh";
   private static final String ADJECTIVE_SILVER = "silver";
   private static final String ADJECTIVE_CLOUDY = "cloudy";
   private static final String ADJECTIVE_FADED = "faded";
   private static final String ADJECTIVE_MIDNIGHT = "midnight";
   private static final String ADJECTIVE_WINTER = "winter";
   private static final String ADJECTIVE_GOLDEN = "golden";
   private static final String ADJECTIVE_AMBER = "amber";
   private static final String ADJECTIVE_CRIMSON = "crimson";
   private static final String ADJECTIVE_FROST = "frost";
   private static final String ADJECTIVE_EMBER = "ember";
   private static final String ADJECTIVE_DUSK = "dusk";
   private static final String ADJECTIVE_DAWN = "dawn";
   private static final String ADJECTIVE_MISTY = "misty";
   private static final String ADJECTIVE_STORMY = "stormy";
   private static final String ADJECTIVE_AZURE = "azure";
   private static final String ADJECTIVE_JADE = "jade";
   private static final String ADJECTIVE_SCARLET = "scarlet";
   private static final String ADJECTIVE_COBALT = "cobalt";
   private static final String ADJECTIVE_ONYX = "onyx";
   private static final String ADJECTIVE_PEARL = "pearl";
   private static final String ADJECTIVE_ASHEN = "ashen";
   private static final String ADJECTIVE_BRONZE = "bronze";
   private static final String ADJECTIVE_CORAL = "coral";
   private static final String ADJECTIVE_DIM = "dim";
   private static final String ADJECTIVE_ELECTRIC = "electric";
   private static final String ADJECTIVE_FERAL = "feral";
   private static final String ADJECTIVE_GLASSY = "glassy";
   private static final String ADJECTIVE_HOLLOW = "hollow";
   private static final String ADJECTIVE_ICY = "icy";
   private static final String ADJECTIVE_JOLLY = "jolly";
   private static final String ADJECTIVE_KEEN = "keen";
   private static final String ADJECTIVE_LUSH = "lush";
   private static final String ADJECTIVE_MUTED = "muted";
   private static final String ADJECTIVE_NIMBLE = "nimble";
   private static final String ADJECTIVE_OBSCURE = "obscure";
   private static final String ADJECTIVE_PLUSH = "plush";
   private static final String ADJECTIVE_RUSTIC = "rustic";
   private static final String ADJECTIVE_SHADOW = "shadow";
   private static final String ADJECTIVE_TIDAL = "tidal";
   private static final String ADJECTIVE_UMBER = "umber";
   private static final String ADJECTIVE_WILD = "wild";
   private static final String NAME_KAIRO = "kairo";
   private static final String NAME_MAVIK = "mavik";
   private static final String NAME_ELIRO = "eliro";
   private static final String NAME_NIVEN = "niven";
   private static final String NAME_SAIRO = "sairo";
   private static final String NAME_VAILO = "vailo";
   private static final String NAME_RENZO = "renzo";
   private static final String NAME_LAIKO = "laiko";
   private static final String NAME_TAVIN = "tavin";
   private static final String NAME_ORLEN = "orlen";
   private static final String NAME_ZAYRO = "zayro";
   private static final String NAME_MIRAN = "miran";
   private static final String NAME_KEIRO = "keiro";
   private static final String NAME_DARIO = "dario";
   private static final String NAME_RIVEN = "riven";
   private static final String NAME_NAIRO = "nairo";
   private static final String NAME_ARVEN = "arven";
   private static final String NAME_LUMEN = "lumen";
   private static final String NAME_VION = "vion";
   private static final String NAME_AYDEN = "ayden";
   private static final String NAME_NIKKO = "nikko";
   private static final String NAME_ROWAN = "rowan";
   private static final String NAME_CAELAN = "caelan";
   private static final String NAME_DORIAN = "dorian";
   private static final String NAME_EVREN = "evren";
   private static final String NAME_FAELAN = "faelan";
   private static final String NAME_GALEN = "galen";
   private static final String NAME_HAVEN = "haven";
   private static final String NAME_IVAR = "ivar";
   private static final String NAME_JAXON = "jaxon";
   private static final String NAME_KELVIN = "kelvin";
   private static final String NAME_LORAS = "loras";
   private static final String NAME_MAREN = "maren";
   private static final String NAME_NOLAN = "nolan";
   private static final String NAME_OSRIC = "osric";
   private static final String NAME_PERRIN = "perrin";
   private static final String NAME_QUEN = "quen";
   private static final String NAME_RONAN = "ronan";
   private static final String NAME_SOREN = "soren";
   private static final String NAME_TARON = "taron";
   private static final String NAME_ULRIC = "ulric";
   private static final String NAME_VAREN = "varen";
   private static final String NAME_WYSTAN = "wystan";
   private static final String NAME_XANDER = "xander";
   private static final String NAME_YOREN = "yoren";
   private static final String NAME_ZORAN = "zoran";
   private static final String NAME_BRENNAN = "brennan";
   private static final String NAME_CORIN = "corin";
   private static final String NAME_DEREK = "derek";
   private static final String NAME_EMRYS = "emrys";
   private static final String NAME_IIONER = "IIoner";
   private static final String NAME_JAGUARS = "jaguars";
   private static final String NAME_PIONA = "piona";
   private static final String NAME_TOPER = "toper";
   private static final String NAME_DANE4KA = "dane4ka";
   private static final String NAME_DANECHKA = "danechka";
   private static final String NAME_2BE = "2be";
   private static final String NAME_4REAL = "4real";
   private static final String NAME_OPIUM = "opium";
   private static final String NAME_MADK1D = "madk1d";
   private static final String NAME_MADKID = "madkid";
   private static final String NAME_SCALLY = "scally";
   private static final String NAME_TEMNI_DRUN = "temni_drun";
   private static final String NAME_TEMNI_PRINC = "temni_princ";
   private static final String NAME_9MICE = "9mice";
   private static final String NAME_KAIANGEL = "kaiangel";
   private static final String NAME_AKVI4 = "akvi4";
   private static final String NAME_FANAKVI4A = "fanakvi4a";
   private static final String NAME_AKV1CH = "akv1ch";
   private static final String NAME_FONIX = "fonix";
   private static final String NAME_F0NIX = "f0nix";
   private static final String NAME_SWITYFOX = "swityfox";
   private static final String NAME_SWIFFOX = "swiffox";
   private static final String NOUN_RIFT = "rift";
   private static final String NOUN_BYTE = "byte";
   private static final String NOUN_SHADE = "shade";
   private static final String NOUN_CREST = "crest";
   private static final String NOUN_DRIFT = "drift";
   private static final String NOUN_PULSE = "pulse";
   private static final String NOUN_SPARK = "spark";
   private static final String NOUN_TRACE = "trace";
   private static final String NOUN_FIELD = "field";
   private static final String NOUN_STONE = "stone";
   private static final String NOUN_WAVE = "wave";
   private static final String NOUN_BLOOM = "bloom";
   private static final String NOUN_FRAME = "frame";
   private static final String NOUN_SCOPE = "scope";
   private static final String NOUN_ROUTE = "route";
   private static final String NOUN_GLOW = "glow";
   private static final String NOUN_DASH = "dash";
   private static final String NOUN_SHIFT = "shift";
   private static final String NOUN_VIBE = "vibe";
   private static final String NOUN_ORBIT = "orbit";
   private static final String NOUN_SECTOR = "sector";
   private static final String NOUN_SIGNAL = "signal";
   private static final String NOUN_RIDGE = "ridge";
   private static final String NOUN_VAULT = "vault";
   private static final String NOUN_SPIRE = "spire";
   private static final String NOUN_GULF = "gulf";
   private static final String NOUN_COVE = "cove";
   private static final String NOUN_EMBER = "ember";
   private static final String NOUN_FLARE = "flare";
   private static final String NOUN_GROVE = "grove";
   private static final String NOUN_HAZE = "haze";
   private static final String NOUN_JOLT = "jolt";
   private static final String NOUN_KNOLL = "knoll";
   private static final String NOUN_LANCE = "lance";
   private static final String NOUN_MIST = "mist";
   private static final String NOUN_NODE = "node";
   private static final String NOUN_PEAK = "peak";
   private static final String NOUN_QUARTZ = "quartz";
   private static final String NOUN_REEF = "reef";
   private static final String NOUN_SLATE = "slate";
   private static final String NOUN_TRAIL = "trail";
   private static final String NOUN_VERGE = "verge";
   private static final String NOUN_WISP = "wisp";
   private static final String NOUN_ZENITH = "zenith";
   private static final String NOUN_ARC = "arc";
   private static final String NOUN_BEAM = "beam";
   private static final String NOUN_CORE = "core";
   private static final String NOUN_DEN = "den";
   private static final String NOUN_EDGE = "edge";
   private static final String NOUN_FORGE = "forge";
   private static final String NOUN_LUNAR = "lunar";
   private static final String NOUN_LABYMOD = "labymod";
   private static final String OPTIONAL_SEPARATOR = "_";
   private static final String LOWER_A = "a";
   private static final String LOWER_A_REPLACEMENT = "4";
   private static final String UPPER_A = "A";
   private static final String UPPER_A_REPLACEMENT = "4";
   private static final String LOWER_O = "o";
   private static final String LOWER_O_REPLACEMENT = "0";
   private static final String UPPER_O = "O";
   private static final String UPPER_O_REPLACEMENT = "0";
   private static final String LOWER_T = "t";
   private static final String LOWER_T_REPLACEMENT = "7";
   private static final String UPPER_T = "T";
   private static final String UPPER_T_REPLACEMENT = "7";
   private static final String LOWER_B = "b";
   private static final String LOWER_B_REPLACEMENT = "6";
   private static final String UPPER_B = "B";
   private static final String UPPER_B_REPLACEMENT = "6";
   private static final String LOWER_I = "i";
   private static final String LOWER_I_REPLACEMENT = "1";
   private static final String UPPER_I = "I";
   private static final String UPPER_I_REPLACEMENT = "1";
   private static final String LOWER_E = "e";
   private static final String LOWER_E_REPLACEMENT = "3";
   private static final String UPPER_E = "E";
   private static final String UPPER_E_REPLACEMENT = "3";
   private static final String SUFFIX_X = "x";
   private static final String SUFFIX_Z = "z";
   private static final String SUFFIX_Q = "q";
   private static final String SUFFIX_LY = "ly";
   private static final String SUFFIX_IO = "io";
   private static final String SUFFIX_V2 = "v2";
   private static final String SUFFIX_XD = "xd";
   private static final String SUFFIX_YT = "yt";
   private static final String SUFFIX_TV = "tv";
   private static final String SUFFIX_99 = "99";
   private static final String INVALID_CHARACTERS_REGEX = "[^A-Za-z0-9_]";
   private static final String SHORT_NAME_PADDING = "7";

   private static String formatTwoDigits(int number) {
      return number < 10 ? "0" + number : String.valueOf(number);
   }

   private static String applyLeetVariants(String nickname, ThreadLocalRandom random) {
      String variant = nickname;
      if (random.nextInt(3) == 0) {
         variant = variant.replace(LOWER_A, LOWER_A_REPLACEMENT).replace(UPPER_A, UPPER_A_REPLACEMENT);
      }

      if (random.nextInt(3) == 0) {
         variant = variant.replace(LOWER_O, LOWER_O_REPLACEMENT).replace(UPPER_O, UPPER_O_REPLACEMENT);
      }

      if (random.nextInt(4) == 0) {
         variant = variant.replace(LOWER_T, LOWER_T_REPLACEMENT).replace(UPPER_T, UPPER_T_REPLACEMENT);
      }

      if (random.nextInt(4) == 0) {
         variant = variant.replace(LOWER_B, LOWER_B_REPLACEMENT).replace(UPPER_B, UPPER_B_REPLACEMENT);
      }

      if (random.nextInt(3) == 0) {
         variant = variant.replace(LOWER_I, LOWER_I_REPLACEMENT).replace(UPPER_I, UPPER_I_REPLACEMENT);
      }

      if (random.nextInt(4) == 0) {
         variant = variant.replace(LOWER_E, LOWER_E_REPLACEMENT).replace(UPPER_E, UPPER_E_REPLACEMENT);
      }

      if (random.nextInt(4) == 0) {
         variant = variant + pickWord(new String[]{SUFFIX_X, SUFFIX_Z, SUFFIX_Q, SUFFIX_LY, SUFFIX_IO, SUFFIX_V2, SUFFIX_XD, SUFFIX_YT, SUFFIX_TV, SUFFIX_99}, random);
      }

      return variant;
   }

   public static String generate(Predicate<String> acceptNickname) {
      ThreadLocalRandom random = ThreadLocalRandom.current();

      for (int attempt = 0; attempt < 160; attempt++) {
         String candidateNickname = sanitize(generateCandidate(random));
         if (candidateNickname.length() >= 3
            && candidateNickname.length() <= 16
            && (acceptNickname == null || acceptNickname.test(candidateNickname))) {
            return candidateNickname;
         }
      }

      return sanitize("u" + Long.toString(System.nanoTime(), 36));
   }

   private static String capitalizeFirst(String text) {
      return text.isEmpty()
         ? text
         : Character.toUpperCase(text.charAt(0)) + text.substring(1);
   }

   private static String generateCandidate(ThreadLocalRandom random) {
      String[] adjectives = new String[]{
         ADJECTIVE_CALM,
         ADJECTIVE_VIVID,
         ADJECTIVE_LUNAR,
         ADJECTIVE_SOLAR,
         ADJECTIVE_NEON,
         ADJECTIVE_HAZEL,
         ADJECTIVE_IVORY,
         ADJECTIVE_VELVET,
         ADJECTIVE_URBAN,
         ADJECTIVE_QUIET,
         ADJECTIVE_RAPID,
         ADJECTIVE_MELLOW,
         ADJECTIVE_PIXEL,
         ADJECTIVE_FRESH,
         ADJECTIVE_SILVER,
         ADJECTIVE_CLOUDY,
         ADJECTIVE_FADED,
         ADJECTIVE_MIDNIGHT,
         ADJECTIVE_WINTER,
         ADJECTIVE_GOLDEN,
         ADJECTIVE_AMBER,
         ADJECTIVE_CRIMSON,
         ADJECTIVE_FROST,
         ADJECTIVE_EMBER,
         ADJECTIVE_DUSK,
         ADJECTIVE_DAWN,
         ADJECTIVE_MISTY,
         ADJECTIVE_STORMY,
         ADJECTIVE_AZURE,
         ADJECTIVE_JADE,
         ADJECTIVE_SCARLET,
         ADJECTIVE_COBALT,
         ADJECTIVE_ONYX,
         ADJECTIVE_PEARL,
         ADJECTIVE_ASHEN,
         ADJECTIVE_BRONZE,
         ADJECTIVE_CORAL,
         ADJECTIVE_DIM,
         ADJECTIVE_ELECTRIC,
         ADJECTIVE_FERAL,
         ADJECTIVE_GLASSY,
         ADJECTIVE_HOLLOW,
         ADJECTIVE_ICY,
         ADJECTIVE_JOLLY,
         ADJECTIVE_KEEN,
         ADJECTIVE_LUSH,
         ADJECTIVE_MUTED,
         ADJECTIVE_NIMBLE,
         ADJECTIVE_OBSCURE,
         ADJECTIVE_PLUSH,
         ADJECTIVE_RUSTIC,
         ADJECTIVE_SHADOW,
         ADJECTIVE_TIDAL,
         ADJECTIVE_UMBER,
         ADJECTIVE_WILD
      };
      String[] names = new String[]{
         NAME_KAIRO,
         NAME_MAVIK,
         NAME_ELIRO,
         NAME_NIVEN,
         NAME_SAIRO,
         NAME_VAILO,
         NAME_RENZO,
         NAME_LAIKO,
         NAME_TAVIN,
         NAME_ORLEN,
         NAME_ZAYRO,
         NAME_MIRAN,
         NAME_KEIRO,
         NAME_DARIO,
         NAME_RIVEN,
         NAME_NAIRO,
         NAME_ARVEN,
         NAME_LUMEN,
         NAME_VION,
         NAME_AYDEN,
         NAME_NIKKO,
         NAME_ROWAN,
         NAME_CAELAN,
         NAME_DORIAN,
         NAME_EVREN,
         NAME_FAELAN,
         NAME_GALEN,
         NAME_HAVEN,
         NAME_IVAR,
         NAME_JAXON,
         NAME_KELVIN,
         NAME_LORAS,
         NAME_MAREN,
         NAME_NOLAN,
         NAME_OSRIC,
         NAME_PERRIN,
         NAME_QUEN,
         NAME_RONAN,
         NAME_SOREN,
         NAME_TARON,
         NAME_ULRIC,
         NAME_VAREN,
         NAME_WYSTAN,
         NAME_XANDER,
         NAME_YOREN,
         NAME_ZORAN,
         NAME_BRENNAN,
         NAME_CORIN,
         NAME_DEREK,
         NAME_EMRYS,
         NAME_IIONER,
         NAME_JAGUARS,
         NAME_PIONA,
         NAME_TOPER,
         NAME_DANE4KA,
         NAME_DANECHKA,
         NAME_2BE,
         NAME_4REAL,
         NAME_OPIUM,
         NAME_MADK1D,
         NAME_MADKID,
         NAME_SCALLY,
         NAME_TEMNI_DRUN,
         NAME_TEMNI_PRINC,
         NAME_9MICE,
         NAME_KAIANGEL,
         NAME_AKVI4,
         NAME_FANAKVI4A,
         NAME_AKV1CH,
         NAME_FONIX,
         NAME_F0NIX,
         NAME_SWITYFOX,
         NAME_SWIFFOX
      };
      String[] nouns = new String[]{
         NOUN_RIFT,
         NOUN_BYTE,
         NOUN_SHADE,
         NOUN_CREST,
         NOUN_DRIFT,
         NOUN_PULSE,
         NOUN_SPARK,
         NOUN_TRACE,
         NOUN_FIELD,
         NOUN_STONE,
         NOUN_WAVE,
         NOUN_BLOOM,
         NOUN_FRAME,
         NOUN_SCOPE,
         NOUN_ROUTE,
         NOUN_GLOW,
         NOUN_DASH,
         NOUN_SHIFT,
         NOUN_VIBE,
         NOUN_ORBIT,
         NOUN_SECTOR,
         NOUN_SIGNAL,
         NOUN_RIDGE,
         NOUN_VAULT,
         NOUN_SPIRE,
         NOUN_GULF,
         NOUN_COVE,
         NOUN_EMBER,
         NOUN_FLARE,
         NOUN_GROVE,
         NOUN_HAZE,
         NOUN_JOLT,
         NOUN_KNOLL,
         NOUN_LANCE,
         NOUN_MIST,
         NOUN_NODE,
         NOUN_PEAK,
         NOUN_QUARTZ,
         NOUN_REEF,
         NOUN_SLATE,
         NOUN_TRAIL,
         NOUN_VERGE,
         NOUN_WISP,
         NOUN_ZENITH,
         NOUN_ARC,
         NOUN_BEAM,
         NOUN_CORE,
         NOUN_DEN,
         NOUN_EDGE,
         NOUN_FORGE,
         NOUN_LUNAR,
         NOUN_LABYMOD
      };
      String separator = random.nextInt(4) == 0 ? OPTIONAL_SEPARATOR : "";
      int year = random.nextInt(1998, 2013);
      int day = random.nextInt(1, 29);
      int month = random.nextInt(1, 13);
      int threeDigitSuffix = random.nextInt(100, 1000);
      int fourDigitSuffix = random.nextInt(1000, 10000);
      int format = random.nextInt(12);

      String candidateNickname = switch (format) {
         case 0 -> capitalizeFirst(pickWord(adjectives, random))
            + capitalizeFirst(pickWord(nouns, random))
            + threeDigitSuffix;
         case 1 -> capitalizeFirst(pickWord(names, random))
            + separator
            + capitalizeFirst(pickWord(nouns, random))
            + day;
         case 2 -> applyLeetVariants(pickWord(names, random), random) + fourDigitSuffix;
         case 3 -> capitalizeFirst(pickWord(nouns, random))
            + separator
            + applyLeetVariants(pickWord(names, random), random)
            + threeDigitSuffix;
         case 4 -> applyLeetVariants(pickWord(adjectives, random), random)
            + "_"
            + month
            + day;
         case 5 -> capitalizeFirst(pickWord(names, random)) + fourDigitSuffix;
         case 6 -> applyLeetVariants(pickWord(nouns, random), random)
            + capitalizeFirst(pickWord(names, random))
            + year % 100;
         case 7 -> capitalizeFirst(pickWord(adjectives, random))
            + random.nextInt(10)
            + capitalizeFirst(pickWord(names, random));
         case 8 -> pickWord(names, random) + "_" + year % 100 + formatTwoDigits(day);
         case 9 -> capitalizeFirst(pickWord(adjectives, random))
            + capitalizeFirst(pickWord(names, random))
            + threeDigitSuffix;
         case 10 -> applyLeetVariants(pickWord(names, random), random)
            + separator
            + capitalizeFirst(pickWord(nouns, random))
            + threeDigitSuffix;
         default -> applyLeetVariants(pickWord(adjectives, random), random)
            + capitalizeFirst(pickWord(nouns, random))
            + (random.nextInt(2) == 0 ? "" : threeDigitSuffix + "");
      };
      return random.nextInt(4) == 0 ? lowercaseFirst(candidateNickname) : candidateNickname;
   }

   private NicknameGenerator() {
   }

   private static String pickWord(String[] words, ThreadLocalRandom random) {
      return words[random.nextInt(words.length)];
   }

   private static String lowercaseFirst(String text) {
      return text.isEmpty()
         ? text
         : Character.toLowerCase(text.charAt(0)) + text.substring(1);
   }

   public static String generate() {
      return generate((Predicate<String>)null);
   }

   private static String sanitize(String nickname) {
      StringBuilder sanitizedNickname = new StringBuilder(nickname.replaceAll(INVALID_CHARACTERS_REGEX, ""));
      if (sanitizedNickname.length() > 16) {
         sanitizedNickname = new StringBuilder(sanitizedNickname.substring(0, 16));
      }

      while (sanitizedNickname.length() < 3) {
         sanitizedNickname.append(SHORT_NAME_PADDING);
      }

      return sanitizedNickname.toString();
   }
}
