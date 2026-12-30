package dev.feuscel.lifeisshort

import android.content.Context
import androidx.core.content.edit

/** Per-app master and source preferences shared by the UI and accessibility service. */
object ScrollBlockerSettings {
    /**
     * Maps Android packages to stored preferences. Keep [settingsKey] stable across
     * upgrades and resolve events through [TargetApp.fromPackage] so regional TikTok
     * packages share the same switches.
     */
    enum class TargetApp(val packageName: String, val settingsKey: String) {
        INSTAGRAM("com.instagram.android", "instagram"),
        YOUTUBE("com.google.android.youtube", "youtube"),
        TIKTOK("com.zhiliaoapp.musically", "tiktok");

        companion object {
            fun fromPackage(name: String?): TargetApp? = when (name) {
                "com.ss.android.ugc.trill" -> TIKTOK
                else -> entries.firstOrNull { it.packageName == name }
            }
        }
    }

    enum class Source(val settingsKey: String) {
        HOME_FEED("home_feed"),
        REELS_TAB("reels_tab"),
        DIRECT_MESSAGES("direct_messages")
    }

    private const val PREFERENCES_NAME = "scroll_blocker_settings"
    private const val INSTAGRAM_SETTINGS_INITIALIZED = "instagram_settings_initialized"

    fun isAppEnabled(context: Context, app: TargetApp): Boolean {
        initializeAppPreferences(context, app)
        return preferences(context).getBoolean(appKey(app, "enabled"), false)
    }

    fun setAppEnabled(context: Context, app: TargetApp, enabled: Boolean) {
        initializeAppPreferences(context, app)
        preferences(context).edit().putBoolean(appKey(app, "enabled"), enabled).apply()
    }

    internal fun blockTikTokDmVideos(context: Context) =
        preferences(context).getBoolean(appKey(TargetApp.TIKTOK, "dm_videos"), false)

    internal fun setBlockTikTokDmVideos(context: Context, enabled: Boolean) {
        preferences(context).edit { putBoolean(appKey(TargetApp.TIKTOK, "dm_videos"), enabled) }
    }

    /**
     * Update all three feeds and shared videos together. The separate app switch
     * pauses blocking without erasing these choices.
     */
    internal fun setAllTikTok(context: Context, enabled: Boolean) {
        preferences(context).edit {
            TikTokFeed.entries.forEach { putBoolean(appKey(TargetApp.TIKTOK, it.key), enabled) }
            putBoolean(appKey(TargetApp.TIKTOK, "dm_videos"), enabled)
        }
    }

    internal fun tikTokFeeds(context: Context): Set<TikTokFeed> {
        val prefs = preferences(context)
        return TikTokFeed.entries.filterTo(mutableSetOf()) {
            prefs.getBoolean(appKey(TargetApp.TIKTOK, it.key), it == TikTokFeed.FOR_YOU)
        }
    }

    internal fun setTikTokFeeds(context: Context, feeds: Set<TikTokFeed>) {
        preferences(context).edit {
            TikTokFeed.entries.forEach { putBoolean(appKey(TargetApp.TIKTOK, it.key), it in feeds) }
        }
    }

    fun isSourceBlocked(context: Context, app: TargetApp, source: Source): Boolean {
        initializeAppPreferences(context, app)
        return preferences(context).getBoolean(sourceKey(app, source), false)
    }

    fun setSourceBlocked(context: Context, app: TargetApp, source: Source, blocked: Boolean) {
        initializeAppPreferences(context, app)
        preferences(context).edit().putBoolean(sourceKey(app, source), blocked).apply()
    }

    fun areAllSourcesBlocked(context: Context, app: TargetApp): Boolean =
        Source.entries.all { isSourceBlocked(context, app, it) }

    fun setAllSourcesBlocked(context: Context, app: TargetApp, blocked: Boolean) {
        initializeAppPreferences(context, app)
        preferences(context).edit().apply {
            Source.entries.forEach { putBoolean(sourceKey(app, it), blocked) }
        }.apply()
    }

    internal fun blockingConfiguration(context: Context, app: TargetApp): BlockingConfiguration {
        initializeAppPreferences(context, app)
        val prefs = preferences(context)
        return BlockingConfiguration(
            enabled = prefs.getBoolean(appKey(app, "enabled"), false),
            blockedSources = Source.entries.filterTo(mutableSetOf()) {
                prefs.getBoolean(sourceKey(app, it), false)
            }
        )
    }

    /** Migrate the existing Instagram source choices without changing their behavior. */
    private fun initializeAppPreferences(context: Context, app: TargetApp) {
        if (app != TargetApp.INSTAGRAM) return
        val prefs = preferences(context)
        if (prefs.getBoolean(INSTAGRAM_SETTINGS_INITIALIZED, false)) return

        synchronized(this) {
            if (prefs.getBoolean(INSTAGRAM_SETTINGS_INITIALIZED, false)) return

            val migrated = migrateInstagramSettings(prefs.all)

            prefs.edit()
                .putBoolean(appKey(TargetApp.INSTAGRAM, "enabled"), migrated.enabled)
                .putBoolean(
                    sourceKey(TargetApp.INSTAGRAM, Source.HOME_FEED),
                    migrated.homeFeedBlocked
                )
                .putBoolean(
                    sourceKey(TargetApp.INSTAGRAM, Source.REELS_TAB),
                    migrated.reelsTabBlocked
                )
                .putBoolean(
                    sourceKey(TargetApp.INSTAGRAM, Source.DIRECT_MESSAGES),
                    migrated.directMessagesBlocked
                )
                .putBoolean(INSTAGRAM_SETTINGS_INITIALIZED, true)
                .apply()
        }
    }

    private fun appKey(app: TargetApp, key: String) = "${app.settingsKey}.$key"

    private fun sourceKey(app: TargetApp, source: Source) = appKey(app, source.settingsKey)

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
}

internal data class MigratedInstagramSettings(
    val enabled: Boolean,
    val homeFeedBlocked: Boolean,
    val reelsTabBlocked: Boolean,
    val directMessagesBlocked: Boolean
)

/** Pure migration mapping so legacy defaults and selections can be tested on the JVM. */
internal fun migrateInstagramSettings(existing: Map<String, *>): MigratedInstagramSettings {
    fun boolean(key: String, default: Boolean) = existing[key] as? Boolean ?: default

    val oldSourcesInitialized = boolean("source_preferences_initialized", false)
    val legacyBlockingEnabled = boolean("blocking_enabled", true)
    return MigratedInstagramSettings(
        enabled = if (oldSourcesInitialized) true else legacyBlockingEnabled,
        homeFeedBlocked = if (oldSourcesInitialized) {
            boolean("block_home_feed", false)
        } else {
            false
        },
        reelsTabBlocked = if (oldSourcesInitialized) {
            boolean("block_reels_tab", legacyBlockingEnabled)
        } else {
            legacyBlockingEnabled
        },
        directMessagesBlocked = if (oldSourcesInitialized) {
            boolean("block_direct_messages", false)
        } else {
            false
        }
    )
}
