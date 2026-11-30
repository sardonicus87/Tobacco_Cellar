package com.sardonicus.tobaccocellar.ui.aboutChangelog

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.sardonicus.tobaccocellar.BuildConfig
import com.sardonicus.tobaccocellar.CellarTopAppBar
import com.sardonicus.tobaccocellar.R
import com.sardonicus.tobaccocellar.data.TobaccoDatabase
import com.sardonicus.tobaccocellar.ui.theme.LocalCustomColors
import com.sardonicus.tobaccocellar.ui.theme.primaryContainerLight
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.rtlIsolate
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.toLtr

@Composable
fun AboutScreen(
    onNavigateUp: () -> Unit,
    navigateToChangelog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var selectionFocused by remember { mutableStateOf(false) }
    var selectionKey by remember { mutableIntStateOf(0) }

    BackHandler(selectionFocused) { if (selectionFocused) { selectionKey++; selectionFocused = false } }
    DisposableEffect(Unit) { onDispose { selectionKey++; selectionFocused = false } }

    val context = LocalContext.current

    Scaffold(
        modifier = modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .pointerInput(selectionFocused) {
                if (selectionFocused) {
                    awaitEachGesture {
                        val down = awaitFirstDown(pass = PointerEventPass.Main)
                        selectionKey++; selectionFocused = false; down.consume()
                    }
                }
            },
        topBar = {
            CellarTopAppBar(
                title = stringResource(R.string.about_title_v2),
                scrollBehavior = scrollBehavior,
                navigateUp = onNavigateUp,
                canNavigateBack = true,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = modifier
                    .widthIn(max = 592.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(48.dp, Alignment.Top)
            ) {

                Spacer(Modifier.height(24.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Top)
                ) {
                    Text(
                        text = "Tobacco Cellar",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier,
                        fontSize = 34.sp,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Image(
                        painter = painterResource(R.drawable.tc_logo_crop),
                        contentDescription = "Tobacco Cellar Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .background(primaryContainerLight, CircleShape)
                            .border(
                                3.dp,
                                if (LocalCustomColors.current.isLightTheme) Color(0xFF323232) else Color.Transparent,
                                CircleShape
                            )
                            .padding(16.dp)
                            .size(80.dp)
                    )
                }

                // About
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Top)
                ) {
                    Text(stringResource(R.string.about_body_v2, "Sardonicus", "Kotlin", "Jetpack Compose", "Apache Commons CSV"),
                        fontSize = 15.sp, lineHeight = 1.5.em)
                    FlowRow(
                        modifier = Modifier,
                        horizontalArrangement = Arrangement.Start,
                    ) {
                        Text(stringResource(R.string.contact_me_v2), fontSize = 15.sp, lineHeight = 1.5.em)
                        key(selectionKey) { SelectionContainer(
                            Modifier.onFocusChanged { selectionFocused = it.isFocused }) {
                                Text(
                                    text = "sardonicus.notadev@gmail.com",
                                    modifier = Modifier
                                        .clickable(
                                            interactionSource = null,
                                            indication = LocalIndication.current
                                        ) {
                                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                                data = "mailto:sardonicus.notadev@gmail.com".toUri()
                                                putExtra(Intent.EXTRA_SUBJECT, "Tobacco Cellar Feedback")
                                            }

                                            context.startActivity(Intent.createChooser(emailIntent, "Send Email"))
                                        },
                                    fontSize = 14.sp,
                                    softWrap = true,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Normal,
                                    textDecoration = TextDecoration.Underline
                                )
                            }
                        }
                    }
                }

                key(selectionKey) { SelectionContainer(
                    Modifier.onFocusChanged { selectionFocused = it.isFocused }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row {
                            Text(
                                text = stringResource(R.string.app_version_v2),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = BuildConfig.VERSION_NAME.toLtr(),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Row {
                            Text(
                                text = stringResource(R.string.db_version_v2),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = TobaccoDatabase.DATABASE_VERSION.toString(),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                } }

                // Changelog and links
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Top)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 400.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.changelog_title_v2),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(null, LocalIndication.current) { navigateToChangelog() }
                                .padding(10.dp, 6.dp),
                            fontWeight = FontWeight.Medium,
                            autoSize = TextAutoSize.StepBased(13.sp, 15.sp),
                            lineHeight = 1.em,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.weight(1f).requiredWidthIn(min = 15.dp))
                        ExternalLink(stringResource(R.string.website_v2), "http://www.tobacco-cellar.com")
                        Spacer(Modifier.weight(1f).requiredWidthIn(min = 15.dp))
                        ExternalLink("Play Store", "https://play.google.com/store/apps/details?id=com.sardonicus.tobaccocellar")
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 400.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(Modifier.weight(1f).requiredWidthIn(min = 15.dp))
                        ExternalLink(stringResource(R.string.privacy_policy_v2), "http://www.tobacco-cellar.com/privacy-policy")
                        Spacer(Modifier.weight(1f).requiredWidthIn(min = 15.dp))
                        ExternalLink(stringResource(R.string.manage_data_v2), "http://www.tobacco-cellar.com/managing-data")
                        Spacer(Modifier.weight(1f).requiredWidthIn(min = 15.dp))
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ExternalLink(
    text: String,
    url: String,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val hapticFeedback = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(null, LocalIndication.current) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                uriHandler.openUri(url)
            }
            .padding(10.dp, 6.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val density = LocalDensity.current
        var height = remember { with(density) { 15.sp.toDp() } }
        Text(
            text = text.rtlIsolate(),
            modifier = Modifier.offset(y = 0.6.dp),
            textDecoration = TextDecoration.Underline,
            fontWeight = FontWeight.Medium,
            autoSize = TextAutoSize.StepBased(13.sp, 15.sp),
            onTextLayout = { height = with(density) { it.size.height.toDp() } },
            lineHeight = 1.em,
            maxLines = 1,
            color = MaterialTheme.colorScheme.primary
        )
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.external_link),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.requiredHeight(height)
        )
    }
}

