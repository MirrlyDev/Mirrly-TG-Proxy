/*
 * Mirrly TG Proxy - Native MTProto & Cloudflare WebSocket Proxy for Android
 * Copyright (C) 2026 R1Xern (Mirrly Dev)
 */

package com.mirrly.tgproxy.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirrly.tgproxy.R
import com.mirrly.tgproxy.ui.icon.MirrlyIcon
import com.mirrly.tgproxy.ui.theme.ActiveGreenLed
import com.mirrly.tgproxy.ui.theme.AmoledBackground
import com.mirrly.tgproxy.ui.theme.AmoledBorder
import com.mirrly.tgproxy.ui.theme.AmoledSurface
import com.mirrly.tgproxy.ui.theme.TextMuted
import com.mirrly.tgproxy.ui.theme.TextWhite
import com.mirrly.tgproxy.ui.theme.adaptiveContainerWidth
import com.mirrly.tgproxy.ui.theme.springPress

private enum class EcoFilter { ALL, PC, ANDROID }

private enum class EcoSection { PC, ANDROID, TOOLS }

private data class EcoProjectItem(
    val id: String,
    val title: String,
    val platformBadge: String,
    @StringRes val descRes: Int,
    @DrawableRes val iconRes: Int,
    val url: String,
    val section: EcoSection,
    val accent: Color,
    val isPcPick: Boolean = false,
    val isDesktopTarget: Boolean = false,
    val isAndroidTarget: Boolean = false
)

private const val MIRRLY_DEV_PORTAL_URL = "https://mirrlydev.github.io/Mirrly-TG-Proxy-Web/"

private val ECO_PROJECTS = listOf(
    // PC first (highest promotion priority from mobile)
    EcoProjectItem(
        id = "zapret",
        title = "Zapret Mirrly GUI",
        platformBadge = "Windows",
        descRes = R.string.ecosystem_desc_zapret,
        iconRes = R.drawable.mirrly_app_zapret,
        url = "https://github.com/MirrlyDev/zapret-mirrly-gui/releases/latest",
        section = EcoSection.PC,
        accent = Color(0xFF38BDF8),
        isPcPick = true,
        isDesktopTarget = true
    ),
    EcoProjectItem(
        id = "proxy",
        title = "Mirrly Proxy",
        platformBadge = "Windows",
        descRes = R.string.ecosystem_desc_proxy,
        iconRes = R.drawable.mirrly_app_proxy,
        url = "https://github.com/MirrlyDev/Mirrly-Proxy/releases/latest",
        section = EcoSection.PC,
        accent = Color(0xFF00E676),
        isDesktopTarget = true
    ),
    // Android flagship cross-promo
    EcoProjectItem(
        id = "mirrlygram",
        title = "MirrlyGram",
        platformBadge = "Android",
        descRes = R.string.ecosystem_desc_mirrlygram,
        iconRes = R.drawable.mirrly_app_mirrlygram,
        url = "https://github.com/MirrlyDev/MirrlyGram/releases/latest",
        section = EcoSection.ANDROID,
        accent = Color(0xFF26A5E4),
        isAndroidTarget = true
    ),
    // Tools & Core (Mirrly strictly last among PC apps)
    EcoProjectItem(
        id = "mirrly",
        title = "Mirrly",
        platformBadge = "Windows",
        descRes = R.string.ecosystem_desc_mirrly,
        iconRes = R.drawable.mirrly_app_mirrly,
        url = "https://github.com/MirrlyDev/Mirrly/releases/latest",
        section = EcoSection.TOOLS,
        accent = Color(0xFF60A5FA),
        isDesktopTarget = true
    ),
    EcoProjectItem(
        id = "bench",
        title = "MirrlyBench",
        platformBadge = "Android · PC",
        descRes = R.string.ecosystem_desc_bench,
        iconRes = R.drawable.mirrly_app_bench,
        url = "https://github.com/MirrlyDev/MirrlyBench/releases/latest",
        section = EcoSection.TOOLS,
        accent = Color(0xFFF59E0B),
        isDesktopTarget = true,
        isAndroidTarget = true
    ),
    EcoProjectItem(
        id = "engine",
        title = "mirrlyengine",
        platformBadge = "Rust · 5 OS",
        descRes = R.string.ecosystem_desc_engine,
        iconRes = R.drawable.mirrly_app_engine,
        url = "https://github.com/MirrlyDev/mirrlyengine",
        section = EcoSection.TOOLS,
        accent = Color(0xFFDEA584),
        isDesktopTarget = true
    )
)

