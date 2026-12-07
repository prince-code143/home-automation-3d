package com.homeautomation.threed.renderer

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.homeautomation.threed.model.Room
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class DollhouseRenderer(
    private val context: Context,
    private val rooms: List<Room>
) : GLSurfaceView.Renderer {

    private val mvpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)

    private var program = 0
    private var positionHandle = 0
    private var colorHandle = 0
    private var mvpMatrixHandle = 0

    private var angle = 0f
    private var distance = 10f

    // Cube vertices for room representation
    private val cubeVertices = floatArrayOf(
        // Front face
        -1f, -1f, 1f, 1f, -1f, 1f, 1f, 1f, 1f, -1f, 1f, 1f,
        // Back face
        -1f, -1f, -1f, -1f, 1f, -1f, 1f, 1f, -1f, 1f, -1f, -1f,
        // Top face
        -1f, 1f, -1f, -1f, 1f, 1f, 1f, 1f, 1f, 1f, 1f, -1f,
        // Bottom face
        -1f, -1f, -1f, 1f, -1f, -1f, 1f, -1f, 1f, -1f, -1f, 1f,
        // Right face
        1f, -1f, -1f, 1f, 1f, -1f, 1f, 1f, 1f, 1f, -1f, 1f,
        // Left face
        -1f, -1f, -1f, -1f, -1f, 1f, -1f, 1f, 1f, -1f, 1f, -1f
    )

    private val cubeColors = floatArrayOf(
        // Front (light blue)
        0.7f, 0.8f, 1f, 0.3f, 0.7f, 0.8f, 1f, 0.3f, 0.7f, 0.8f, 1f, 0.3f, 0.7f, 0.8f, 1f, 0.3f,
        // Back (light green)
        0.8f, 1f, 0.7f, 0.3f, 0.8f, 1f, 0.7f, 0.3f, 0.8f, 1f, 0.7f, 0.3f, 0.8f, 1f, 0.7f, 0.3f,
        // Top (white)
        1f, 1f, 1f, 0.5f, 1f, 1f, 1f, 0.5f, 1f, 1f, 1f, 0.5f, 1f, 1f, 1f, 0.5f,
        // Bottom (gray)
        0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f,
        // Right (light red)
        1f, 0.7f, 0.7f, 0.3f, 1f, 0.7f, 0.7f, 0.3f, 1f, 0.7f, 0.7f, 0.3f, 1f, 0.7f, 0.7f, 0.3f,
        // Left (light yellow)
        1f, 1f, 0.7f, 0.3f, 1f, 1f, 0.7f, 0.3f, 1f, 1f, 0.7f, 0.3f, 1f, 1f, 0.7f, 0.3f
    )

    private val drawOrder = shortArrayOf(
        0, 1, 2, 0, 2, 3, 4, 5, 6, 4, 6, 7,
        8, 9, 10, 8, 10, 11, 12, 13, 14, 12, 14, 15,
        16, 17, 18, 16, 18, 19, 20, 21, 22, 20, 22, 23
    )

    private lateinit var vertexBuffer: FloatBuffer
    private lateinit var colorBuffer: FloatBuffer
    private lateinit var drawListBuffer: java.nio.ShortBuffer

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.1f, 0.1f, 0.1f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        initBuffers()
        program = createProgram()
    }

    private fun initBuffers() {
        vertexBuffer = ByteBuffer.allocateDirect(cubeVertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(cubeVertices); position(0) }

        colorBuffer = ByteBuffer.allocateDirect(cubeColors.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(cubeColors); position(0) }

        drawListBuffer = ByteBuffer.allocateDirect(drawOrder.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .apply { put(drawOrder); position(0) }
    }

    private fun createProgram(): Int {
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)

        return GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vertexShader)
            GLES20.glAttachShader(prog, fragmentShader)
            GLES20.glLinkProgram(prog)
        }
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, shaderCode)
            GLES20.glCompileShader(shader)
        }
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Set camera position (isometric view for dollhouse effect)
        val eyeX = distance * cos(angle)
        val eyeY = distance * 0.7f
        val eyeZ = distance * sin(angle)

        Matrix.setLookAtM(viewMatrix, 0, 
            eyeX, eyeY, eyeZ, 
            0f, 0f, 0f, 
            0f, 1f, 0f)

        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        GLES20.glUseProgram(program)

        positionHandle = GLES20.glGetAttribLocation(program, "vPosition")
        colorHandle = GLES20.glGetAttribLocation(program, "vColor")
        mvpMatrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")

        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0)

        // Draw each room
        rooms.forEachIndexed { index, room ->
            drawRoom(room, index)
        }

        angle += 0.005f // Slow rotation
    }

    private fun drawRoom(room: Room, index: Int) {
        Matrix.setIdentityM(modelMatrix, 0)

        // Scale based on room dimensions (simplified)
        val scaleX = room.width / 2f
        val scaleY = room.height / 2f
        val scaleZ = room.length / 2f

        Matrix.scaleM(modelMatrix, 0, scaleX, scaleY, scaleZ)
        Matrix.translateM(modelMatrix, 0, room.x / 10f, 0f, room.y / 10f)

        val finalMatrix = FloatArray(16)
        Matrix.multiplyMM(finalMatrix, 0, mvpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, finalMatrix, 0)

        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer)

        GLES20.glEnableVertexAttribArray(colorHandle)
        GLES20.glVertexAttribPointer(colorHandle, 4, GLES20.GL_FLOAT, false, 0, colorBuffer)

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, drawOrder.size, 
            GLES20.GL_UNSIGNED_SHORT, drawListBuffer)

        GLES20.glDisableVertexAttribArray(positionHandle)
        GLES20.glDisableVertexAttribArray(colorHandle)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height
        Matrix.frustumM(projectionMatrix, 0, -ratio, ratio, -1f, 1f, 3f, 100f)
    }

    companion object {
        private const val vertexShaderCode = """
            uniform mat4 uMVPMatrix;
            attribute vec4 vPosition;
            attribute vec4 vColor;
            varying vec4 vColorOut;
            void main() {
                gl_Position = uMVPMatrix * vPosition;
                vColorOut = vColor;
            }
        """

        private const val fragmentShaderCode = """
            precision mediump float;
            varying vec4 vColorOut;
            void main() {
                gl_FragColor = vColorOut;
            }
        """
    }
}
