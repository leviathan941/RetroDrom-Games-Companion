/*
 * RetroDrom Games Companion
 * Copyright (C) 2025 Alexey Kuzin <amkuzink@gmail.com>.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.leviathan941.retrodromcompanion.ui.drawer

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import org.leviathan941.retrodromcompanion.resources.Res
import org.leviathan941.retrodromcompanion.resources.google_material_open_in_new
import org.leviathan941.retrodromcompanion.common.logging.Logger

private val logger = Logger.withTag("SocialNetworkDrawerNav")

internal sealed interface SocialNetworkIcon {
    val contentScale: ContentScale

    data class Url(
        val url: String,
        override val contentScale: ContentScale = ContentScale.Fit,
    ) : SocialNetworkIcon

    data class Resource(
        val drawable: DrawableResource,
        override val contentScale: ContentScale = ContentScale.Fit,
    ) : SocialNetworkIcon
}

@Composable
internal fun SocialNetworkDrawerNavView(
    title: String,
    modifier: Modifier = Modifier,
    icon: SocialNetworkIcon? = null,
    badgeContentDescription: String? = null,
    isSelected: () -> Boolean = { false },
    onClick: () -> Unit = {},
) {
    DrawerMenuItemView(
        title = title,
        modifier = modifier,
        icon = {
            icon?.let {
                SocialNetworkIconView(it)
            }
        },
        badge = {
            Icon(
                painter = painterResource(Res.drawable.google_material_open_in_new),
                contentDescription = badgeContentDescription,
            )
        },
        isSelected = isSelected(),
        onClick = onClick,
    )
}

@Composable
private fun SocialNetworkIconView(icon: SocialNetworkIcon) {
    when (icon) {
        is SocialNetworkIcon.Url -> {
            val placeholder = rememberVectorPainter(image = Icons.Default.Person)
            AsyncImage(
                modifier = Modifier
                    .size(24.dp),
                model = ImageRequest.Builder(LocalPlatformContext.current)
                    .data(icon.url)
                    .build(),
                placeholder = placeholder,
                error = placeholder,
                contentDescription = null,
                contentScale = icon.contentScale,
                filterQuality = FilterQuality.Low,
                onError = { error ->
                    logger.e(error.result.throwable) { "Error while loading image" }
                },
            )
        }

        is SocialNetworkIcon.Resource -> {
            Image(
                modifier = Modifier
                    .size(24.dp),
                contentScale = icon.contentScale,
                painter = painterResource(icon.drawable),
                contentDescription = null,
            )
        }
    }
}
