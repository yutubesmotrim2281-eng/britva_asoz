package sg;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

public final class FunTimeApiClient {
   private static final String ЬЭ = "https://api.funtime.su/method/";
   private static final int Йз = 7000;
   public static final long longValue = 25000L;
   public static final long longValue4 = 15000L;
   public static final long longValue2 = 1800000L;
   private static final long longValue3 = 3000L;
   private static final ExecutorService REQUEST_EXECUTOR = Executors.newFixedThreadPool(2, requestTask -> {
      Thread apiThread = new Thread(requestTask, sg.FunTimeApiClient.API_THREAD_NAME);
      apiThread.setDaemon(true);
      return apiThread;
   });
   private static final Map<String, sg.FunTimeApiClient.CacheEntry> RESPONSE_CACHE = new ConcurrentHashMap<>();
   private static final Map<String, List<Consumer<sg.FunTimeApiClient.Result>>> PENDING_CALLBACKS = new ConcurrentHashMap<>();
   private static final int ЙС = 6;
   private static final String SERVERS_INFO_METHOD = "servers-info";
   private static final long SERVERS_INFO_TTL_MILLIS = 1800000L;
   private static final String EVENTS_INFO_METHOD = "events-info";
   private static final long EVENTS_INFO_TTL_MILLIS = 25000L;
   private static final String ALL_SERVER_TYPES = "all";
   private static final String MINES_INFO_METHOD = "mines-info";
   private static final long MINES_INFO_TTL_MILLIS = 15000L;
   private static final String MISSING_TOKEN_ERROR = "Токен не задан. Задай его: .ft token <токен>";
   private static final String ALL_TOKENS_UNAUTHORIZED_ERROR = "Ни один токен не принят (401)";
   private static final String ALL_TOKENS_RATE_LIMITED_ERROR = "Все токены сейчас в лимите, попробуй через секунду";
   private static final String HTTP_GET = "GET";
   private static final String AUTH_TOKEN_HEADER = "Authorization-Token";
   private static final String ACCEPT_HEADER = "Accept";
   private static final String JSON_CONTENT_TYPE = "application/json";
   private static final String USER_AGENT_HEADER = "User-Agent";
   private static final String USER_AGENT = "Britva/1.5";
   private static final String RETRY_AFTER_HEADER = "Retry-After";
   private static final String ERROR_CODE_PRESENCE_KEY = "code";
   private static final String ERROR_CODE_PRIMITIVE_KEY = "code";
   private static final String ERROR_CODE_THRESHOLD_KEY = "code";
   private static final String ERROR_CODE_VALUE_KEY = "code";
   private static final String SUCCESS_PRESENCE_KEY = "success";
   private static final String SUCCESS_PRIMITIVE_KEY = "success";
   private static final String SUCCESS_VALUE_KEY = "success";
   private static final String RESPONSE_PAYLOAD_KEY = "response";
   private static final String ERROR_MESSAGE_HYPHEN_KEY = "error-message";
   private static final String ERROR_MESSAGE_CAMEL_KEY = "errorMessage";
   private static final String MESSAGE_KEY = "message";
   private static final String ERROR_KEY = "error";
   private static final String UNAUTHORIZED_ERROR = "Токен не принят (401). Задай его: .ft token <токен>";
   private static final String TOKEN_RATE_LIMIT_ERROR = "Лимит запросов по токену (402)";
   private static final String INVALID_REQUEST_ERROR = "Ошибка обработки запроса (403) — проверь параметры";
   private static final String METHOD_NOT_FOUND_ERROR = "Метод или сервер не найден (404)";
   private static final long FAILURE_RESPONSE_TTL_MILLIS = 3000L;
   private static final String EMPTY_SERVER_LIST_ERROR = "servers-info вернул пустой список серверов";
   private static final String SERVER_TYPES_SEPARATOR = ",";
   private static final String EMPTY_RESPONSE_ERROR = "Пустой ответ";
   private static final String API_THREAD_NAME = "funtime-api";

