# PdfBox-Android: optional JPEG2000 decoder is not bundled.
-dontwarn com.gemalto.jp2.**
# PdfBox loads security handlers and filters reflectively.
-keep class com.tom_roush.pdfbox.pdmodel.encryption.** { *; }
-keep class com.tom_roush.pdfbox.filter.** { *; }
