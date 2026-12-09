# ProGuard / R8 rules — SmartRoomMonitor

# Pertahankan nomor baris agar stack trace crash tetap terbaca
-keepattributes SourceFile,LineNumberTable

# Pertahankan model domain dan entity Room (keamanan terhadap refleksi/serialisasi)
-keep class com.smartroommonitor.domain.model.** { *; }
-keep class com.smartroommonitor.data.local.** { *; }
