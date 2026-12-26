# Keep the accessibility service entry points referenced from the manifest.
-keep class com.switchcontrol.app.accessibility.SwitchAccessibilityService { *; }
-keep class com.switchcontrol.app.service.ScanForegroundService { *; }

# Settings persist enum names in DataStore, so enum constants must keep their
# names and members through R8.
-keepclassmembers enum com.switchcontrol.app.domain.model.** { *; }