   public static void requestEvents(String eventType, String serverTypes, Consumer<sg.FunTimeApiClient.Result> callback) {
      if (!ALL_SERVER_TYPES.equalsIgnoreCase(serverTypes)) {
         requestEventsForServerTypes(eventType, sg.AnarchyServerNames.limitServerList(serverTypes), callback);
      } else {
         requestServersInfo(
            serverListResult -> {
               if (!serverListResult.ok()) {
                  callback.accept(serverListResult);
               } else {
                  sg.AnarchyServerNames.acceptServerList(serverListResult.response());
                  List<String> knownServers = sg.AnarchyServerNames.knownServers();
                  if (knownServers.isEmpty()) {
                     callback.accept(new sg.FunTimeApiClient.Result(false, serverListResult.code(), EMPTY_SERVER_LIST_ERROR, null, serverListResult.raw()));
                  } else {
                     List<List<String>> serverBatches = new ArrayList<>();

                     for (int batchStart = 0; batchStart < knownServers.size(); batchStart += 30) {
                        serverBatches.add(
                           knownServers.subList(
                              batchStart, Math.min(knownServers.size(), batchStart + 30)
                           )
                        );
                     }

                     JsonElement[] batchResponses = new JsonElement[serverBatches.size()];
                     String[] batchErrors = new String[serverBatches.size()];
                     StringBuilder combinedRawResponses = new StringBuilder();
                     int[] pendingBatches = new int[]{serverBatches.size()};

                     for (int batchIndex = 0; batchIndex < serverBatches.size(); batchIndex++) {
                        int responseIndex = batchIndex;
                        requestEventsForServerTypes(
                           eventType,
                           String.join(SERVER_TYPES_SEPARATOR, serverBatches.get(batchIndex)),
                           batchResult -> {
                              if (batchResult.ok()) {
                                 batchResponses[responseIndex] = batchResult.response();
                              } else {
                                 batchErrors[responseIndex] = batchResult.error();
                              }

                              if (combinedRawResponses.length() > 0) {
                                 combinedRawResponses.append(System.lineSeparator());
                              }

                              combinedRawResponses.append(batchResult.raw() == null ? "" : batchResult.raw());
                              if (--pendingBatches[0] <= 0) {
                                 JsonElement mergedResponse = mergeResponses(batchResponses);
                                 String firstBatchError = firstNonNullError(batchErrors);
                                 if (mergedResponse == null) {
                                    callback.accept(
                                       new sg.FunTimeApiClient.Result(
                                          false,
                                          0,
                                          firstBatchError == null ? EMPTY_RESPONSE_ERROR : firstBatchError,
                                          null,
                                          combinedRawResponses.toString()
                                       )
                                    );
                                 } else {
                                    callback.accept(
                                       new sg.FunTimeApiClient.Result(
                                          true,
                                          200,
                                          firstBatchError == null ? "" : firstBatchError,
                                          mergedResponse,
                                          combinedRawResponses.toString()
                                       )
                                    );
                                 }
                              }
                           }
                        );
                     }
                  }
               }
            }
         );
      }
   }

   private static String readResponseText(InputStream inputStream) throws Exception {
      if (inputStream == null) {
         return "";
      }

      StringBuilder responseText = new StringBuilder();

      String line;
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
         while ((line = reader.readLine()) != null) {
            responseText.append(line);
         }
      }

