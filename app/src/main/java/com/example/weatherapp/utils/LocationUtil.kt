package com.example.weatherapp.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.weatherapp.viewmodel.ForecastViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Composable that checks that specified permissions are granted.
 * Listenes to lifecycle events and requests the required permissions from the user if they are not yet granted.
 *
 * @param permissions - List of permissions to check and request.
 * @param requiredPermissions - Permissions that are required to be granted to move on.
 * @param onGranted - composable content that will be shown when all permissions are granted.
 */
@Composable
fun PermissionBox(
    permissions: List<String>,
    requiredPermissions: List<String>,
    onGranted: @Composable (grantedPermissions: List<String>) -> Unit
) {
    /** The current context used to check permissions and request them. */
    val context = LocalContext.current
    /** Lifecycle owner used to observe current composables lifecycle events. */
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    /** A mutable list that keeps track of granted permissions. */
    var grantedPermissions = remember { mutableStateListOf<String>() }
    /** A boolean flag to indicate if all necessary permissions have been granted. */
    var permissionGranted by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        /** Observer to observe lifecycle events to check and request necessary permissions when composable enters the foreground. */
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                grantedPermissions.clear()
                permissions.forEach { permission ->
                    if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                        grantedPermissions.add(permission)
                    }
                }
                permissionGranted = grantedPermissions.containsAll(requiredPermissions)
                if (!permissionGranted && context is Activity) {
                    ActivityCompat.requestPermissions(context,permissions.toTypedArray(), 0)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    if (permissionGranted) {
        onGranted(grantedPermissions)
    }
}

/**
 * Composable that fetches the current location and passes it to ViewModel to fetch weather data.
 * Uses [PermissionBox] to ensure that appropriate permissions are granted.
 * Chooses appropriate location accuracy ant fetches the current location. On Success, calls [ForecastViewModel.fetchCity]
 * with the coordinates to get the display name for the location.
 */
@Composable
@SuppressLint("MissingPermission")
fun FetchCurrent(viewModel: ForecastViewModel) {
    /** Coroutine scope tied to lifecycle used to launch background tasks. */
    val scope = rememberCoroutineScope()
    /** Current context of the composable used to access system services. */
    val context = LocalContext.current
    /** Initializes the fused location provider client to access device location. */
    val locationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }
    /** The list of permissions the app requests from user. */
     val permissions = listOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)

    PermissionBox(
        permissions = permissions,
        requiredPermissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION)
    ) { grantedPermissions ->
        LaunchedEffect(grantedPermissions.toString()) {
            /** Checks if precise location permission is granted. */
            val usePrecise = grantedPermissions.contains(Manifest.permission.ACCESS_FINE_LOCATION)
            /** Set location priority based on granted permissions. */
            val priority = if (usePrecise) {
                Priority.PRIORITY_HIGH_ACCURACY
            } else {
                Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }
            scope.launch(Dispatchers.IO) {
                try {
                    /** Retrieve the current location with the selected accuracy. */
                    val location = locationClient
                        .getCurrentLocation(priority, CancellationTokenSource().token)
                        .await()
                    location?.let {
                        viewModel.fetchCity(it.latitude, it.longitude)
                    } ?:run {
                        Log.e("FetchCurrent", "Location was null")
                    }
                } catch (e: Exception) {
                    Log.e("FetchCurrent", "Error while fetching location: ${e.message}")
                }
            }
        }
    }
}

