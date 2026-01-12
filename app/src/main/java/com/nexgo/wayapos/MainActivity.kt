package com.nexgo.wayapos

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.navigation.NavigationRoot
import com.nexgo.wayapos.ui.theme.WayaPOSTheme
import com.nexgo.wayapos.ui.theme.White
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    private var toast:Toast? = null

    @Inject lateinit var sessionManager: SessionManager


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        installSplashScreen()
        setupUi(sessionManager.getTerminalIDFromLogin().isNotEmpty())
    }


    private fun setupUi(isTerminalIdLoaded: Boolean) {
        setContent {
            WayaPOSTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavigationRoot(
                        isTerminalIdLoaded = isTerminalIdLoaded,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(color = White),
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    WayaPOSTheme {
        Greeting("Android")
    }
}