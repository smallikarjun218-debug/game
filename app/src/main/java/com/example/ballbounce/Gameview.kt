package com.example.ballbounce

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.MotionEvent

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback {

    private val thread: GameThread
    private var ballX = 200f
    private var ballY = 200f
    private var ballRadius = 50f
    private var ballSpeedX = 8f
    private var ballSpeedY = 10f
    private val paint = Paint()

    init {
        holder.addCallback(this)
        thread = GameThread(holder, this)
        paint.color = Color.RED
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        thread.setRunning(true)
        thread.start()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        var retry = true
        thread.setRunning(false)
        while (retry) {
            try {
                thread.join()
                retry = false
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
        }
    }

    fun update() {
        ballX += ballSpeedX
        ballY += ballSpeedY

        if (ballX - ballRadius < 0 || ballX + ballRadius > width) {
            ballSpeedX = -ballSpeedX
        }
        if (ballY - ballRadius < 0 || ballY + ballRadius > height) {
            ballSpeedY = -ballSpeedY
        }
    }

    override fun draw(canvas: Canvas) {
        super.draw(canvas)
        canvas.drawColor(Color.WHITE)
        canvas.drawCircle(ballX, ballY, ballRadius, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            ballSpeedX *= -1
            ballSpeedY *= -1
        }
        return true
    }
}

class GameThread(private val surfaceHolder: SurfaceHolder, private val gameView: GameView) : Thread() {

    private var running: Boolean = false

    fun setRunning(isRunning: Boolean) {
        running = isRunning
    }

    override fun run() {
        var canvas: Canvas?
        while (running) {
            canvas = null
            try {
                canvas = surfaceHolder.lockCanvas()
                synchronized(surfaceHolder) {
                    gameView.update()
                    gameView.draw(canvas)
                }
            } finally {
                if (canvas != null) {
                    surfaceHolder.unlockCanvasAndPost(canvas)
                }
            }
        }
    }
}