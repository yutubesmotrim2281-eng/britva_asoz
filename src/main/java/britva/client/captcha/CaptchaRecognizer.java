package britva.client.captcha;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import ai.onnxruntime.OrtSession.Result;
import ai.onnxruntime.OrtSession.SessionOptions;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class CaptchaRecognizer {
   private static final String MODEL_RESOURCE = "/assets/britva/captcha.onnx";
   private static final int IMAGE_SIZE = 640;
   private static final int OUTPUT_CHANNELS = 14;
   private static final int DIGIT_CLASSES = 10;
   private static final float MIN_CONFIDENCE = 0.35F;
   private static final float NMS_THRESHOLD = 0.45F;
   private static final int DIGIT_COUNT = 5;
   private static final float LETTERBOX_FILL = 0.44705883F;
   private final OrtEnvironment environment;
   private final OrtSession session;
   private final String inputName;
   private volatile float confidence;
   private static final String MODEL_RESOURCE_LOOKUP = "/assets/britva/captcha.onnx";
   private static final String MISSING_MODEL_MESSAGE = "[AutoCaptcha] модель /assets/britva/captcha.onnx не найдена в ресурсах";
   private static final int CHANNEL_PIXELS = 409600;
   private static final int COPY_CHANNEL_PIXELS = 409600;
   private static final long TENSOR_CHANNELS = 3L;
   private static final long TENSOR_HEIGHT = 640L;
   private static final long TENSOR_WIDTH = 640L;
   private static final int INPUT_FLOAT_COUNT = 1228800;
   private static final int CHANNEL_STRIDE = 409600;
   private static final float INPUT_LETTERBOX_FILL = 0.44705883F;
   private static final double LETTERBOX_WIDTH = 640.0;
   private static final double LETTERBOX_HEIGHT = 640.0;
   private static final double DESTINATION_Y_CENTER = 0.5;
   private static final double SOURCE_Y_CENTER = 0.5;
   private static final double DESTINATION_X_CENTER = 0.5;
   private static final double SOURCE_X_CENTER = 0.5;
   private static final double PIXEL_CHANNEL_SCALE = 255.0;
   private static final float DETECTION_CONFIDENCE_THRESHOLD = 0.35F;
   private static final float SUPPRESSION_IOU_THRESHOLD = 0.45F;
   private static final float MIN_UNION_AREA = 1.0E-6F;

   private String decodeDetections(float[][] output) {
      if (output.length < 14) {
         return "";
      }

      int detectionCount = output[0].length;
      List<float[]> detections = new ArrayList<>();

      for (int index = 0; index < detectionCount; index++) {
         int digit = -1;
         float score = DETECTION_CONFIDENCE_THRESHOLD;

         for (int classIndex = 0; classIndex < 10; classIndex++) {
            float classScore = output[4 + classIndex][index];
            if (classScore > score) {
               score = classScore;
               digit = classIndex;
            }
         }

         if (digit >= 0) {
            float centerX = output[0][index];
            float centerY = output[1][index];
            float width = output[2][index];
            float height = output[3][index];
            if (!(width <= 1.0F) && !(height <= 1.0F)) {
               detections.add(
                  new float[]{
                     centerX - width / 2.0F,
                     centerY - height / 2.0F,
                     centerX + width / 2.0F,
                     centerY + height / 2.0F,
                     score,
                     digit
                  }
               );
            }
         }
      }

      List<float[]> selectedDetections = this.suppressOverlappingDetections(detections);
      if (selectedDetections.size() < 5) {
         return "";
      }

      selectedDetections.sort((firstDetection, secondDetection) -> Float.compare(secondDetection[4], firstDetection[4]));
      if (selectedDetections.size() > 5) {
         selectedDetections = new ArrayList<>(selectedDetections.subList(0, 5));
      }

      selectedDetections.sort(Comparator.comparingDouble(detection -> detection[0]));
      StringBuilder result = new StringBuilder(5);
      float minConfidence = 1.0F;

      for (float[] detection : selectedDetections) {
         result.append((int)detection[5]);
         minConfidence = Math.min(minConfidence, detection[4]);
      }

      this.confidence = minConfidence;
      return result.length() == 5 ? result.toString() : "";
   }

   private CaptchaRecognizer(OrtEnvironment environment, OrtSession session, String inputName) {
      this.environment = environment;
      this.session = session;
      this.inputName = inputName;
   }

   public static CaptchaRecognizer load() {
      try (InputStream modelStream = CaptchaRecognizer.class.getResourceAsStream(MODEL_RESOURCE_LOOKUP)) {
         if (modelStream == null) {
            System.out.println(MISSING_MODEL_MESSAGE);
            return null;
         } else {
            byte[] modelBytes = modelStream.readAllBytes();
            OrtEnvironment environment = OrtEnvironment.getEnvironment();
            OrtSession session = environment.createSession(modelBytes, new SessionOptions());
            return new CaptchaRecognizer(
               environment, session, session.getInputNames().iterator().next()
            );
         }
      } catch (Throwable loadFailure) {
         System.out.println("[AutoCaptcha] модель не загрузилась — " + loadFailure);
         return null;
      }
   }

   public float getConfidence() {
      return this.confidence;
   }

   private List<float[]> suppressOverlappingDetections(List<float[]> detections) {
      detections.sort((firstDetection, secondDetection) -> Float.compare(secondDetection[4], firstDetection[4]));
      List<float[]> keptDetections = new ArrayList<>();

      for (float[] detection : detections) {
         boolean suppressed = false;

         for (float[] keptDetection : keptDetections) {
            if (this.intersectionOverUnion(detection, keptDetection) > SUPPRESSION_IOU_THRESHOLD) {
               suppressed = true;
               break;
            }
         }

         if (!suppressed) {
            keptDetections.add(detection);
         }
      }

      return keptDetections;
   }

   private float intersectionOverUnion(float[] firstBox, float[] secondBox) {
      float left = Math.max(firstBox[0], secondBox[0]);
      float top = Math.max(firstBox[1], secondBox[1]);
      float right = Math.min(firstBox[2], secondBox[2]);
      float bottom = Math.min(firstBox[3], secondBox[3]);
      float intersectionArea = Math.max(0.0F, right - left)
         * Math.max(0.0F, bottom - top);
      float unionArea = (firstBox[2] - firstBox[0]) * (firstBox[3] - firstBox[1])
         + (secondBox[2] - secondBox[0]) * (secondBox[3] - secondBox[1])
         - intersectionArea;
      return unionArea <= MIN_UNION_AREA ? 0.0F : intersectionArea / unionArea;
   }

   public String recognize(int[] pixels, int width, int height) {
      try {
         float[] input = this.preprocessImage(pixels, width, height);
         float[][][] channelCopies = new float[1][3][CHANNEL_PIXELS];

         for (int channelIndex = 0; channelIndex < 3; channelIndex++) {
            System.arraycopy(
               input, channelIndex * 640 * 640, channelCopies[0][channelIndex], 0, COPY_CHANNEL_PIXELS
            );
         }

         FloatBuffer inputBuffer = ByteBuffer.allocateDirect(input.length * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer();
         inputBuffer.put(input).flip();

         try (
            OnnxTensor tensor = OnnxTensor.createTensor(this.environment, inputBuffer, new long[]{1L, TENSOR_CHANNELS, TENSOR_HEIGHT, TENSOR_WIDTH});
            Result inferenceResult = this.session.run(Collections.singletonMap(this.inputName, tensor));
         ) {
            float[][][] output = (float[][][])inferenceResult.get(0).getValue();
            return this.decodeDetections(output[0]);
         }
      } catch (Throwable recognitionFailure) {
         System.out.println("[AutoCaptcha] распознавание не удалось — " + recognitionFailure);
         return "";
      }
   }

   private float[] preprocessImage(int[] pixels, int width, int height) {
      float[] input = new float[INPUT_FLOAT_COUNT];
      int channelStride = CHANNEL_STRIDE;

      for (int index = 0; index < input.length; index++) {
         input[index] = INPUT_LETTERBOX_FILL;
      }

      double scale = Math.min(LETTERBOX_WIDTH / width, LETTERBOX_HEIGHT / height);
      int resizedWidth = Math.max(1, (int)Math.round(width * scale));
      int resizedHeight = Math.max(1, (int)Math.round(height * scale));
      int paddingX = (640 - resizedWidth) / 2;
      int paddingY = (640 - resizedHeight) / 2;

      for (int destinationY = 0; destinationY < resizedHeight; destinationY++) {
         double sourceY = (destinationY + DESTINATION_Y_CENTER) / scale - SOURCE_Y_CENTER;
         int topY = (int)Math.floor(sourceY);
         double yWeight = sourceY - topY;
         int bottomY = Math.min(height - 1, Math.max(0, topY + 1));
         topY = Math.min(height - 1, Math.max(0, topY));

         for (int destinationX = 0; destinationX < resizedWidth; destinationX++) {
            double sourceX = (destinationX + DESTINATION_X_CENTER) / scale - SOURCE_X_CENTER;
            int leftX = (int)Math.floor(sourceX);
            double xWeight = sourceX - leftX;
            int rightX = Math.min(width - 1, Math.max(0, leftX + 1));
            leftX = Math.min(width - 1, Math.max(0, leftX));
            int destinationIndex = (paddingY + destinationY) * 640
               + paddingX
               + destinationX;

            for (int channelIndex = 0; channelIndex < 3; channelIndex++) {
               int channelShift = 16 - channelIndex * 8;
               double topLeft = pixels[topY * width
                        + leftX]
                     >> channelShift
                  & 0xFF;
               double topRight = pixels[topY * width
                        + rightX]
                     >> channelShift
                  & 0xFF;
               double bottomLeft = pixels[bottomY * width
                        + leftX]
                     >> channelShift
                  & 0xFF;
               double bottomRight = pixels[bottomY * width
                        + rightX]
                     >> channelShift
                  & 0xFF;
               double topValue = topLeft
                  + (topRight - topLeft) * xWeight;
               double bottomValue = bottomLeft
                  + (bottomRight - bottomLeft) * xWeight;
               input[channelStride * channelIndex + destinationIndex] = (float)(
                  (topValue + (bottomValue - topValue) * yWeight) / PIXEL_CHANNEL_SCALE
               );
            }
         }
      }

      return input;
   }

   public void close() {
      try {
         this.session.close();
      } catch (Throwable closeFailure) {
      }
   }
}
