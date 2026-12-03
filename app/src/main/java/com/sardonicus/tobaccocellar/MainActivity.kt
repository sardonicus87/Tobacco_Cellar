package com.sardonicus.tobaccocellar

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.RoundedCorner
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.contextmenu.data.TextContextMenuKeys.AutofillKey
import androidx.compose.foundation.text.contextmenu.modifier.filterTextContextMenuComponents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.text.layoutDirection
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialUnknownException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import com.google.android.gms.auth.api.identity.AuthorizationClient
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.api.services.drive.DriveScopes
import com.sardonicus.tobaccocellar.data.LocalCellarApplication
import com.sardonicus.tobaccocellar.data.PreferencesRepo
import com.sardonicus.tobaccocellar.ui.ReadyTinsEvent
import com.sardonicus.tobaccocellar.ui.composables.LoadingIndicator
import com.sardonicus.tobaccocellar.ui.navigation.AboutDestination
import com.sardonicus.tobaccocellar.ui.navigation.DatesDestination
import com.sardonicus.tobaccocellar.ui.navigation.HomeDestination
import com.sardonicus.tobaccocellar.ui.navigation.NavigationState
import com.sardonicus.tobaccocellar.ui.navigation.StatsDestination
import com.sardonicus.tobaccocellar.ui.navigation.rememberNavigationState
import com.sardonicus.tobaccocellar.ui.settings.DismissLoading
import com.sardonicus.tobaccocellar.ui.settings.ShowLoading
import com.sardonicus.tobaccocellar.ui.settings.SignInCancelled
import com.sardonicus.tobaccocellar.ui.settings.SignInEvent
import com.sardonicus.tobaccocellar.ui.settings.SignOutEvent
import com.sardonicus.tobaccocellar.ui.theme.TobaccoCellarTheme
import com.sardonicus.tobaccocellar.ui.utilities.CornerRadii
import com.sardonicus.tobaccocellar.ui.utilities.DeviceCorners
import com.sardonicus.tobaccocellar.ui.utilities.DismissSnackbar
import com.sardonicus.tobaccocellar.ui.utilities.EventBus
import com.sardonicus.tobaccocellar.ui.utilities.ShowSnackbar
import com.sardonicus.tobaccocellar.ui.utilities.ShowToast
import com.sardonicus.tobaccocellar.ui.utilities.TransitionCache
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.LanguageState
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.getSystemLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : AppCompatActivity() {

    private val _noAccountsDialog = MutableStateFlow(false)
    val noAccountsDialog = _noAccountsDialog.asStateFlow()
    private var backPressedOnce = false
    private var lastLocale: Locale? = null
    private lateinit var windowInsetsController: WindowInsetsControllerCompat
    private lateinit var credentialManager: CredentialManager
    private lateinit var authorizationClient: AuthorizationClient
    private lateinit var authorizationLauncher: ActivityResultLauncher<IntentSenderRequest>
    private lateinit var preferencesRepo: PreferencesRepo

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge(
            SystemBarStyle.dark(android.graphics.Color.argb(0xFF, 0x13, 0x14, 0x13)),
            SystemBarStyle.dark(android.graphics.Color.argb(0xFF, 0x13, 0x14, 0x13))
        )
        super.onCreate(savedInstanceState)
        actionBar?.hide()
        lastLocale = resources.configuration.locales[0]

        onBackPressedDispatcher.addCallback(
            this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (backPressedOnce) { finish(); return }

                    backPressedOnce = true
                    Toast.makeText(this@MainActivity, application.getString(R.string.exit_v2), Toast.LENGTH_SHORT).show()

                    lifecycleScope.launch { delay(2000.milliseconds); backPressedOnce = false }
                }
            }
        )

        windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.isAppearanceLightNavigationBars = false
        windowInsetsController.isAppearanceLightStatusBars = false

        preferencesRepo = (application as CellarApplication).preferencesRepo
        credentialManager = CredentialManager.create(this@MainActivity)
        authorizationClient = Identity.getAuthorizationClient(this@MainActivity)
        authorizationLauncher = registerForActivityResult(
                ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                lifecycleScope.launch {
                    val userEmail = preferencesRepo.signedInUserEmail.first()
                    if (userEmail != null) {
                        preferencesRepo.saveLoginState(userEmail, true)
                        preferencesRepo.saveCrossDeviceSync(true)
                        Toast.makeText(this@MainActivity, application.getString(R.string.sync_enabled_v2), Toast.LENGTH_SHORT).show()
                    }
                }
            } else { Toast.makeText(this@MainActivity, application.getString(R.string.drive_denied_v2), Toast.LENGTH_SHORT).show() }
        }


        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                EventBus.events.collect { event ->
                    if (event is SignInEvent) {
                        val userEmail = preferencesRepo.signedInUserEmail.first()
                        val hasScope = preferencesRepo.hasDriveScope.first()
                        when {
                            userEmail != null && hasScope -> { preferencesRepo.saveCrossDeviceSync(true) }
                            userEmail != null && !hasScope -> { authorizeDrive() }
                            else -> { signIn() }
                        }
                    }
                    if (event is SignOutEvent) { signOut() }
                }
            }
        }

        setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            var loading by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                var snackbarJob: Job? = null
                EventBus.events.collect { event ->
                    when (event) {
                        is ShowSnackbar -> {
                            snackbarJob?.cancel()
                            snackbarJob = launch { snackbarHostState.showSnackbar(event.message) }
                        }
                        is DismissSnackbar -> { snackbarHostState.currentSnackbarData?.dismiss() }
                        is ShowLoading -> { loading = true }
                        is DismissLoading -> { loading = false }
                        is ShowToast -> { Toast.makeText(this@MainActivity, event.message, Toast.LENGTH_SHORT).show() }

                    }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val view = LocalView.current
                val density = LocalDensity.current
                LaunchedEffect(view, density, Dispatchers.Default) {
                    snapshotFlow { view.rootWindowInsets }
                        .mapNotNull { it }
                        .distinctUntilChanged()
                        .collect { insets ->
                            val windowInsets = WindowInsetsCompat.toWindowInsetsCompat(insets, view)
                            val platformInsets = windowInsets.toWindowInsets()

                            DeviceCorners.update(
                                CornerRadii(
                                    with(density) { platformInsets?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)?.radius?.toDp() } ?: 0.dp,
                                    with(density) { platformInsets?.getRoundedCorner(RoundedCorner.POSITION_TOP_RIGHT)?.radius?.toDp() } ?: 0.dp,
                                    with(density) { platformInsets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT)?.radius?.toDp() } ?: 0.dp,
                                    with(density) { platformInsets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)?.radius?.toDp() } ?: 0.dp
                                )
                            )
                        }
                }
            }

            val adaptive = currentWindowAdaptiveInfoV2()
            val config = LocalConfiguration.current
            val isLarge: Boolean = remember(adaptive.windowSizeClass) { adaptive.windowSizeClass.isAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND, HEIGHT_DP_MEDIUM_LOWER_BOUND) }
            val globalTwoPane by preferencesRepo.globalTwoPane.collectAsState()
            val twoColumnSetting by preferencesRepo.twoColumnTabs.collectAsState()
            val landscapeOnly by preferencesRepo.landscapeTwoPane.collectAsState()

            val targetLandscape = remember (adaptive, config) {
                val hingeList = adaptive.windowPosture.hingeList
                if (hingeList.isNotEmpty()) hingeList.first().isVertical
                else config.orientation == Configuration.ORIENTATION_LANDSCAPE
            }
            val targetTwoPane = isLarge && globalTwoPane && (!landscapeOnly || targetLandscape)
            val targetTwoColumn = isLarge && twoColumnSetting && (!landscapeOnly || targetLandscape)

            var twoPaneAllowed by remember { mutableStateOf(targetTwoPane) }
            var twoColumnTabs by remember { mutableStateOf(targetTwoColumn) }

            LaunchedEffect(targetTwoPane, targetTwoColumn, Dispatchers.Default) {
                if (twoPaneAllowed != targetTwoPane || twoColumnTabs != targetTwoColumn) {
                    yield()
                    twoPaneAllowed = targetTwoPane
                    twoColumnTabs = targetTwoColumn
                }
            }

            val displayCutoutTop = WindowInsets.displayCutout.getTop(LocalDensity.current)
            SideEffect(displayCutoutTop) { updateStatusBarsVisibility(displayCutoutTop, windowInsetsController) }

            val navigationState = rememberNavigationState(
                startRoute = HomeDestination,
                topLevelRoutes = setOf(HomeDestination, StatsDestination, DatesDestination, AboutDestination),
                twoPaneAllowed = twoPaneAllowed
            )

            LaunchedEffect(intent) { handleNotificationIntent(intent, navigationState) }

            val activeLocale by LanguageState.codeFlow.collectAsState()
            val dynamicDirection = remember(activeLocale) {
                if (LanguageState.locale.layoutDirection == View.LAYOUT_DIRECTION_RTL) LayoutDirection.Rtl else LayoutDirection.Ltr
            }

            CompositionLocalProvider(
                LocalLayoutDirection provides dynamicDirection,
                LocalTextStyle provides LocalTextStyle.current.copy(textDirection = TextDirection.Content),
                LocalCellarApplication provides this@MainActivity.application as CellarApplication
            ) {
                TobaccoCellarTheme(preferencesRepo = preferencesRepo) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Transparent)
                            .windowInsetsPadding(WindowInsets.systemBars)
                            .windowInsetsPadding(WindowInsets.displayCutout)
                            .filterTextContextMenuComponents { it.key != AutofillKey }
                    ) {
                        CellarApp(
                            twoPaneAllowed = twoPaneAllowed,
                            twoColumnTabs = twoColumnTabs,
                            navigationState = navigationState,
                        )

                        if (snackbarHostState.currentSnackbarData != null) {
                            Dialog(
                                onDismissRequest = { },
                                properties = DialogProperties(
                                    usePlatformDefaultWidth = false,
                                    dismissOnBackPress = false,
                                    dismissOnClickOutside = false
                                )
                            ) {
                                val view = LocalView.current
                                SideEffect {
                                    (view.parent as? DialogWindowProvider)?.window?.let {
                                        it.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                                        it.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
                                        it.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL)
                                        it.setGravity(Gravity.BOTTOM)
                                    }
                                }
                                SnackbarHost(
                                    snackbarHostState,
                                    Modifier.padding(bottom = 10.dp)
                                ) {
                                    val dismissState = rememberSwipeToDismissBoxState()
                                    var isVisible by remember { mutableStateOf(true) }

                                    if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                                        SideEffect {
                                            if (isVisible) {
                                                isVisible = false
                                                EventBus.tryEmit(DismissSnackbar)
                                            }
                                        }
                                    }
                                    if (isVisible) {
                                        SwipeToDismissBox(
                                            state = dismissState,
                                            backgroundContent = { },
                                            onDismiss = {
                                                isVisible = false
                                                EventBus.tryEmit(DismissSnackbar)
                                            },
                                        ) { Snackbar(it) }
                                    }
                                }
                            }
                        }
                    }

                    SystemBarsProtection()

                    val screenBitmap = TransitionCache.screenshot
                    val appLang by preferencesRepo.appLanguage.collectAsState("system")
                    val downloading = appLang != activeLocale

                    var showCover by remember(screenBitmap) { mutableStateOf(screenBitmap != null) }
                    var startFade by remember { mutableStateOf(false) }
                    val coverAlpha by animateFloatAsState(
                        targetValue = if (startFade) 0f else 1f,
                        animationSpec = tween(750),
                        finishedListener = {
                            TransitionCache.screenshot = null; showCover = false; startFade = false
                        }
                    )
                    LaunchedEffect(screenBitmap, downloading) {
                        if (screenBitmap != null && !downloading) startFade = true }

                    if (showCover && screenBitmap != null) {
                        Image(
                            bitmap = screenBitmap.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = coverAlpha }
                        )
                    }

                    AnimatedVisibility(
                        visible = loading,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) { LoadingIndicator(scrimColor = Color.Black.copy(alpha = 0.38f)) }

                    val showDialog by noAccountsDialog.collectAsState()
                    if (showDialog) {
                        AlertDialog(
                            onDismissRequest = {
                                _noAccountsDialog.value = false
                                Toast.makeText(this@MainActivity, getString(R.string.no_accounts_v2), Toast.LENGTH_SHORT).show()
                            },
                            properties = DialogProperties(
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false
                            ),
                            title = { Text(stringResource(R.string.add_account_device_v2), fontSize = 18.sp) },
                            text = {
                                Text(stringResource(R.string.add_account_body_v2), fontSize = 15.sp)
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = { _noAccountsDialog.value = false; signIn(true) }
                                ) { Text(stringResource(R.string.add_account_v2)) }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = {
                                        _noAccountsDialog.value = false; EventBus.tryEmit(SignInCancelled)
                                        Toast.makeText(this@MainActivity, getString(R.string.no_accounts_v2), Toast.LENGTH_SHORT).show()
                                    }
                                ) { Text(stringResource(R.string.cancel_v2)) }
                            },
                            containerColor = MaterialTheme.colorScheme.background,
                            textContentColor = MaterialTheme.colorScheme.onBackground,
                            shape = MaterialTheme.shapes.medium
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent) }

    @SuppressLint("AppBundleLocaleChanges")
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            val currentCode = LanguageState.code
            val target = if (currentCode == "system") {
                Locale.forLanguageTag(getSystemLanguage(this))
            } else { Locale.forLanguageTag(currentCode) }

            val config = resources.configuration
            config.setLocale(target)
            config.setLayoutDirection(target)

            @Suppress("DEPRECATION")
            resources.updateConfiguration(config, resources.displayMetrics)

            newConfig.setLocale(target)
            newConfig.setLayoutDirection(target)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) { (application as CellarApplication).filterViewModel.resetFilter() }
    }


    private fun handleNotificationIntent(intent: Intent, navigationState: NavigationState?) {
        val destination = intent.getStringExtra("START_DESTINATION")
        val filterReadyTins = intent.getBooleanExtra("FILTER_READY_TINS", false)
        val readyIds = intent.getIntArrayExtra("READY_TIN_IDS")?.toList() ?: emptyList()

        if (destination == "home" || filterReadyTins) {
            navigationState?.let { it.topLevelRoute = HomeDestination }
            if (filterReadyTins) { EventBus.tryEmit(ReadyTinsEvent(readyIds)) }
        }

        intent.removeExtra("START_DESTINATION")
        intent.removeExtra("FILTER_READY_TINS")
        intent.removeExtra("READY_TIN_IDS")
    }

    private fun signIn(noAccounts: Boolean = false) {
        lifecycleScope.launch {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(getString(R.string.web_client_id))
                .setAutoSelectEnabled(false)
                .build()

            val signInOption = GetSignInWithGoogleOption.Builder(
                serverClientId = getString(R.string.web_client_id),
            ).build()

            val request = if (noAccounts) {
                GetCredentialRequest.Builder()
                    .addCredentialOption(signInOption)
                    .build()
            } else {
                GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .addCredentialOption(signInOption)
                    .build()
            }

            try {
                val result = credentialManager.getCredential(this@MainActivity, request)
                val credential = GoogleIdTokenCredential.createFrom(result.credential.data)
                val userEmail = credential.email

                if (!userEmail.isNullOrBlank()) {
                    preferencesRepo.saveLoginState(userEmail, false); authorizeDrive()
                } else { handleSignInFailure(GetCredentialUnknownException()) }
            } catch (e: GetCredentialException) { handleSignInFailure(e) }
        }
    }

    private suspend fun handleSignInFailure(e: GetCredentialException) {
        if (e is NoCredentialException) { _noAccountsDialog.value = true }
        else {
            val message = when (e) {
                is GetCredentialCancellationException -> application.getString(R.string.sign_in_canceled_v2)
                else -> application.getString(R.string.sign_in_failed_v2)
            }
            EventBus.emit(SignInCancelled)
            Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
        }
    }

    fun signOut() {
        lifecycleScope.launch {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
                preferencesRepo.saveCrossDeviceSync(false)
                preferencesRepo.clearLogin()
                (application as CellarApplication).cancelPeriodicSync()
                Toast.makeText(this@MainActivity, application.getString(R.string.logged_out_v2), Toast.LENGTH_SHORT).show()
            }
            catch (_: Exception) {
                Toast.makeText(this@MainActivity, application.getString(R.string.sign_out_failed_v2), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun authorizeDrive() {
        val authorizationRequest = AuthorizationRequest.Builder()
            .setRequestedScopes(listOf(Scope(DriveScopes.DRIVE_APPDATA)))
            .build()

        authorizationClient.authorize(authorizationRequest)
            .addOnSuccessListener { result ->
                if (result.hasResolution()) {
                    val pendingIntent = result.pendingIntent
                    if (pendingIntent != null) {
                        val intentSenderRequest = IntentSenderRequest.Builder(pendingIntent).build()
                        authorizationLauncher.launch(intentSenderRequest)
                    }
                } else {
                    lifecycleScope.launch {
                        val userEmail = preferencesRepo.signedInUserEmail.first()
                        if (userEmail != null) {
                            preferencesRepo.saveLoginState(userEmail, true)
                            preferencesRepo.saveCrossDeviceSync(true)
                            (application as CellarApplication).periodicDownloadSetup()
                            Toast.makeText(this@MainActivity, application.getString(R.string.sync_enabled_v2), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .addOnFailureListener { _ ->
                lifecycleScope.launch {
                    preferencesRepo.saveCrossDeviceSync(false)
                    preferencesRepo.clearLogin()
                    Toast.makeText(this@MainActivity, application.getString(R.string.drive_denied_v2), Toast.LENGTH_SHORT).show()
                }
            }
    }

}


@Composable
private fun SystemBarsProtection() {
    val density = LocalDensity.current
    val statusBarHeight = WindowInsets.statusBars.getTop(density).toFloat()
    val navigationHeight = WindowInsets.navigationBars.getBottom(density).toFloat()

    Spacer(Modifier
        .fillMaxSize()
        .drawBehind {
            drawRect(Color(0xFF131413), size = Size(size.width, statusBarHeight))
            drawRect(
                Color(0xFF131413), Offset(0f, size.height - navigationHeight),
                Size(size.width, navigationHeight)
            )
        }
    )
}

@Composable
fun gestureNavigation(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) { return false }
    else {
        val insets = WindowInsets.systemGestures
        val density = LocalDensity.current
        val direction = LocalLayoutDirection.current
        val left = insets.getLeft(density, direction)
        val right = insets.getRight(density, direction)
        return left > 0 && right > 0
    }
}

fun updateStatusBarsVisibility(topCutout: Int, insetsController: WindowInsetsControllerCompat) {
    if (topCutout == 0) { insetsController.hide(WindowInsetsCompat.Type.statusBars()) }
    else { insetsController.show(WindowInsetsCompat.Type.statusBars()) }
}