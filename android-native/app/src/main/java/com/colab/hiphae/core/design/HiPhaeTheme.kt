package com.colab.hiphae.core.design
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
private val Colors = darkColorScheme(primary=Color(0xFF39D6C7),onPrimary=Color(0xFF00201D),secondary=Color(0xFF91E9DE),background=Color(0xFF050B0E),surface=Color(0xFF0D171B),onSurface=Color(0xFFE9F4F3),onBackground=Color(0xFFE9F4F3),onSurfaceVariant=Color(0xFFA3B5B8))
@Composable fun HiPhaeTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme=Colors,content=content) }
