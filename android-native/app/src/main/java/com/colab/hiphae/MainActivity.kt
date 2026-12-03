package com.colab.hiphae
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.colab.hiphae.core.design.HiPhaeTheme
import com.colab.hiphae.feature.app.HiPhaeRoot
class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { HiPhaeTheme { HiPhaeRoot() } } }
}
