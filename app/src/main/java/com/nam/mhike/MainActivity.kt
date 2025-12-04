package com.nam.mhike

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var rootLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rootLayout = findViewById(R.id.rootLayout)

        val btnAddHike: Button = findViewById(R.id.btnAddHike)
        val btnViewHikes: Button = findViewById(R.id.btnViewHikes)
        val btnViewObservations: Button = findViewById(R.id.btnViewObservations)

        btnAddHike.setOnClickListener { startActivity(Intent(this, AddHikeActivity::class.java)) }
        btnViewHikes.setOnClickListener { startActivity(Intent(this, ViewHikesActivity::class.java)) }
        btnViewObservations.setOnClickListener {
            val intent = Intent(this, ViewHikesActivity::class.java)
            intent.putExtra("mode", "selectObservation")
            startActivity(intent)
        }

        animateBackgroundGradient()


        setupButtonHover(btnAddHike)
        setupButtonHover(btnViewHikes)
        setupButtonHover(btnViewObservations)
    }

    private fun animateBackgroundGradient() {
        val colorBlue = 0xFF0080FF.toInt()
        val colorGreen = 0xFF008000.toInt()

        val gradientDrawable = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(colorBlue, colorGreen)
        )
        gradientDrawable.cornerRadius = 0f
        rootLayout.background = gradientDrawable
    }

    private fun setupButtonHover(button: Button) {
        val colorNormal = 0xFFFFFFFF.toInt()
        val colorHover = 0xFFEEEEEE.toInt()
        val textNormalColor = 0xFF000000.toInt()
        val textHoverColor = 0xFF000000.toInt()

        val gradientDrawable = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(colorNormal, colorNormal)
        )
        gradientDrawable.cornerRadius = 16f
        button.background = gradientDrawable
        button.setTextColor(textNormalColor)

        button.setOnHoverListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_HOVER_ENTER -> {
                    gradientDrawable.colors = intArrayOf(colorHover, colorHover)
                }
                MotionEvent.ACTION_HOVER_EXIT -> {
                    gradientDrawable.colors = intArrayOf(colorNormal, colorNormal)
                }
            }
            true
        }
    }
}
