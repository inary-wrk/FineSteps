# FineSteps 0.3

Experimental Spotify volume steps for Android 13+. No root, Shizuku, custom volume panel, network or screen reading. The accessibility service sees key events and consumes volume keys when it has a Spotify session and media is playing. Android decides when to show its volume panel. The native index does not change on every press.

Build with Gradle 8.9, JDK 17, Android SDK 35 and build tools 35.0.0 using gradle assembleDebug. GitHub Actions checks the step arithmetic, assembles and checks a debug APK. Each fresh runner may sign with a different debug key, requiring uninstall before reinstall.

Enable FineSteps in Accessibility, restart Spotify and play locally. Check the app status. Start quietly at 2×, above the first audible index. Press down twice then up twice and compare. Check Bluetooth and speaker separately, pause music, test calls, change output and disable the service. Stop playback before disabling to avoid a jump when attenuation clears.

Limits: requires Spotify to broadcast an audio session and Android to allow DynamicsProcessing on that output. The package extra is a hint, not verified identity. Other simultaneous audio apps may also be affected by the system index. The dB curve is an estimate, especially with Bluetooth absolute volume. The effect can conflict with other equalizers. This is an untested prototype.

## Service diagnostics
The app shows its own enabled setting, Android service connection, whether a volume key reached the service since connection, and session state separately. The only window events requested are for FineSteps itself. No window contents are read. This diagnostic build cannot force Android to bind the service. No events or package lists are persisted.