/**
 * Compact outline-only capsule button placed on HomeScreen beside @WhyOKyHb.
 */
@Composable
fun MirrlyAppsCapsuleButton(
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Box(
        modifier = modifier
            .height(24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Transparent)
            .border(1.dp, accentColor.copy(alpha = 0.62f), RoundedCornerShape(12.dp))
            .springPress(onClick = {
                HapticHelper.performTapClick(context)
                onClick()
            })
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Canvas(modifier = Modifier.size(11.dp)) {
                val cell = size.width * 0.36f
                val gap = size.width * 0.28f
                val r = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx())
                val sw = Stroke(width = 1.1.dp.toPx())
                drawRoundRect(accentColor, Offset(0f, 0f), Size(cell, cell), r, style = sw)
                drawRoundRect(accentColor, Offset(cell + gap, 0f), Size(cell, cell), r, style = sw)
                drawRoundRect(accentColor, Offset(0f, cell + gap), Size(cell, cell), r, style = sw)
                drawRoundRect(accentColor, Offset(cell + gap, cell + gap), Size(cell, cell), r, style = sw)
            }
            Text(
                text = stringResource(R.string.home_apps_capsule),
                color = accentColor,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

/**
 * In-place Zero-Popup showcase sheet for MirrlyDev PC & Android projects.
 */
@Composable
fun MirrlyEcosystemSheet(
    visible: Boolean,
    accentColor: Color,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var activeFilter by remember { mutableStateOf(EcoFilter.ALL) }
    val chooserTitle = stringResource(R.string.ecosystem_share_chooser)

    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    fun openUrl(url: String) {
        HapticHelper.performTapClick(context)
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                context.getString(R.string.err_open_link, e.localizedMessage ?: ""),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun shareToPc(item: EcoProjectItem) {
        HapticHelper.performTapClick(context)
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "${item.title} (${item.platformBadge}): ${item.url}")
            }
            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
        }
    }

    val filtered = remember(activeFilter) {
        when (activeFilter) {
            EcoFilter.ALL -> ECO_PROJECTS
            EcoFilter.PC -> ECO_PROJECTS.filter { it.isDesktopTarget }
            EcoFilter.ANDROID -> ECO_PROJECTS.filter { it.isAndroidTarget }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.78f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = tween(220)
            ) + fadeIn(tween(180)),
            exit = slideOutVertically(
                targetOffsetY = { it / 2 },
                animationSpec = tween(160)
            ) + fadeOut(tween(140)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 18.dp, start = 12.dp, end = 12.dp, bottom = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .adaptiveContainerWidth(460.dp)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, AmoledBorder, RoundedCornerShape(22.dp))
                    .background(AmoledBackground.copy(alpha = 0.96f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.ecosystem_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = stringResource(R.string.ecosystem_subtitle),
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, AmoledBorder, RoundedCornerShape(10.dp))
                            .springPress(onClick = {
                                HapticHelper.performTapClick(context)
                                onDismiss()
                            }),
                        contentAlignment = Alignment.Center
                    ) {
                        MirrlyIcon(
                            id = R.drawable.ic_close,
                            contentDescription = stringResource(R.string.action_back),
                            tint = TextWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Filter pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        EcoFilter.ALL to R.string.ecosystem_filter_all,
                        EcoFilter.PC to R.string.ecosystem_filter_pc,
                        EcoFilter.ANDROID to R.string.ecosystem_filter_android
                    ).forEach { (filter, labelRes) ->
                        val active = activeFilter == filter
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (active) 1.3.dp else 1.dp,
                                    color = if (active) accentColor else AmoledBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .background(if (active) accentColor.copy(alpha = 0.14f) else Color.Transparent)
                                .springPress(onClick = {
                                    HapticHelper.performTapClick(context)
                                    activeFilter = filter
                                }),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) accentColor else TextWhite.copy(alpha = 0.78f),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Project list
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    if (activeFilter == EcoFilter.ALL) {
                        SectionLabel(stringResource(R.string.ecosystem_section_pc))
                        filtered.filter { it.section == EcoSection.PC }.forEach { item ->
                            EcoProjectCard(
                                item = item,
                                onOpen = { openUrl(item.url) },
                                onSendToPc = { shareToPc(item) }
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        SectionLabel(stringResource(R.string.ecosystem_section_android))
                        filtered.filter { it.section == EcoSection.ANDROID }.forEach { item ->
                            EcoProjectCard(
                                item = item,
                                onOpen = { openUrl(item.url) },
                                onSendToPc = { shareToPc(item) }
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        SectionLabel(stringResource(R.string.ecosystem_section_tools))
                        filtered.filter { it.section == EcoSection.TOOLS }.forEach { item ->
                            EcoProjectCard(
                                item = item,
                                onOpen = { openUrl(item.url) },
                                onSendToPc = { shareToPc(item) }
                            )
                        }
                    } else {
                        filtered.forEach { item ->
                            EcoProjectCard(
                                item = item,
                                onOpen = { openUrl(item.url) },
                                onSendToPc = { shareToPc(item) }
                            )
                        }
                    }

                    Spacer(Modifier.height(2.dp))

                    // Portal CTA
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .background(Color.Transparent)
                            .springPress(onClick = { openUrl(MIRRLY_DEV_PORTAL_URL) }),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MirrlyIcon(
                                id = R.drawable.ic_globe,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = stringResource(R.string.ecosystem_portal_btn),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Bold,
        color = TextMuted,
        letterSpacing = 0.9.sp,
        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
    )
}

@Composable
private fun EcoProjectCard(
    item: EcoProjectItem,
    onOpen: () -> Unit,
    onSendToPc: () -> Unit
) {
    val borderColor = if (item.isPcPick) item.accent.copy(alpha = 0.65f) else AmoledBorder
    val bgColor = if (item.isPcPick) item.accent.copy(alpha = 0.06f) else AmoledSurface.copy(alpha = 0.55f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(if (item.isPcPick) 1.3.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .background(bgColor)
            .springPress(onClick = onOpen)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Image(
                painter = painterResource(id = item.iconRes),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(11.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.title,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (item.isPcPick) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, item.accent.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                .background(item.accent.copy(alpha = 0.14f))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.ecosystem_badge_pc_hit),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = item.accent,
                                maxLines = 1
                            )
                        }
                    }
                }

                Text(
                    text = item.platformBadge,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = item.accent,
                    maxLines = 1
                )
            }
        }

        Text(
            text = stringResource(item.descRes),
            fontSize = 12.sp,
            color = TextWhite.copy(alpha = 0.80f),
            lineHeight = 16.5.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, item.accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    .background(item.accent.copy(alpha = 0.12f))
                    .springPress(onClick = onOpen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.ecosystem_action_open),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = item.accent
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, AmoledBorder, RoundedCornerShape(10.dp))
                    .background(Color.Transparent)
                    .springPress(onClick = onSendToPc),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MirrlyIcon(
                        id = R.drawable.ic_send,
                        contentDescription = null,
                        tint = if (item.isDesktopTarget) ActiveGreenLed else TextWhite.copy(alpha = 0.78f),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = stringResource(R.string.ecosystem_action_send_pc),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.isDesktopTarget) ActiveGreenLed else TextWhite.copy(alpha = 0.82f)
                    )
                }
            }
        }
    }
}
