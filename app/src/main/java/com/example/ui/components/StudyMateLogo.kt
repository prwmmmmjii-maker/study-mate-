package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R

/**
 * Renders the StudyMate brand logo faithfully without redesigning, tinting, or distorting it.
 *
 * To use your own uploaded logo, replace:
 * `app/src/main/res/drawable/studymate_logo.png`
 * with your monochrome transparent PNG or vector asset.
 */
@Composable
fun StudyMateLogo(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(id = R.drawable.studymate_logo)
    } else {
        null
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = R.drawable.studymate_logo,
            contentDescription = stringResource(R.string.studymate_logo_desc),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}
