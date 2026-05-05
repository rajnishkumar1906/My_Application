package com.rajnishkumar.myapplication

import android.graphics.drawable.AnimationDrawable
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.view.animation.RotateAnimation
import android.view.animation.TranslateAnimation
import android.widget.Button
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class Animations : AppCompatActivity() {

    private lateinit var iv: ImageView
    private lateinit var fadeInBtn: Button
    private lateinit var zoomBtn: Button
    private lateinit var moveBtn: Button
    private lateinit var rotateBtn: Button
    private lateinit var seqIv: ImageView
    private lateinit var startSeqBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_animations)

        // Views
        iv = findViewById(R.id.iv)
        fadeInBtn = findViewById(R.id.fadeIn)
        zoomBtn = findViewById(R.id.zoom)
        moveBtn = findViewById(R.id.move)
        rotateBtn = findViewById(R.id.rotate)
        seqIv = findViewById(R.id.seqIv)
        startSeqBtn = findViewById(R.id.startSeq)

        // Fade In (XML from res/anim)
        fadeInBtn.setOnClickListener {
            val anim = AnimationUtils.loadAnimation(this, R.anim.fade_in)
            iv.startAnimation(anim)
        }

        // Zoom (XML from res/anim)
        zoomBtn.setOnClickListener {
            val anim = AnimationUtils.loadAnimation(this, R.anim.scale_in)
            iv.startAnimation(anim)
        }

        // Translate (Kotlin only)
        moveBtn.setOnClickListener {
            val moveAnim = TranslateAnimation(
                0f, 300f,   // X: move right
                0f, 0f      // Y: no vertical movement
            ).apply {
                duration = 1000
                fillAfter = true
            }

            iv.startAnimation(moveAnim)
        }

        // Rotate (Kotlin only)
        rotateBtn.setOnClickListener {
            val rotateAnim = RotateAnimation(
                0f, 360f,
                RotateAnimation.RELATIVE_TO_SELF, 0.5f,
                RotateAnimation.RELATIVE_TO_SELF, 0.5f
            ).apply {
                duration = 1000
                fillAfter = true
            }

            iv.startAnimation(rotateAnim)
        }

        // Sequence Animation (AnimationDrawable)
        startSeqBtn.setOnClickListener {
            val animation = seqIv.drawable as? AnimationDrawable
            animation?.stop()
            animation?.start()
        }
    }
}