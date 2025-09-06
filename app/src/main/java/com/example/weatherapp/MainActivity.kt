@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.weatherapp


import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Modifier
import androidx.compose.material3.Scaffold
import androidx.compose.ui.unit.dp
import com.example.weatherapp.composables.Forecast
import com.example.weatherapp.ui.theme.WeatherAppTheme

/**
 * The entry point for the Weather App.
 *
 * MainActivity uses [Scaffold] composable which provides a standard layout structure.
 * App contains a top bar with the title 'Weather app' and content area which shows the forecast screen.
 *
 * The activity requires a minimum SDK version of Android 0 (API level 26)
 * or higher based on the [RequiresApi] annotation.
 */
class MainActivity : ComponentActivity() {
    /**
     * The [onCreate] method is called when the activity is first created.
     * It initializes the app UI by using the [Scaffold] composable.
     *
     * @param savedInstanceState - The saved instance state that allows the restoration of the
     * activity's previous state.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WeatherAppTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("WEATHER BUDDY") },
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                ) { innerPadding ->
                    Forecast(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

