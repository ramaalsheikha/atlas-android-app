package com.atlas.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun emeraldTone(): Color = if (isSystemInDarkTheme()) EmeraldBright else Emerald

@Composable
fun blueTone(): Color = if (isSystemInDarkTheme()) BlueBright else ElectricBlue

@Composable
fun redTone(): Color = if (isSystemInDarkTheme()) ErrorRedDark else ErrorRed

@Composable
fun graphiteTone(): Color = if (isSystemInDarkTheme()) GraphiteBright else Graphite
