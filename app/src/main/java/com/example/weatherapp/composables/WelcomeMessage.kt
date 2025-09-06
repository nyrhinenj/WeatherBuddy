package com.example.weatherapp.composables

import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.weatherapp.R
import com.example.weatherapp.ui.theme.bristol
import com.example.weatherapp.utils.FetchCurrent
import com.example.weatherapp.viewmodel.ForecastViewModel


/**
 * Composable to display Welcome message when the app starts.
 * Display loading message if the gps permission is granted, if not, display error message to guide user forward.
 *
 * @param viewModel - ViewModel instance.
 */
@Composable
fun Message(viewModel: ForecastViewModel) {
    /** Updated when fetching the current location */
    var isFetchingLocation by remember { mutableStateOf(false) }
    /** Current context of the composable used to access system services. */
    val context = LocalContext.current
    /** Stores the state of the gps permissions */
    var gpsPermissionGranted by remember { mutableStateOf(false) }
    LaunchedEffect(isFetchingLocation) {

        /** Check if gps is permitted */
        gpsPermissionGranted = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    /** variable to track if there is any problems with gps permissions. */
    var problem by remember { mutableStateOf(false) }

    Box(modifier = Modifier
        .fillMaxSize()
        .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card (
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 5.dp,
                    color = Color(0xFFFFC2E0),
                    shape = RoundedCornerShape(12.dp)
                ),
            elevation = CardDefaults.cardElevation(6.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFECFF)
            )
        ) {
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!gpsPermissionGranted) {
                    Text(
                        text = "NOTE: GPS permission is required to use the app",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(15.dp))
                }
                Image(
                    painterResource(id = R.drawable.weather_app),
                    contentDescription = "Wind",
                    modifier = Modifier.size(250.dp)
                )
                Spacer(modifier = Modifier.height(15.dp))
                if (gpsPermissionGranted || isFetchingLocation && !problem) {
                    Text(
                        text = "LOADING FORECAST, PLEASE WAIT...",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.Black
                    )
                }

                if (problem){
                    Text(
                        text = "PROBLEM OCCURED WHILE TRYING TO RESOLVE GPS PERMISSION. TRY RESTARTING THE APP",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.Black
                    )
                }

                if (!gpsPermissionGranted && !isFetchingLocation) {
                    Button(
                        onClick = {
                            isFetchingLocation = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFC2E0),
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .padding(top = 16.dp)
                    ) {
                        Text(
                            text ="FETCH CURRENT LOCATION",
                            fontFamily = bristol
                            )
                    }
                }
                if (isFetchingLocation) {
                    FetchCurrent(viewModel)
                    if (gpsPermissionGranted) {
                        problem = false
                    } else {
                        problem = true
                    }
                }
            }
        }
    }
}
