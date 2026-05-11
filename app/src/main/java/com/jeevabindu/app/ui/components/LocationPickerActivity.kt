package com.jeevabindu.app.ui.components

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import android.location.Geocoder
import java.util.Locale
import com.google.maps.android.compose.*

class LocationPickerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {

            LocationPickerScreen(
                onLocationSelected = { latLng, locationName ->

                    val resultIntent = Intent().apply {

                        putExtra("lat", latLng.latitude)
                        putExtra("lng", latLng.longitude)
                        putExtra(
                            "locationName",
                            locationName
                        )
                    }

                    setResult(Activity.RESULT_OK, resultIntent)

                    finish()
                }
            )
        }
    }
}

@Composable
fun LocationPickerScreen(
    onLocationSelected: (LatLng, String) -> Unit
) {

    val context = LocalContext.current
    val defaultLocation = LatLng(12.9716, 77.5946)

    var selectedLocation by remember {
        mutableStateOf<LatLng?>(null)
    }

    var selectedLocationName by remember {
        mutableStateOf("")
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            defaultLocation,
            12f
        )
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),

            cameraPositionState = cameraPositionState,

            onMapClick = { latLng ->

                selectedLocation = latLng

                val geocoder = Geocoder(context, Locale.getDefault())

                try {

                    val addresses = geocoder.getFromLocation(
                        latLng.latitude,
                        latLng.longitude,
                        1
                    )

                    val address = addresses?.firstOrNull()

                    val locationName = buildString {

                        address?.subLocality?.let {
                            append(it)
                        }

                        if (!address?.locality.isNullOrEmpty()) {

                            if (isNotEmpty()) append(", ")

                            append(address?.locality)
                        }
                    }

                    selectedLocationName = locationName

                } catch (e: Exception) {

                    e.printStackTrace()

                    selectedLocationName = "Unknown Location"
                }
            }
        ) {

            selectedLocation?.let {

                Marker(
                    state = MarkerState(position = it),
                    title = "Selected Location"
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    selectedLocation?.let {
                        onLocationSelected(it, selectedLocationName)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = selectedLocation != null
            ) {

                Text("Confirm Location")
            }
        }
    }
}