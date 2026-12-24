package com.example.lab1

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt

data class Question(
    val textResId: Int,
    val answerResId: Int,
    val isTrue: Boolean,
    var isAnswered: Boolean = false
)

class MainActivity : AppCompatActivity() {

    private lateinit var scoreTextView: TextView
    private lateinit var questionTextView: TextView
    private lateinit var trueButton: Button
    private lateinit var falseButton: Button
    private lateinit var nextButton: ImageButton
    private lateinit var prevButton: ImageButton
    private lateinit var restartButton: Button

    // Повна база (10 питань)
    private val allQuestions = listOf(
        Question(R.string.q1, R.string.a1, true),
        Question(R.string.q2, R.string.a2, false),
        Question(R.string.q3, R.string.a3, true),
        Question(R.string.q4, R.string.a4, false),
        Question(R.string.q5, R.string.a5, true),
        Question(R.string.q6, R.string.a6, true),
        Question(R.string.q7, R.string.a7, false),
        Question(R.string.q8, R.string.a8, true),
        Question(R.string.q9, R.string.a9, false),
        Question(R.string.q10, R.string.a10, true)
    )

    // Пункт 8: випадкова обмежена вибірка (5 питань з 10)
    private var activeQuestions: MutableList<Question> = mutableListOf()
    private val quizLimit = 5
    private var currentIndex = 0
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        scoreTextView = findViewById(R.id.score_text_view)
        questionTextView = findViewById(R.id.question_text_view)
        trueButton = findViewById(R.id.true_button)
        falseButton = findViewById(R.id.false_button)
        nextButton = findViewById(R.id.next_button)
        prevButton = findViewById(R.id.prev_button)
        restartButton = findViewById(R.id.restart_button)

        trueButton.setOnClickListener { checkAnswer(true) }
        falseButton.setOnClickListener { checkAnswer(false) }

        nextButton.setOnClickListener { moveToNextUnanswered(1) }
        prevButton.setOnClickListener { moveToNextUnanswered(-1) }
        restartButton.setOnClickListener { startNewQuiz() }

        startNewQuiz()
    }

    private fun startNewQuiz() {
        score = 0
        currentIndex = 0
        // Випадкова вибірка з 5 питань, скидаємо статус відповіді
        activeQuestions = allQuestions
            .map { it.copy(isAnswered = false) }
            .shuffled()
            .take(quizLimit)
            .toMutableList()

        trueButton.isEnabled = true
        falseButton.isEnabled = true
        nextButton.isEnabled = true
        prevButton.isEnabled = true
        restartButton.visibility = View.GONE

        updateScore()
        updateQuestion()
    }

    private fun updateScore() {
        scoreTextView.text = getString(R.string.score_format, score, quizLimit)
    }

    private fun updateQuestion() {
        val currentQuestion = activeQuestions[currentIndex]
        questionTextView.setText(currentQuestion.textResId)
        questionTextView.setTextColor(Color.BLACK)
        trueButton.isEnabled = !currentQuestion.isAnswered
        falseButton.isEnabled = !currentQuestion.isAnswered
    }

    @SuppressLint("SetTextI18n")
    private fun checkAnswer(userAnswer: Boolean) {
        val currentQuestion = activeQuestions[currentIndex]
        if (currentQuestion.isAnswered) return

        currentQuestion.isAnswered = true
        trueButton.isEnabled = false
        falseButton.isEnabled = false

        val isCorrect = (userAnswer == currentQuestion.isTrue)
        if (isCorrect) {
            score++
            updateScore()
        }

        // Toast у верхній частині екрана (п. 2)
        val messageResId = if (isCorrect) R.string.correct_toast else R.string.incorrect_toast
        val toast = Toast.makeText(this, messageResId, Toast.LENGTH_SHORT)
        toast.setGravity(Gravity.TOP, 0, 150)
        toast.show()

        // Заміна питання на відповідь зеленим/червоним кольором (п. 3)
        val answerText = getString(currentQuestion.answerResId)
        if (isCorrect) {
            questionTextView.text = "${getString(R.string.answer_correct_prefix)}\n$answerText"
            questionTextView.setTextColor("#2E7D32".toColorInt())
        } else {
            questionTextView.text = "${getString(R.string.answer_incorrect_prefix)}\n$answerText"
            questionTextView.setTextColor(Color.RED)
        }

        // Якщо всі 5 питань пройдено
        if (activeQuestions.all { it.isAnswered }) {
            nextButton.isEnabled = false
            prevButton.isEnabled = false
            restartButton.visibility = View.VISIBLE
            questionTextView.append("\n\n" + getString(R.string.quiz_finished, score, quizLimit))
        }
    }

    // Пункт 7: пропуск питань, на які вже дано відповідь
    private fun moveToNextUnanswered(step: Int) {
        val total = activeQuestions.size
        if (activeQuestions.all { it.isAnswered }) return

        var nextIndex = currentIndex
        do {
            nextIndex = (nextIndex + step + total) % total
        } while (activeQuestions[nextIndex].isAnswered && nextIndex != currentIndex)

        currentIndex = nextIndex
        updateQuestion()
    }
}
