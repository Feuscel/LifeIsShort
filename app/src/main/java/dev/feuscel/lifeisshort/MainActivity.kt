package dev.feuscel.lifeisshort

import android.content.ComponentName
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import kotlin.math.roundToInt

/**
 * Edits feed preferences and presents the screen access disclosure.
 *
 * A saved choice does not grant consent or enable Android accessibility. Refresh the
 * permission state when the user returns from Settings. [ScrollBlockerService] checks
 * access independently because it can run while this activity is closed.
 */
class MainActivity : AppCompatActivity() {

    private val reminder by viewModels<AccessibilityReminder>()
    private var reminderDialog: AlertDialog? = null
    private var privacyDialog: AlertDialog? = null
    private lateinit var accessibilityStatus: TextView
    private lateinit var youtubeEnabledSwitch: MaterialSwitch
    private lateinit var tiktokEnabledSwitch: MaterialSwitch
    private lateinit var tiktokSwitches: Map<TikTokFeed, MaterialSwitch>
    private lateinit var instagramEnabledSwitch: MaterialSwitch
    private lateinit var instagramOptionsContainer: ViewGroup
    private lateinit var homeFeedSwitch: MaterialSwitch
    private lateinit var reelsTabSwitch: MaterialSwitch
    private lateinit var directMessagesSwitch: MaterialSwitch
    private lateinit var allSourcesButton: MaterialButton
    private lateinit var sourceSummary: TextView
    private var updatingSourceControls = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            // Older ScrollViews can scroll a focused button into their bottom padding,
            // leaving it behind three-button navigation. Inset the viewport itself.
            view.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                setMargins(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            }
            insets
        }

        val title = findViewById<TextView>(R.id.appTitle)
        val iconSize = (44 * resources.displayMetrics.density).roundToInt()
        val logo = AppCompatResources.getDrawable(this, R.mipmap.ic_launcher_round)?.apply {
            setBounds(0, 0, iconSize, iconSize)
        }
        title.setCompoundDrawablesRelative(logo, null, null, null)
        ViewCompat.setAccessibilityHeading(title, true)
        ViewCompat.setAccessibilityHeading(findViewById(R.id.feedsHeading), true)
        accessibilityStatus = findViewById(R.id.accessibilityStatus)
        youtubeEnabledSwitch = findViewById(R.id.youtubeEnabledSwitch)
        tiktokEnabledSwitch = findViewById(R.id.tiktokEnabledSwitch)
        tiktokSwitches = mapOf(
            TikTokFeed.FOR_YOU to findViewById<MaterialSwitch>(R.id.forYouSwitch),
            TikTokFeed.FOLLOWING to findViewById<MaterialSwitch>(R.id.followingSwitch),
            TikTokFeed.FRIENDS to findViewById<MaterialSwitch>(R.id.friendsSwitch)
        )
        instagramEnabledSwitch = findViewById(R.id.instagramEnabledSwitch)
        instagramOptionsContainer = findViewById(R.id.instagramOptionsContainer)
        homeFeedSwitch = findViewById(R.id.homeFeedSwitch)
        reelsTabSwitch = findViewById(R.id.reelsTabSwitch)
        directMessagesSwitch = findViewById(R.id.directMessagesSwitch)
        allSourcesButton = findViewById(R.id.allSourcesButton)
        sourceSummary = findViewById(R.id.sourceSummary)

        for (feed in listOf(instagramEnabledSwitch, youtubeEnabledSwitch, tiktokEnabledSwitch)) {
            feed.contentDescription = getString(R.string.block_feed_accessibility, feed.text)
        }
        for (source in listOf(homeFeedSwitch, reelsTabSwitch, directMessagesSwitch)) {
            source.contentDescription = getString(R.string.block_source_accessibility, source.text)
        }

        refreshSourceControls()
        tiktokEnabledSwitch.setOnCheckedChangeListener { _, enabled ->
            if (!updatingSourceControls) {
                ScrollBlockerSettings.setAppEnabled(this, ScrollBlockerSettings.TargetApp.TIKTOK, enabled)
                refreshSourceControls()
            }
        }
        findViewById<MaterialSwitch>(R.id.tiktokDmSwitch).setOnCheckedChangeListener { _, enabled ->
            if (!updatingSourceControls) {
                ScrollBlockerSettings.setBlockTikTokDmVideos(this, enabled)
                refreshSourceControls()
            }
        }
        for (control in tiktokSwitches.values) {
            control.contentDescription = getString(R.string.block_tiktok_feed, control.text)
            control.setOnCheckedChangeListener { _, _ ->
                if (!updatingSourceControls) {
                    ScrollBlockerSettings.setTikTokFeeds(this, tiktokSwitches.filterValues { it.isChecked }.keys)
                    refreshSourceControls()
                }
            }
        }
        findViewById<MaterialButton>(R.id.allTikTokButton).setOnClickListener {
            val allChecked = tiktokSwitches.values.all { it.isChecked } &&
                findViewById<MaterialSwitch>(R.id.tiktokDmSwitch).isChecked
            ScrollBlockerSettings.setAllTikTok(this, !allChecked)
            refreshSourceControls()
        }
        youtubeEnabledSwitch.setOnCheckedChangeListener { _, enabled ->
            if (!updatingSourceControls) {
                ScrollBlockerSettings.setAppEnabled(this, ScrollBlockerSettings.TargetApp.YOUTUBE, enabled)
            }
        }
        instagramEnabledSwitch.setOnCheckedChangeListener { _, enabled ->
            if (!updatingSourceControls) {
                ScrollBlockerSettings.setAppEnabled(
                    this,
                    ScrollBlockerSettings.TargetApp.INSTAGRAM,
                    enabled
                )
                instagramOptionsContainer.visibility = if (enabled) View.VISIBLE else View.GONE
            }
        }
        homeFeedSwitch.setOnCheckedChangeListener { _, blocked ->
            updateSource(ScrollBlockerSettings.Source.HOME_FEED, blocked)
        }
        reelsTabSwitch.setOnCheckedChangeListener { _, blocked ->
            updateSource(ScrollBlockerSettings.Source.REELS_TAB, blocked)
        }
        directMessagesSwitch.setOnCheckedChangeListener { _, blocked ->
            updateSource(ScrollBlockerSettings.Source.DIRECT_MESSAGES, blocked)
        }
        allSourcesButton.setOnClickListener {
            val app = ScrollBlockerSettings.TargetApp.INSTAGRAM
            val blockAll = !ScrollBlockerSettings.areAllSourcesBlocked(this, app)
            ScrollBlockerSettings.setAllSourcesBlocked(this, app, blockAll)
            refreshSourceControls()
        }

        findViewById<Button>(R.id.accessibilitySettingsButton).setOnClickListener {
            showDisclosure()
        }
        findViewById<Button>(R.id.privacyButton).setOnClickListener { showPrivacy() }
        findViewById<Button>(R.id.setupGuideButton).setOnClickListener { showSetupGuide() }
    }

    private fun showPrivacy() {
        val builder = MaterialAlertDialogBuilder(this)
        val content = layoutInflater.cloneInContext(builder.context).inflate(R.layout.privacy_content, null)
        val installed = packageManager.getPackageInfo(packageName, 0)
        content.findViewById<TextView>(R.id.installedVersion).text = getString(
            R.string.installed_version, installed.versionName,
            androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(installed)
        )
        content.findViewById<TextView>(R.id.policyText).text =
            resources.openRawResource(R.raw.privacy).bufferedReader().use { it.readText() }
        content.findViewById<Button>(R.id.onlinePolicy).setOnClickListener {
            val url = getString(R.string.privacy_url).toUri()
            openSetupPage(Intent(Intent.ACTION_VIEW, url), R.string.privacy_browser_unavailable)
        }
        content.findViewById<Button>(R.id.withdrawConsent).apply {
            visibility = if (ScreenConsent.granted(this@MainActivity)) View.VISIBLE else View.GONE
            setOnClickListener {
                privacyDialog?.dismiss()
                ScreenConsent.set(this@MainActivity, false)
                reminder.dismissForVisit()
                refreshPermissionStatus()
            }
        }
        privacyDialog = builder
            .setTitle(R.string.privacy)
            .setView(content)
            .setPositiveButton(R.string.guide_close, null)
            .show()
    }

    private fun showSetupGuide() {
        reminder.dismissForVisit()
        if (supportFragmentManager.findFragmentByTag(AccessibilityGuide.TAG) == null) {
            AccessibilityGuide().show(supportFragmentManager, AccessibilityGuide.TAG)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionStatus()
        refreshSourceControls()
    }

    override fun onStop() {
        reminder.onStop(isChangingConfigurations)
        privacyDialog?.dismiss()
        privacyDialog = null
        reminderDialog?.dismiss()
        reminderDialog = null
        super.onStop()
    }

    private fun refreshPermissionStatus() {
        val bound = isScrollBlockerAccessibilityEnabled()
        val accessibilityEnabled = bound && ScreenConsent.granted(this)
        val panel = findViewById<MaterialCardView>(R.id.servicePanel)
        val background = if (accessibilityEnabled) com.google.android.material.R.attr.colorSecondaryContainer
            else com.google.android.material.R.attr.colorErrorContainer
        val foreground = if (accessibilityEnabled) com.google.android.material.R.attr.colorOnSecondaryContainer
            else com.google.android.material.R.attr.colorOnErrorContainer
        panel.setCardBackgroundColor(MaterialColors.getColor(panel, background))
        accessibilityStatus.apply {
            val color = MaterialColors.getColor(this, foreground)
            setTextColor(color)
            setText(when {
                accessibilityEnabled -> R.string.service_on
                bound -> R.string.consent_required
                else -> R.string.service_off
            })
            setCompoundDrawablesRelativeWithIntrinsicBounds(
                if (accessibilityEnabled) R.drawable.ic_ready else R.drawable.ic_attention, 0, 0, 0
            )
            compoundDrawablesRelative[0]?.mutate()?.setTint(color)
        }
        findViewById<Button>(R.id.accessibilitySettingsButton).visibility =
            if (accessibilityEnabled) View.GONE else View.VISIBLE

        findViewById<Button>(R.id.setupGuideButton).visibility =
            if (bound) View.GONE else View.VISIBLE

        val guide = supportFragmentManager.findFragmentByTag(AccessibilityGuide.TAG) as? AccessibilityGuide
        if (guide != null) {
            if (accessibilityEnabled) guide.dismiss() else reminder.dismissForVisit()
        }

        if (!reminder.shouldShow(accessibilityEnabled)) {
            reminderDialog?.dismiss()
            reminderDialog = null
        } else {
            showDisclosure()
        }
    }

    internal fun showDisclosure(fromGuide: Boolean = false) {
        if (reminderDialog?.isShowing == true) return
        val builder = MaterialAlertDialogBuilder(this)
        val content = View.inflate(builder.context, R.layout.accessibility_reminder, null)
        content.findViewById<Button>(R.id.reminderSettings).apply {
            setText(if (isScrollBlockerAccessibilityEnabled()) R.string.agree_enable else R.string.agree_open)
            setOnClickListener {
                ScreenConsent.set(this@MainActivity, true)
                reminderDialog?.dismiss()
                if (isScrollBlockerAccessibilityEnabled()) {
                    refreshPermissionStatus()
                } else {
                    openSetupPage(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
            }
        }
        content.findViewById<Button>(R.id.reminderGuide).apply {
            if (fromGuide || isScrollBlockerAccessibilityEnabled()) visibility = View.GONE
            setOnClickListener {
                reminderDialog?.dismiss()
                showSetupGuide()
            }
        }
        content.findViewById<Button>(R.id.reminderPrivacy).setOnClickListener { showPrivacy() }
        reminderDialog = builder
            .setTitle(if (isScrollBlockerAccessibilityEnabled()) R.string.review_access else R.string.accessibility_reminder_title)
            .setView(content)
            .setNegativeButton(R.string.not_now) { _, _ -> reminder.dismissForVisit() }
            .setOnCancelListener { reminder.dismissForVisit() }
            .create()
            .also { dialog ->
                styleReminderBackdrop(dialog)
                dialog.show()
            }
    }

    private fun styleReminderBackdrop(dialog: AlertDialog) {
        // The dialog has its own window, so only the settings screen is blurred.
        val content = findViewById<View>(R.id.main)
        val accelerated = applicationInfo.flags and ApplicationInfo.FLAG_HARDWARE_ACCELERATED != 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && accelerated) {
            val radius = 18f * resources.displayMetrics.density
            content.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP))
            dialog.window?.setDimAmount(0.48f)
            dialog.setOnDismissListener {
                // A new visit may already have opened another dialog.
                if (reminderDialog?.isShowing != true) content.setRenderEffect(null)
            }
        } else {
            dialog.window?.setDimAmount(0.75f)
        }
    }

    private fun updateSource(source: ScrollBlockerSettings.Source, blocked: Boolean) {
        if (updatingSourceControls) return
        ScrollBlockerSettings.setSourceBlocked(
            this,
            ScrollBlockerSettings.TargetApp.INSTAGRAM,
            source,
            blocked
        )
        refreshSourceControls()
    }

    private fun refreshTikTok() {
        val enabled = ScrollBlockerSettings.isAppEnabled(this, ScrollBlockerSettings.TargetApp.TIKTOK)
        tiktokEnabledSwitch.isChecked = enabled
        findViewById<View>(R.id.tiktokOptionsContainer).visibility = if (enabled) View.VISIBLE else View.GONE
        val feeds = ScrollBlockerSettings.tikTokFeeds(this)
        val blockDm = ScrollBlockerSettings.blockTikTokDmVideos(this)
        findViewById<MaterialSwitch>(R.id.tiktokDmSwitch).isChecked = blockDm
        for ((feed, control) in tiktokSwitches) control.isChecked = feed in feeds
        findViewById<TextView>(R.id.tiktokSummary).setText(
            when {
                feeds.isNotEmpty() -> R.string.tiktok_summary
                blockDm -> R.string.tiktok_dm_only
                else -> R.string.tiktok_none
            }
        )
        findViewById<MaterialButton>(R.id.allTikTokButton).setText(
            if (blockDm && feeds.size == TikTokFeed.entries.size) R.string.unblock_all_tiktok
            else R.string.block_all_tiktok
        )
    }

    private fun refreshSourceControls() {
        updatingSourceControls = true
        try {
            val app = ScrollBlockerSettings.TargetApp.INSTAGRAM
            refreshTikTok()
            youtubeEnabledSwitch.isChecked =
                ScrollBlockerSettings.isAppEnabled(this, ScrollBlockerSettings.TargetApp.YOUTUBE)
            val configuration = ScrollBlockerSettings.blockingConfiguration(this, app)
            val appEnabled = configuration.enabled
            instagramEnabledSwitch.isChecked = appEnabled
            instagramOptionsContainer.visibility = if (appEnabled) View.VISIBLE else View.GONE

            val sources = configuration.blockedSources
            homeFeedSwitch.isChecked = ScrollBlockerSettings.Source.HOME_FEED in sources
            reelsTabSwitch.isChecked = ScrollBlockerSettings.Source.REELS_TAB in sources
            directMessagesSwitch.isChecked = ScrollBlockerSettings.Source.DIRECT_MESSAGES in sources

            val total = ScrollBlockerSettings.Source.entries.size
            val allBlocked = sources.size == total
            sourceSummary.text = when {
                allBlocked -> getString(R.string.all_sources_selected)
                sources.isEmpty() -> getString(R.string.no_sources_selected)
                else -> getString(R.string.source_selection_summary, sources.size, total)
            }
            allSourcesButton.setText(
                if (allBlocked) R.string.unblock_all_sources
                else R.string.block_all_sources
            )
        } finally {
            updatingSourceControls = false
        }
    }

    /** Check this service specifically, rather than relying on another app's service. */
    private fun isScrollBlockerAccessibilityEnabled(): Boolean {
        if (Settings.Secure.getInt(
                contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 0
            ) == 0
        ) return false

        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val expectedComponent = ComponentName(this, ScrollBlockerService::class.java)
        return enabledServices.split(':')
            .any { ComponentName.unflattenFromString(it) == expectedComponent }
    }
}
