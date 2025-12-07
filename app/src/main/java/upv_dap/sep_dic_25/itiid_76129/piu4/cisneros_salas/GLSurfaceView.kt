package upv_dap.sep_dic_25.itiid_76129.piu4.cisneros_salas

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.SystemClock
import android.util.Log
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin


/**
 * Created by GabrielK on 6/21/2016.
 */
class MyGLRenderer // private FloatBuffer vertexBuffer;
    (private var zoom: Int) : GLSurfaceView.Renderer {
    private var programHandle = 0
    private val mModelMatrix = FloatArray(16)
    private val mMVPMatrix = FloatArray(16)
    private val mProjectionMatrix = FloatArray(16)
    private val mViewMatrix = FloatArray(16)

    // floats per trapezoid = 7 floats per vertex * 3 vertices per triangle * 2
    // triangles per trapezoid
    private val floatsPerTrap = 42

    /** How many bytes per float.  */
    private val mBytesPerFloat = 4

    /** How many elements per vertex.  */
    private val mStrideBytes = 7 * mBytesPerFloat

    /** Offset of the position data.  */
    private val mPositionOffset = 0

    /** Size of the position data in elements.  */
    private val mPositionDataSize = 3

    /** Offset of the color data.  */
    private val mColorOffset = 3

    /** Size of the color data in elements.  */
    private val mColorDataSize = 4

    /** This will be used to pass in the transformation matrix.  */
    private var mMVPMatrixHandle = 0

    /** This will be used to pass in model position information.  */
    private var mPositionHandle = 0

    /** This will be used to pass in model color information.  */
    private var mColorHandle = 0

    fun zoom(z: Int) {
        zoom = z
        setUp()
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.0f, 0.0f, 0.5f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glDepthMask(true)

        Matrix.setLookAtM(mViewMatrix, 0, 0f, 0f, 2f, 0f, 0f, -5f, 0f, 1f, 0f)

        programHandle = this.program
        mMVPMatrixHandle = GLES20.glGetUniformLocation(programHandle, "u_MVPMatrix")
        mPositionHandle = GLES20.glGetAttribLocation(programHandle, "a_Position")
        mColorHandle = GLES20.glGetAttribLocation(programHandle, "a_Color")
        GLES20.glUseProgram(programHandle)

        setUp()
    }

    private fun setUp() {
        // Random r = new Random();

        // Matrix.setLookAtM(mViewMatrix, 0, 0, 0, 2f, 0, 0, -5, 0, 1, 0);

        val verticesData = FloatArray(floatsPerTrap * 4.0.pow(zoom.toDouble()).toInt())

        var i = 0
        while (i < 2.0.pow(zoom.toDouble())) {
            var j = 0
            while (j < 2.0.pow(zoom.toDouble())) {
                System.arraycopy(
                    getVertexData(i, j), 0, verticesData,
                    (i * 2.0.pow(zoom.toDouble()) + j).toInt() * floatsPerTrap, floatsPerTrap
                )
                j++
            }
            i++
        }

        val vertexBuffer = ByteBuffer.allocateDirect(verticesData.size * mBytesPerFloat)
            .order(ByteOrder.nativeOrder()).asFloatBuffer()

        vertexBuffer.put(verticesData).position(0)

        val vertexBufferIdx: Int
        val buffers: IntArray? = IntArray(1)
        GLES20.glGenBuffers(1, buffers, 0)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffers!![0])
        GLES20.glBufferData(
            GLES20.GL_ARRAY_BUFFER, vertexBuffer.capacity() * mBytesPerFloat, vertexBuffer,
            GLES20.GL_STATIC_DRAW
        )
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)

        vertexBufferIdx = buffers[0]

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vertexBufferIdx)
        GLES20.glEnableVertexAttribArray(mPositionHandle)
        GLES20.glVertexAttribPointer(
            mPositionHandle,
            mPositionDataSize,
            GLES20.GL_FLOAT,
            false,
            mStrideBytes,
            0
        )

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vertexBufferIdx)
        GLES20.glEnableVertexAttribArray(mColorHandle)
        GLES20.glVertexAttribPointer(
            mColorHandle, mColorDataSize, GLES20.GL_FLOAT, false,
            mStrideBytes, mPositionDataSize * mBytesPerFloat
        )

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)

        // vertexBuffer.position(mPositionOffset);
        //
        //
        // GLES20.glVertexAttribPointer(mPositionHandle, mPositionDataSize,
        // GLES20.GL_FLOAT, false,
        // mStrideBytes, vertexBuffer);
        //
        //
        // GLES20.glEnableVertexAttribArray(mPositionHandle);
        //
        // vertexBuffer.position(mColorOffset);
        //
        // GLES20.glVertexAttribPointer(mColorHandle, mColorDataSize, GLES20.GL_FLOAT,
        // false,
        // mStrideBytes, vertexBuffer);
        //
        // GLES20.glEnableVertexAttribArray(mColorHandle);
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)

        // Create a new perspective projection matrix. The height will stay the same
        // while the width will vary as per aspect ratio.
        val ratio = width.toFloat() / height
        val left = -ratio
        val right = ratio
        val bottom = -1.0f
        val top = 1.0f
        val near = 1.0f
        val far = 10.0f

        Matrix.frustumM(mProjectionMatrix, 0, left, right, bottom, top, near, far)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT or GLES20.GL_COLOR_BUFFER_BIT)
        Matrix.setIdentityM(mModelMatrix, 0)
        val time = SystemClock.uptimeMillis() % 10000L
        val angleInDegrees = (360.0f / 5000.0f) * (time.toInt())

        // Draw the triangle facing straight on.
        Matrix.setIdentityM(mModelMatrix, 0)
        Matrix.rotateM(mModelMatrix, 0, angleInDegrees, -0.5f, 1.0f, 0.25f)

        // This multiplies the view matrix by the model matrix, and stores the result in
        // the MVP matrix
        // (which currently contains model * view).
        Matrix.multiplyMM(mMVPMatrix, 0, mViewMatrix, 0, mModelMatrix, 0)

        // This multiplies the modelview matrix by the projection matrix, and stores the
        // result in the MVP matrix
        // (which now contains model * view * projection).
        Matrix.multiplyMM(mMVPMatrix, 0, mProjectionMatrix, 0, mMVPMatrix, 0)
        GLES20.glUniformMatrix4fv(mMVPMatrixHandle, 1, false, mMVPMatrix, 0)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6 * 4.0.pow(zoom.toDouble()).toInt())
        // for (int i = 0; i < traps.size(); i++) {
        // drawTriangle(traps.get(i).getTri1());
        // drawTriangle(traps.get(i).getTri2());
        // }
    }

    private var mColorMode = MODE_GRADIENT

    fun setColorMode(mode: Int) {
        mColorMode = mode
        setUp()
    }

    private fun getVertexData(row: Int, col: Int): FloatArray {
        val inc = Math.PI * 2 / 2.0.pow(zoom.toDouble())
        val theta = row * inc - Math.PI
        // phi = col * inc - Math.PI;
        val phi = col * inc / 2

        // float color = (float) ((theta + Math.PI) / (2 * Math.PI));
        var color = 0f
        var r = 0f
        var g = 0f
        var b = 0f

        when (mColorMode) {
            MODE_VERTICAL -> {
                // Vertical sections (Meridians) - based on row index
                val section = row % 6
                when (section) {
                    0 -> { r = 1f; g = 0f; b = 0f } // Red
                    1 -> { r = 0f; g = 1f; b = 0f } // Green
                    2 -> { r = 0f; g = 0f; b = 1f } // Blue
                    3 -> { r = 1f; g = 1f; b = 0f } // Yellow
                    4 -> { r = 0f; g = 1f; b = 1f } // Cyan
                    5 -> { r = 1f; g = 0f; b = 1f } // Magenta
                }
            }

            MODE_HORIZONTAL -> {
                // Horizontal sections (Parallels) - based on col index
                val section = col % 6
                when (section) {
                    0 -> { r = 1f; g = 0f; b = 0f }
                    1 -> { r = 0f; g = 1f; b = 0f }
                    2 -> { r = 0f; g = 0f; b = 1f }
                    3 -> { r = 1f; g = 1f; b = 0f }
                    4 -> { r = 0f; g = 1f; b = 1f }
                    5 -> { r = 1f; g = 0f; b = 1f }
                }
            }

            MODE_FACES -> {
                // Individual polygons - Unique color per face
                val seed = (row * 31 + col * 17).toFloat()
                r = ((abs(sin(seed.toDouble())) * 100 % 100) / 100f).toFloat()
                g = ((abs(cos(seed.toDouble() * 1.1)) * 100 % 100) / 100f).toFloat()
                b = ((abs(sin(seed.toDouble() * 0.7)) * 100 % 100) / 100f).toFloat()
            }

            MODE_GRADIENT -> {
                color =
                    ((abs(theta / Math.PI)) / 2 + (abs((phi - Math.PI / 2) / (Math.PI / 2))) / 2).toFloat()
                r = color
                g = color
                b = color
            }

            else -> {
                color =
                    ((abs(theta / Math.PI)) / 2 + (abs((phi - Math.PI / 2) / (Math.PI / 2))) / 2).toFloat()
                r = color
                g = color
                b = color
            }
        }

        val spherePoints = arrayOf<DoubleArray?>(
            doubleArrayOf(theta, phi),
            doubleArrayOf(theta + inc, phi),
            doubleArrayOf(theta + inc, phi + inc / 2),
            doubleArrayOf(theta, phi + inc / 2)
        )
        val vertexPoints = Array<DoubleArray?>(4) { DoubleArray(3) }
        for (i in spherePoints.indices) vertexPoints[i] = sphereToXYZ(spherePoints[i]!!)

        return floatArrayOf(
            // Tri1
            (vertexPoints[0]!![0]).toFloat(),
            (vertexPoints[0]!![1]).toFloat(),
            (vertexPoints[0]!![2]).toFloat(),
            r,
            g,
            b,
            1.0f,

            (vertexPoints[1]!![0]).toFloat(),
            (vertexPoints[1]!![1]).toFloat(),
            (vertexPoints[1]!![2]).toFloat(),
            r,
            g,
            b,
            1.0f,

            (vertexPoints[3]!![0]).toFloat(),
            (vertexPoints[3]!![1]).toFloat(),
            (vertexPoints[3]!![2]).toFloat(),
            r,
            g,
            b,
            1.0f,  // tri2

            (vertexPoints[3]!![0]).toFloat(),
            (vertexPoints[3]!![1]).toFloat(),
            (vertexPoints[3]!![2]).toFloat(),
            r,
            g,
            b,
            1.0f,

            (vertexPoints[1]!![0]).toFloat(),
            (vertexPoints[1]!![1]).toFloat(),
            (vertexPoints[1]!![2]).toFloat(),
            r,
            g,
            b,
            1.0f,

            (vertexPoints[2]!![0]).toFloat(),
            (vertexPoints[2]!![1]).toFloat(),
            (vertexPoints[2]!![2]).toFloat(),
            r,
            g,
            b,
            1.0f,
        )
    }

    private fun sphereToXYZ(p: DoubleArray): DoubleArray {
        if (p.size != 2) Log.e("DEBUG", "you dun goofed")

        return doubleArrayOf(cos(p[0]) * sin(p[1]), sin(p[0]) * sin(p[1]), cos(p[1]))
    }

    val program: Int
        get() {
            val vertexShader =
                ("uniform mat4 u_MVPMatrix;      \n" // A constant representing the combined
                        // model/view/projection matrix.

                        + "attribute vec4 a_Position;     \n" // Per-vertex position information we will pass in.
                        + "attribute vec4 a_Color;        \n" // Per-vertex color information we will pass in.

                        + "varying vec4 v_Color;          \n" // This will be passed into the fragment shader.

                        + "void main()                    \n" // The entry point for our vertex shader.
                        + "{                              \n"
                        + "   v_Color = a_Color;          \n" // Pass the color through to the fragment shader.
                        // It will be interpolated across the triangle.
                        + "   gl_Position = u_MVPMatrix   \n" // gl_Position is a special variable used to store the final
                        // position.
                        + "               * a_Position;   \n" // Multiply the vertex by the matrix to get the final point in
                        + "}                              \n") // normalized screen coordinates.

            val fragmentShader =
                ("precision mediump float;       \n" // Set the default precision to medium. We
                        // don't need as high of a
                        // precision in the fragment shader.
                        + "varying vec4 v_Color;          \n" // This is the color from the vertex shader interpolated across
                        // the
                        // triangle per fragment.
                        + "void main()                    \n" // The entry point for our fragment shader.
                        + "{                              \n"
                        + "   gl_FragColor = v_Color;     \n" // Pass the color directly through the pipeline.
                        + "}                              \n")

            var vertexShaderHandle = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER)

            if (vertexShaderHandle != 0) {
                // Pass in the shader source.
                GLES20.glShaderSource(vertexShaderHandle, vertexShader)

                // Compile the shader.
                GLES20.glCompileShader(vertexShaderHandle)

                // Get the compilation status.
                val compileStatus = IntArray(1)
                GLES20.glGetShaderiv(vertexShaderHandle, GLES20.GL_COMPILE_STATUS, compileStatus, 0)

                // If the compilation failed, delete the shader.
                if (compileStatus[0] == 0) {
                    GLES20.glDeleteShader(vertexShaderHandle)
                    vertexShaderHandle = 0
                }
            }

            if (vertexShaderHandle == 0) {
                throw RuntimeException("Error creating vertex shader.")
            }

            // Load in the fragment shader shader.
            var fragmentShaderHandle = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER)

            if (fragmentShaderHandle != 0) {
                // Pass in the shader source.
                GLES20.glShaderSource(fragmentShaderHandle, fragmentShader)

                // Compile the shader.
                GLES20.glCompileShader(fragmentShaderHandle)

                // Get the compilation status.
                val compileStatus = IntArray(1)
                GLES20.glGetShaderiv(
                    fragmentShaderHandle,
                    GLES20.GL_COMPILE_STATUS,
                    compileStatus,
                    0
                )

                // If the compilation failed, delete the shader.
                if (compileStatus[0] == 0) {
                    GLES20.glDeleteShader(fragmentShaderHandle)
                    fragmentShaderHandle = 0
                }
            }

            if (fragmentShaderHandle == 0) {
                throw RuntimeException("Error creating fragment shader.")
            }

            // Create a program object and store the handle to it.
            var programHandle = GLES20.glCreateProgram()

            if (programHandle != 0) {
                // Bind the vertex shader to the program.
                GLES20.glAttachShader(programHandle, vertexShaderHandle)

                // Bind the fragment shader to the program.
                GLES20.glAttachShader(programHandle, fragmentShaderHandle)

                // Bind attributes
                GLES20.glBindAttribLocation(programHandle, 0, "a_Position")
                GLES20.glBindAttribLocation(programHandle, 1, "a_Color")

                // Link the two shaders together into a program.
                GLES20.glLinkProgram(programHandle)

                // Get the link status.
                val linkStatus = IntArray(1)
                GLES20.glGetProgramiv(programHandle, GLES20.GL_LINK_STATUS, linkStatus, 0)

                // If the link failed, delete the program.
                if (linkStatus[0] == 0) {
                    GLES20.glDeleteProgram(programHandle)
                    programHandle = 0
                }
            }

            if (programHandle == 0) {
                throw RuntimeException("Error creating program.")
            }

            return programHandle
        }

    companion object {
        // Color Modes
        const val MODE_GRADIENT: Int = 0
        const val MODE_VERTICAL: Int = 1
        const val MODE_HORIZONTAL: Int = 2
        const val MODE_FACES: Int = 3
    }
}