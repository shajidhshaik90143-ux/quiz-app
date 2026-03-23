package com.example.quiz

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class QuizActivity : AppCompatActivity() {

    private val questions = arrayOf(
        "Android is based on which OS?",
        "Which language is used for Android?",
        "What is an Activity?"
    )

    private val options = arrayOf(
        arrayOf("Windows", "Linux", "Mac", "DOS"),
        arrayOf("Python", "Kotlin", "Swift", "Ruby"),
        arrayOf("UI Screen", "Database", "Service", "Broadcast")
    )

    private val answers = intArrayOf(1, 1, 0)

    private var currentIndex = 0
    private var score = 0
    private var timer: CountDownTimer? = null

    // Views (fixes repeated findViewById warnings)
    private lateinit var txtQuestion: TextView
    private lateinit var txtTimer: TextView
    private lateinit var radioGroup: RadioGroup
    private lateinit var btnNext: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        // View initialization
        txtQuestion = findViewById(R.id.txtQuestion)
        txtTimer = findViewById(R.id.txtTimer)
        radioGroup = findViewById(R.id.radioGroup)
        btnNext = findViewById(R.id.btnNext)

        // Restore state after rotation
        if (savedInstanceState != null) {
            currentIndex = savedInstanceState.getInt("INDEX", 0)
            score = savedInstanceState.getInt("SCORE", 0)
        }

        loadQuestion()

        btnNext.setOnClickListener {
            checkAnswer()
            nextQuestion()
        }
    }

    private fun loadQuestion() {
        txtQuestion.text = questions[currentIndex]
        radioGroup.removeAllViews()

        for (i in options[currentIndex].indices) {
            val radioButton = RadioButton(this)
            radioButton.text = options[currentIndex][i]
            radioGroup.addView(radioButton)
        }

        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()

        timer = object : CountDownTimer(10_000, 1_000) {
            override fun onTick(millisUntilFinished: Long) {
                txtTimer.text = "Time Left: ${millisUntilFinished / 1000}s"
            }

            override fun onFinish() {
                nextQuestion()
            }
        }.start()
    }

    private fun checkAnswer() {
        val selectedId = radioGroup.checkedRadioButtonId
        if (selectedId != -1) {
            val selectedIndex =
                radioGroup.indexOfChild(findViewById(selectedId))
            if (selectedIndex == answers[currentIndex]) {
                score++
            }
        }
    }

    private fun nextQuestion() {
        timer?.cancel()
        currentIndex++

        if (currentIndex < questions.size) {
            loadQuestion()
        } else {
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("SCORE", score)
            intent.putExtra("TOTAL", questions.size)
            startActivity(intent)
            finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("INDEX", currentIndex)
        outState.putInt("SCORE", score)
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}
