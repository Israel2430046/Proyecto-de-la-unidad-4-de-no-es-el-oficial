package upv_dap.sep_dic_25.itiid_76129.piu4.cisneros_salas

import android.content.Context
import android.graphics.Point
import android.opengl.GLSurfaceView
import android.util.AttributeSet
import android.view.MotionEvent


/**
 * Created by GabrielK on 6/22/2016.
 */
class MyGLSurfaceView : GLSurfaceView {
    var zooming: Boolean = false
    private var zoom: Int
    private var width = 0
    private var height = 0
    private val renderer: MyGLRenderer?
    private var timeOfLastZoom: Long

    constructor(context: Context?) : super(context) {
        setEGLContextClientVersion(2)
        setEGLConfigChooser(true)
        zoom = 4

        renderer = MyGLRenderer(zoom)
        setRenderer(renderer)
        timeOfLastZoom = System.currentTimeMillis()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
        setEGLContextClientVersion(2)
        setEGLConfigChooser(true)
        zoom = 4

        renderer = MyGLRenderer(zoom)
        setRenderer(renderer)
        timeOfLastZoom = System.currentTimeMillis()
    }

    constructor(context: Context?, width: Int, height: Int) : super(context) {
        setEGLContextClientVersion(2)
        setEGLConfigChooser(true)
        zoom = 4

        val size = Point()
        this.width = width
        this.height = height

        renderer = MyGLRenderer(zoom)
        // Set the renderer to our demo renderer, defined below.
        setRenderer(renderer)
        timeOfLastZoom = System.currentTimeMillis()
    }

    fun setColorMode(mode: Int) {
        queueEvent {
            renderer?.setColorMode(mode)
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        this.width = w
        this.height = h
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // return super.onTouchEvent(event);
        if (System.currentTimeMillis() - timeOfLastZoom > 250 && !zooming) {
            // onPause();
            if (event.getY() > height / 2 && zoom <= 1 || event.getY() <= height / 2 && zoom >= 9) return true
            queueEvent(object : Runnable {
                override fun run() {
                    zooming = true
                    if (event.getY() > height / 2) zoom--
                    else zoom++

                    // if (zoom < 1)
                    // zoom = 1;
                    // else if (zoom > 9)
                    // zoom = 9;
                    renderer?.zoom(zoom)
                    timeOfLastZoom = System.currentTimeMillis()
                    zooming = false
                }
            })

            // onResume();
        }
        return true
    }
}
