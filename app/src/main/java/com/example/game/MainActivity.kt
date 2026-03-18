package com.example.game

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.GridLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private var gameGrid: GridLayout? = null
    private val ROWS = 5
    private val COLS = 3

    // Кольори: 0 - Червоний, 1 - Жовтий, 2 - Зелений
    private val colors = intArrayOf(Color.RED, Color.YELLOW, Color.GREEN)
    private val buttons = mutableListOf<Button>()

    private var currentLevel = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameGrid = findViewById(R.id.gameGrid)
        initGame()
    }

    private fun initGame() {
        gameGrid?.removeAllViews()
        buttons.clear()

        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val buttonSize = (screenWidth / COLS) - 20

        // Налаштовуємо сітку
        gameGrid?.columnCount = COLS
        gameGrid?.rowCount = ROWS

        for (i in 0 until (ROWS * COLS)) {
            val btn = Button(this).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = buttonSize
                    height = buttonSize
                    setMargins(10, 10, 10, 10)
                }

                // Рандомний стартовий колір
                val colorIndex = Random.nextInt(colors.size)
                setBackgroundColor(colors[colorIndex])
                tag = colorIndex // Зберігаємо індекс кольору

                setOnClickListener {
                    changeColor(this)
                    checkWin()
                }
            }
            buttons.add(btn)
            gameGrid?.addView(btn)
        }
    }

    private fun changeColor(btn: Button) {
        val currentIndex = btn.tag as Int
        val nextIndex = (currentIndex + 1) % colors.size
        btn.setBackgroundColor(colors[nextIndex])
        btn.tag = nextIndex
    }

    private fun checkWin() {
        Log.d("GameDebug", "Перевірка перемоги для рівня: $currentLevel")
        val isWin = when (currentLevel) {
            1 -> checkLevel1()
            2 -> checkLevel2()
            3 -> checkLevel3()
            4 -> checkLevel4()
            else -> false
        }
        if (isWin) {
            Log.d("GameDebug", "ПЕРЕМОГА!")
            showWinDialog()
        }
    }

    // Рівень 1: Всі квадрати одного кольору
    private fun checkLevel1(): Boolean {
        val firstTag = buttons[0].tag as Int
        return buttons.all { it.tag == firstTag }
    }

    // Рівень 2: 1-й стовпчик Жовтий (1), 2-й Червоний (0), 3-й Зелений (2)
    private fun checkLevel2(): Boolean {
        for (i in buttons.indices) {
            val col = i % COLS
            val targetColor = when (col) {
                0 -> 1 // Жовтий
                1 -> 0 // Червоний
                2 -> 2 // Зелений
                else -> -1
            }
            if (buttons[i].tag != targetColor) return false
        }
        return true
    }

    // Рівень 3: У кожному рядку рівно 1 червоний (0)
    private fun checkLevel3(): Boolean {
        for (row in 0 until ROWS) {
            var redCount = 0
            for (col in 0 until COLS) {
                if (buttons[row * COLS + col].tag == 0) redCount++
            }
            if (redCount != 1) return false
        }
        return true
    }

    // Рівень 4: Сусідні кольори не повторюються (по горизонталі та вертикалі)
    private fun checkLevel4(): Boolean {
        for (i in buttons.indices) {
            val row = i / COLS
            val col = i % COLS

            // КРИТИЧНО: додаємо "as Int", щоб порівнювати саме цифри
            val currentTag = buttons[i].tag as Int

            // Перевірка ПРАВОРУЧ
            if (col < COLS - 1) {
                val rightTag = buttons[i + 1].tag as Int
                if (currentTag == rightTag) return false
            }

            // Перевірка ЗНИЗУ
            if (row < ROWS - 1) {
                val bottomTag = buttons[i + COLS].tag as Int
                if (currentTag == bottomTag) return false
            }
        }
        return true
    }
    private fun showWinDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Рівень $currentLevel пройдено!")
        builder.setMessage("Вітаю! Що робимо далі?")

        builder.setPositiveButton("Наступний рівень") { _, _ ->
            if (currentLevel < 4) {
                currentLevel++
                initGame()
            } else {
                currentLevel = 1
                initGame() // Повернення на початок після 4 рівня
            }
        }

        builder.setNeutralButton("Спочатку") { _, _ ->
            initGame()
        }

        builder.setNegativeButton("Закрити") { _, _ ->
            finish()
        }

        builder.setCancelable(false)
        builder.show()
    }
}