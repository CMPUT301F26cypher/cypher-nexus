package com.example.campsitereservationsystem
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.runtime.Composable
import androidx.compose.material3.Button
import androidx.compose.material3.Text
/**
 *
 *
 * Utilize uri - address of selected
 * Photo picker reuses same lines just going to make
 * a helper function to open photo picker and return uri of photo
 * Reusable button for selecting images, passes selected image
 * URI to calling screen.
 *
 * @param onImageSelected - callback that receives the URI of selected image
 */
@Composable
fun ImagePickerButton(
    onImageSelected: (Uri) -> Unit //Returns selected image URI
){
    //Initialize photo picker
    val imagePickerLauncher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null){
            onImageSelected(uri)
            Log.d("PhotoPicker", "Selected URI: $uri")
        }
    }

    // Launch photo picker
    Button(
        onClick = {
            imagePickerLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        }
    ){
        Text("Select Image")
    }
}