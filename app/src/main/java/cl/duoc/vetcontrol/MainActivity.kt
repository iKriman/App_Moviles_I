package cl.duoc.vetcontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import cl.duoc.vetcontrol.ui.PantallaVeterinaria

/** Punto de entrada Android: onCreate pertenece a la clase MainActivity. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PantallaVeterinaria()
            }
        }
    }
}
