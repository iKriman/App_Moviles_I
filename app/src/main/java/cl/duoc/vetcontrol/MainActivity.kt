package cl.duoc.vetcontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import cl.duoc.vetcontrol.ui.PantallaVeterinaria

override fun onCreate(savedInstanceState: Bundle?) {
class MainActivity : ComponentActivity() {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PantallaVeterinaria()
            }
        }
    }
}
