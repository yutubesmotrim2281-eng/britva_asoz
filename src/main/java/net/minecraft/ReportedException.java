package net.minecraft;

public class ReportedException extends RuntimeException {
   private final CrashReport report;

   public CrashReport getReport() {
      return this.report;
   }

   public ReportedException(CrashReport var1) {
      this.report = var1;
   }

   @Override
   public String getMessage() {
      return this.report.getTitle();
   }

   @Override
   public Throwable getCause() {
      return this.report.getException();
   }
}
