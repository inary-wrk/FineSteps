# FineSteps Test 0.2
Foreground-only Android 13+ experiment. Uses only MODIFY_AUDIO_SETTINGS. No accessibility service, network permission or background key interception. This branch is a diagnostic build.

Open FineSteps first. Play Spotify locally, then return to FineSteps. At low volume try 2×, two presses down and two up. The native slider moves on whole steps only. If the Spotify session broadcast or DynamicsProcessing is unavailable, normal volume handling remains. Leaving the screen clears attenuation. Session package names in broadcasts are hints, not verified identity. Bluetooth volume curves can differ from Android estimates.

Build with Gradle 8.9, JDK 17, SDK 35 and gradle assembleDebug. CI checks the step calculation, merged manifest and APK signature. Debug keys can change between builds.