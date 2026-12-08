package com.nutrilearn.app.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.nutrilearn.app.domain.model.AppLanguage

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

@Composable
fun tr(en: String, de: String): String =
    if (LocalAppLanguage.current == AppLanguage.GERMAN) de else en
