package com.tiger.mask

import android.os.Bundle
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import com.tiger.mask.bridge.CrashMethodChannel
import com.tiger.mask.bridge.HookTracerEventChannel
import com.tiger.mask.bridge.ProxyMethodChannel
import com.tiger.mask.bridge.TigerMethodChannel
import com.tiger.mask.crash.CrashReporter
import com.tiger.mask.data.ProfileRepository
import com.tiger.mask.data.db.ProfileDatabase
import com.tiger.mask.proxy.ProxyEngine
import com.tiger.mask.root.TigerdClient

/**
 * Tiger's main Flutter activity.
 *
 * Configures the Flutter engine with all platform channels the Dart side
 * talks to:
 *  - [TigerMethodChannel] on `com.tiger.mask/platform` (main bridge)
 *  - [ProxyMethodChannel] on `com.tiger.mask/proxy`
 *  - [HookTracerEventChannel] event streams for the hook tracer
 *  - [CrashMethodChannel] on `com.tiger.mask/crash`
 *
 * Also initializes the crash reporting system so that Flutter exceptions
 * are captured by the native Bugly SDK.
 */
class MainActivity : FlutterActivity() {

    private var crashMethodChannel: CrashMethodChannel? = null
    private var tigerMethodChannel: TigerMethodChannel? = null
    private var proxyMethodChannel: ProxyMethodChannel? = null
    private var hookTracerEventChannel: HookTracerEventChannel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize CrashReporter in the main app process if not already done
        // (BootGuardService runs in :boot process, so main process needs its own init)
        CrashReporter.initialize(this, isDebug = false)
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        val messenger = flutterEngine.dartExecutor.binaryMessenger
        val appContext = applicationContext
        val tigerdClient = TigerdClient()
        val profileRepository = ProfileRepository(
            ProfileDatabase.getInstance(appContext).profileDao()
        )

        // Main platform bridge (profiles, device mask, root, plugins, ...)
        tigerMethodChannel = TigerMethodChannel(
            messenger = messenger,
            context = appContext,
            profileRepository = profileRepository,
            tigerdClient = tigerdClient
        ).also { it.register() }

        // Per-app proxy configuration bridge
        proxyMethodChannel = ProxyMethodChannel(
            messenger = messenger,
            context = appContext,
            proxyEngine = ProxyEngine(appContext, tigerdClient),
            tigerdClient = tigerdClient
        ).also { it.register() }

        // Hook tracer event streams
        hookTracerEventChannel = HookTracerEventChannel(messenger)
            .also { it.register() }

        // Crash reporting MethodChannel so Flutter exceptions are
        // forwarded to the native Bugly SDK
        crashMethodChannel = CrashMethodChannel(messenger, appContext)
            .also { it.register() }
    }

    override fun cleanUpFlutterEngine(flutterEngine: FlutterEngine) {
        crashMethodChannel?.unregister()
        crashMethodChannel = null
        hookTracerEventChannel?.unregister()
        hookTracerEventChannel = null
        proxyMethodChannel?.unregister()
        proxyMethodChannel = null
        tigerMethodChannel?.unregister()
        tigerMethodChannel = null
        super.cleanUpFlutterEngine(flutterEngine)
    }
}