      return responseText.toString();
   }

   private static void requestCached(
      String method, String query, long cacheTtlMillis, Consumer<sg.FunTimeApiClient.Result> callback
   ) {
      String cacheKey = method + "?" + query;
      sg.FunTimeApiClient.CacheEntry cachedEntry = RESPONSE_CACHE.get(cacheKey);
      if (cachedEntry != null && cachedEntry.fresh(System.currentTimeMillis())) {
         dispatchResult(callback, cachedEntry.result());
      } else {
         boolean firstRequest;
         synchronized (PENDING_CALLBACKS) {
            List<Consumer<sg.FunTimeApiClient.Result>> pendingCallbacks = PENDING_CALLBACKS.get(cacheKey);
            firstRequest = pendingCallbacks == null;
            if (firstRequest) {
               pendingCallbacks = new ArrayList<>();
               PENDING_CALLBACKS.put(cacheKey, pendingCallbacks);
            }

            pendingCallbacks.add(callback);
         }

         if (firstRequest) {
            REQUEST_EXECUTOR.submit(
               () -> {
                  sg.FunTimeApiClient.Result requestResult;
                  try {
                     requestResult = requestWithAvailableKeys(method, query);
                  } catch (Throwable requestFailure) {
                     sg.ClientConsoleLog.error("funtime api " + method + ": " + requestFailure);
                     requestResult = new sg.FunTimeApiClient.Result(
                        false, 0, "Нет связи с api.funtime.su (" + requestFailure.getClass().getSimpleName() + ")", null, ""
                     );
                  }

                  RESPONSE_CACHE.put(
                     cacheKey,
                     new sg.FunTimeApiClient.CacheEntry(
                        requestResult, System.currentTimeMillis(), requestResult.ok() ? cacheTtlMillis : FAILURE_RESPONSE_TTL_MILLIS
                     )
                  );
                  List<Consumer<sg.FunTimeApiClient.Result>> completedCallbacks;
                  synchronized (PENDING_CALLBACKS) {
                     completedCallbacks = PENDING_CALLBACKS.remove(cacheKey);
                  }

                  if (completedCallbacks != null) {
                     sg.FunTimeApiClient.Result completedResult = requestResult;
                     completedCallbacks.forEach(
                        completedCallback -> dispatchResult((Consumer<sg.FunTimeApiClient.Result>)completedCallback, completedResult)
                     );
                  }
               }
            );
         }
      }
   }

   private static void dispatchResult(Consumer<sg.FunTimeApiClient.Result> callback, sg.FunTimeApiClient.Result result) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null) {
         callback.accept(result);
      } else {
         minecraft.execute(() -> {
            try {
               callback.accept(result);
            } catch (Throwable callbackFailure) {
               sg.ClientConsoleLog.error("funtime api callback: " + callbackFailure);
            }
         });
      }
   }

   private static int readRetryAfterSeconds(HttpURLConnection connection) {
      try {
         String retryAfterHeader = connection.getHeaderField(RETRY_AFTER_HEADER);
         if (retryAfterHeader != null && !retryAfterHeader.isBlank()) {
            int retryAfterSeconds = Integer.parseInt(retryAfterHeader.trim());
            return retryAfterSeconds > 0 && retryAfterSeconds <= 3600 ? retryAfterSeconds : 0;
         } else {
            return 0;
         }
      } catch (Throwable invalidRetryHeader) {
         return 0;
      }
   }

   private static String responseCodeError(int responseCode) {
      return switch (responseCode) {
         case 401 -> UNAUTHORIZED_ERROR;
         case 402 -> TOKEN_RATE_LIMIT_ERROR;
         case 403 -> INVALID_REQUEST_ERROR;
         case 404 -> METHOD_NOT_FOUND_ERROR;
         default -> "Сервер ответил кодом " + responseCode;
      };
   }

   public static void requestServersInfo(Consumer<sg.FunTimeApiClient.Result> callback) {
      requestCached(SERVERS_INFO_METHOD, "", SERVERS_INFO_TTL_MILLIS, callback);
   }

   private static sg.FunTimeApiClient.Result parseResponse(int httpResponseCode, String rawResponse) {
      if (rawResponse != null && !rawResponse.isBlank()) {
         JsonElement responseElement;
         try {
            responseElement = JsonParser.parseString(rawResponse);
         } catch (Exception invalidJson) {
            return new sg.FunTimeApiClient.Result(
               false, httpResponseCode, "Сервер ответил не-JSON (код " + httpResponseCode + ")", null, rawResponse
            );
         }

         if (!responseElement.isJsonObject()) {
            return new sg.FunTimeApiClient.Result(false, httpResponseCode, responseCodeError(httpResponseCode), responseElement, rawResponse);
         } else {
            JsonObject responseObject = responseElement.getAsJsonObject();
            if (responseObject.has(ERROR_CODE_PRESENCE_KEY)
               && responseObject.get(ERROR_CODE_PRIMITIVE_KEY).isJsonPrimitive()
               && responseObject.get(ERROR_CODE_THRESHOLD_KEY).getAsInt() >= 400) {
               int apiErrorCode = responseObject.get(ERROR_CODE_VALUE_KEY).getAsInt();
               return new sg.FunTimeApiClient.Result(
                  false, apiErrorCode, extractErrorMessage(responseObject, responseCodeError(apiErrorCode)), null, rawResponse
               );
            } else {
               boolean success = responseObject.has(SUCCESS_PRESENCE_KEY)
                  && responseObject.get(SUCCESS_PRIMITIVE_KEY).isJsonPrimitive()
                  && responseObject.get(SUCCESS_VALUE_KEY).getAsBoolean();
               JsonElement responsePayload = responseObject.get(RESPONSE_PAYLOAD_KEY);
               return success || httpResponseCode >= 200 && httpResponseCode < 300 && responsePayload != null
                  ? new sg.FunTimeApiClient.Result(true, httpResponseCode, "", responsePayload, rawResponse)
                  : new sg.FunTimeApiClient.Result(
                     false,
                     httpResponseCode,
                     extractErrorMessage(responseObject, responseCodeError(httpResponseCode)),
                     responsePayload,
                     rawResponse
                  );
            }
         }
      } else {
         return new sg.FunTimeApiClient.Result(false, httpResponseCode, responseCodeError(httpResponseCode), null, "");
      }
   }

   public static void clearCache() {
      RESPONSE_CACHE.clear();
   }

   private static String firstNonNullError(String[] errors) {
      for (String error : errors) {
         if (error != null) {
            return error;
         }
      }

      return null;
   }

   private static sg.FunTimeApiClient.Result requestWithAvailableKeys(String method, String query) throws Exception {
      List<String> availableKeys = sg.FunTimeApiKeyPool.availableKeys();
      if (availableKeys.isEmpty()) {
         String cooldownKey = sg.FunTimeApiKeyPool.earliestCooldownKey();
         if (cooldownKey != null) {
            availableKeys = List.of(cooldownKey);
         }
      }

      if (availableKeys.isEmpty()) {
         return new sg.FunTimeApiClient.Result(false, 401, MISSING_TOKEN_ERROR, null, "");
      }

      sg.FunTimeApiClient.Result lastFailedResult = null;
      int attemptCount = 0;

      for (String apiKey : availableKeys) {
         if (attemptCount++ >= 6) {
            break;
         }

         sg.FunTimeApiClient.RequestAttempt requestAttempt = requestWithKey(apiKey, method, query);
         sg.FunTimeApiClient.Result attemptResult = requestAttempt.result();
         if (attemptResult.code() == 402) {
            sg.FunTimeApiKeyPool.applyRetryDelay(apiKey, requestAttempt.retryAfter());
            lastFailedResult = attemptResult;
         } else {
            if (attemptResult.code() != 401) {
               if (attemptResult.ok()) {
                  sg.FunTimeApiKeyPool.clearCooldown(apiKey);
               }

               return attemptResult;
            }

            sg.FunTimeApiKeyPool.quarantineUnauthorizedKey(apiKey);
            lastFailedResult = attemptResult;
         }
      }

      boolean allUnauthorized = lastFailedResult != null && lastFailedResult.code() == 401;
      return new sg.FunTimeApiClient.Result(
         false,
         allUnauthorized ? 401 : 402,
         allUnauthorized ? ALL_TOKENS_UNAUTHORIZED_ERROR : ALL_TOKENS_RATE_LIMITED_ERROR,
         null,
         lastFailedResult == null ? "" : lastFailedResult.raw()
      );
   }

   private static JsonElement mergeResponses(JsonElement[] responses) {
      JsonArray mergedArray = new JsonArray();
      JsonObject mergedObject = new JsonObject();
      boolean hasResponse = false;

      for (JsonElement response : responses) {
         if (response != null && !response.isJsonNull()) {
            hasResponse = true;
            if (response.isJsonArray()) {
               response.getAsJsonArray().forEach(mergedArray::add);
            } else if (response.isJsonObject()) {
               response.getAsJsonObject()
                  .entrySet()
                  .forEach(responseEntry -> mergedObject.add(responseEntry.getKey(), responseEntry.getValue()));
            } else {
               mergedArray.add(response);
            }
         }
      }

      if (!hasResponse) {
         return null;
      }

      if (mergedObject.size() == 0) {
         return mergedArray;
      }

      if (mergedArray.size() == 0) {
         return mergedObject;
      }

      mergedArray.add(mergedObject);
      return mergedArray;
   }

   public static void requestEventsForServerTypes(String eventType, String serverTypes, Consumer<sg.FunTimeApiClient.Result> callback) {
      String query = "event-type=" + encodeQueryValue(eventType) + "&server-type=" + encodeQueryValue(serverTypes);
      requestCached(EVENTS_INFO_METHOD, query, EVENTS_INFO_TTL_MILLIS, callback);
   }

   private static sg.FunTimeApiClient.RequestAttempt requestWithKey(String apiKey, String method, String query) throws Exception {
      String requestUrl = "https://api.funtime.su/method/"
         + method
         + (query != null && !query.isEmpty() ? "?" + query : "");
      HttpURLConnection connection = (HttpURLConnection)URI.create(requestUrl).toURL().openConnection();

      try {
         connection.setRequestMethod(HTTP_GET);
         connection.setConnectTimeout(7000);
         connection.setReadTimeout(7000);
         connection.setRequestProperty(AUTH_TOKEN_HEADER, apiKey == null ? "" : apiKey);
         connection.setRequestProperty(ACCEPT_HEADER, JSON_CONTENT_TYPE);
         connection.setRequestProperty(USER_AGENT_HEADER, USER_AGENT);
         int responseCode = connection.getResponseCode();
         String rawResponse = readResponseText(
            responseCode >= 400 ? connection.getErrorStream() : connection.getInputStream()
         );
         return new sg.FunTimeApiClient.RequestAttempt(parseResponse(responseCode, rawResponse), readRetryAfterSeconds(connection));
      } finally {
         connection.disconnect();
      }
   }

   private static String extractErrorMessage(JsonObject responseObject, String fallbackError) {
      for (String errorField : new String[]{ERROR_MESSAGE_HYPHEN_KEY, ERROR_MESSAGE_CAMEL_KEY, MESSAGE_KEY, ERROR_KEY}) {
         if (responseObject.has(errorField) && responseObject.get(errorField).isJsonPrimitive()) {
            String errorMessage = responseObject.get(errorField).getAsString();
            if (!errorMessage.isBlank()) {
               return errorMessage;
            }
         }
      }

      return fallbackError;
   }

   private FunTimeApiClient() {
   }

   public static void requestMinesInfo(String serverTypes, Consumer<sg.FunTimeApiClient.Result> callback) {
      requestCached(MINES_INFO_METHOD, "server-types=" + encodeQueryValue(serverTypes), MINES_INFO_TTL_MILLIS, callback);
   }

   private static String encodeQueryValue(String queryValue) {
      return URLEncoder.encode(queryValue == null ? "" : queryValue, StandardCharsets.UTF_8);
   }

   public record Result(boolean ok, int code, String error, JsonElement response, String raw) {
   }

   private record CacheEntry(sg.FunTimeApiClient.Result result, long at, long ttl) {
      boolean fresh(long nowMillis) {
         return nowMillis - this.at < this.ttl;
      }
   }

   private record RequestAttempt(sg.FunTimeApiClient.Result result, int retryAfter) {
   }
}
