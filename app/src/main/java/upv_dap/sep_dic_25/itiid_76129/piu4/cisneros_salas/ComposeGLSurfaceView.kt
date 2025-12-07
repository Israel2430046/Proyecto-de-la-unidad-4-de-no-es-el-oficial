package upv_dap.sep_dic_25.itiid_76129.piu4.cisneros_salas

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun ComposeGLSurfaceView(
    modifier: Modifier = Modifier,
    colorMode: Int
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            MyGLSurfaceView(context).apply {
                // Initial setup if needed
            }
        },
        update = { view ->
            view.setColorMode(colorMode)
        }
    )
}
