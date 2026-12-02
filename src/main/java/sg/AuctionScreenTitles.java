package sg;

public final class AuctionScreenTitles {
   private static final String AUCTION_TITLE = "Аукцион";
   private static final String SEARCH_TITLE = "Поиск";
   private static final String SUSPICIOUS_TITLE = "Подозрительная";
   private static final String CATEGORY_TITLE = "Категория";

   public static boolean isAuctionTitle(String title) {
      if (title == null || title.isEmpty()) {
         return false;
      } else if (title.contains(AUCTION_TITLE)) {
         return true;
      } else if (title.contains(SEARCH_TITLE)) {
         return true;
      } else {
         return title.contains(SUSPICIOUS_TITLE) ? true : title.contains(CATEGORY_TITLE);
      }
   }

   private static int[] parsePageNumbers(String title) {
      if (title != null && !title.isEmpty()) {
         int openBracket = title.lastIndexOf(91);
         if (openBracket == -1) {
            return null;
         }

         int closeBracket = title.indexOf(93, openBracket + 1);
         if (closeBracket == -1) {
            return null;
         }

         String pagePair = title.substring(openBracket + 1, closeBracket).trim();
         int separator = pagePair.indexOf(47);
         if (separator == -1) {
            return null;
         }

         String currentPageText = pagePair.substring(0, separator).trim();
         String pageCountText = pagePair.substring(separator + 1).trim();
         if (!isInvalidPageNumber(currentPageText) && !isInvalidPageNumber(pageCountText)) {
            try {
               int currentPage = Integer.parseInt(currentPageText);
               int pageCount = Integer.parseInt(pageCountText);
               return currentPage > 0 && pageCount > 0
                  ? new int[]{currentPage, pageCount}
                  : null;
            } catch (Throwable invalidPageNumber) {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static int getCurrentPage(String title) {
      int[] pages = parsePageNumbers(title);
      return pages == null ? -1 : pages[0];
   }

   public static int getPageCount(String title) {
      int[] pages = parsePageNumbers(title);
      return pages == null ? -1 : pages[1];
   }

   private static boolean isInvalidPageNumber(String text) {
      if (text != null && !text.isEmpty()) {
         for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
            if (!Character.isDigit(text.charAt(characterIndex))) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }
}
