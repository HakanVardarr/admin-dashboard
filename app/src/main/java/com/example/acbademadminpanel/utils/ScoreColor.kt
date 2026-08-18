package com.example.acbademadminpanel.utils

import androidx.core.graphics.toColorInt

object ScoreColor {

    data class ScoreStyle(val background: Int, val text: Int)

    fun styleFor(score: Int): ScoreStyle = when {
        score >= 80 -> ScoreStyle("#E6F4EA".toColorInt(), "#1E7E34".toColorInt())
        score >= 50 -> ScoreStyle("#FFF4E5".toColorInt(), "#B85C00".toColorInt())
        else -> ScoreStyle("#F1F3F5".toColorInt(), "#6C757D".toColorInt())
    }
}