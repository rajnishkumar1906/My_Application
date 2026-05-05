package com.rajnishkumar.myapplication

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class RocketCanvasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(RocketView(this))
    }

    inner class RocketView(context: Context) : View(context) {
        private var rocketX = 300f
        private var rocketY = 800f
        private val paint = Paint().apply {
            color = Color.RED
            style = Paint.Style.FILL
        }

        @SuppressLint("DrawAllocation")
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            // Simple Rocket Shape (Triangle on top of Rectangle)
            canvas.drawRect(rocketX - 25, rocketY, rocketX + 25, rocketY + 100, paint)
            
            val path = android.graphics.Path().apply {
                moveTo(rocketX, rocketY - 50)
                lineTo(rocketX - 40, rocketY)
                lineTo(rocketX + 40, rocketY)
                close()
            }
            canvas.drawPath(path, paint)
        }

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
                rocketX = event.x
                rocketY = event.y
                invalidate() // Redraw
            }
            return true
        }
    }
}