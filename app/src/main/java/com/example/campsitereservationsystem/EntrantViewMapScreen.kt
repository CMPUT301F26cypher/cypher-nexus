package com.example.campsitereservationsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.campsitereservationsystem.OwnerCampsitesPath.Campsite
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.Marker

@Composable
fun EntrantViewMapScreen(
    campsite: Campsite,
    onBack: () -> Unit
){
    val green = Color(0xFF819F5C)

    Box(
        modifier = Modifier
            .fillMaxSize()
            //.padding(16.dp)
    ) {

        val latitude = campsite.latitude
        val longitude = campsite.longitude

        if (latitude != null && longitude != null) {
            MapboxMap(
                modifier = Modifier.fillMaxSize(),
                mapViewportState = rememberMapViewportState {
                    setCameraOptions {
                        zoom(9.0)
                        center(Point.fromLngLat(longitude, latitude))
                        pitch(0.0)
                        bearing(0.0)
                    }
                }
            ){
                Marker(
                    point = Point.fromLngLat(longitude, latitude),
                    color = Color.Red,
                    stroke = Color.Black,
                    text = campsite.name
                )
            }
        } else {
            Text("Campsite location is unavailable")
        }


        Button(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .scale(1.2f)
                .padding(
                    horizontal = 16.dp,
                    vertical = 16.dp
                ),
            colors = ButtonDefaults.buttonColors(
                containerColor = green,
                contentColor = Color.Black
            )
        ) {
            Text("Back")
        }
    }
}