package upv_dap.sep_dic_25.itiid_76129.piu4.cisneros_salas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SphereDemoScreen()
                }
            }
        }
    }
}

@Composable
fun SphereDemoScreen() {
    var selectedMode by remember { mutableIntStateOf(MyGLRenderer.MODE_GRADIENT) }

    Column(modifier = Modifier.fillMaxSize()) {
        ComposeGLSurfaceView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            colorMode = selectedMode
        )

        ModeSelectionPanel(
            selectedMode = selectedMode,
            onModeSelected = { selectedMode = it }
        )
    }
}

@Composable
fun ModeSelectionPanel(
    selectedMode: Int,
    onModeSelected: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .selectableGroup()
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 64.dp)
    ) {
        Text(
            text = "Seleccione el modo de color:",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        val radioOptions = listOf(
            "Gradiente" to MyGLRenderer.MODE_GRADIENT,
            "Secciones Verticales" to MyGLRenderer.MODE_VERTICAL,
            "Secciones Horizontales" to MyGLRenderer.MODE_HORIZONTAL,
            "Caras" to MyGLRenderer.MODE_FACES
        )

        radioOptions.forEach { (text, mode) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (text == radioOptions.first { it.second == selectedMode }.first),
                        onClick = { onModeSelected(mode) },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (mode == selectedMode),
                    onClick = null // null recommended for accessibility with selectable
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        }
    }
}