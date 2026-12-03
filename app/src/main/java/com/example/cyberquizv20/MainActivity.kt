package com.example.cyberquizv20

import android.os.Bundle
import android.view.Gravity
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cyberquizv20.ui.theme.CyberQuizV20Theme

data class QuizQuestion(
    val textResId: Int,
    val answer: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CyberQuizV20Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    QuizScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

private fun createRandomQuestionSet(): List<QuizQuestion> {
    val allQuestions = listOf(
        QuizQuestion(R.string.question_https, true),
        QuizQuestion(R.string.question_hsts, false),
        QuizQuestion(R.string.question_xss, true),
        QuizQuestion(R.string.question_csp, true),
        QuizQuestion(R.string.question_clickjacking, true),
        QuizQuestion(R.string.question_git_dvcs, false),
        QuizQuestion(R.string.question_adb, true),
        QuizQuestion(R.string.question_compose, true),
        QuizQuestion(R.string.question_port_https, false),
        QuizQuestion(R.string.question_mitm, true)
    )
    // Випадкова обмежена вибірка 5 питань із 10 (Пункт 8)
    return allQuestions.shuffled().take(5)
}

@Composable
fun QuizScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Список невідповіданих запитань (Пункти 7, 8)
    val unansweredQuestions = remember {
        mutableStateListOf<QuizQuestion>().apply {
            addAll(createRandomQuestionSet())
        }
    }
    var totalQuestions by remember { mutableIntStateOf(unansweredQuestions.size) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }

    // Стан поточної відповіді (Пункти 3, 7)
    var isAnswered by remember { mutableStateOf(false) }
    var lastAnswerCorrect by remember { mutableStateOf(false) }
    var lastCorrectAnswerValue by remember { mutableStateOf(true) }

    val quizCompleted = unansweredQuestions.isEmpty()

    @Suppress("DEPRECATION")
    fun showTopToast(isCorrect: Boolean) {
        val messageRes = if (isCorrect) R.string.correct_toast else R.string.incorrect_toast
        val toast = Toast.makeText(context, messageRes, Toast.LENGTH_SHORT)
        // Відображення Toast у верхній частині екрана (Пункт 2)
        toast.setGravity(Gravity.TOP, 0, 160)
        toast.show()
    }

    fun checkAnswer(userAnswer: Boolean) {
        if (isAnswered || quizCompleted) return
        val currentQuestion = unansweredQuestions[currentIndex]
        val isCorrect = (userAnswer == currentQuestion.answer)
        if (isCorrect) {
            score++
        }
        lastAnswerCorrect = isCorrect
        lastCorrectAnswerValue = currentQuestion.answer
        isAnswered = true
        showTopToast(isCorrect)
    }

    fun navigate(step: Int) {
        if (quizCompleted) return
        if (isAnswered) {
            // Видаляємо запитання, на яке вже дано відповідь, щоб воно не показувалось при прокручуванні (Пункт 7)
            unansweredQuestions.removeAt(currentIndex)
            isAnswered = false
            if (unansweredQuestions.isNotEmpty()) {
                currentIndex = if (step < 0) {
                    (currentIndex - 1 + unansweredQuestions.size) % unansweredQuestions.size
                } else {
                    currentIndex % unansweredQuestions.size
                }
            }
        } else if (unansweredQuestions.size > 1) {
            currentIndex = (currentIndex + step + unansweredQuestions.size) % unansweredQuestions.size
        }
    }

    fun restartQuiz() {
        unansweredQuestions.clear()
        unansweredQuestions.addAll(createRandomQuestionSet())
        totalQuestions = unansweredQuestions.size
        currentIndex = 0
        score = 0
        isAnswered = false
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Лічильник балів (Пункт 7)
            Text(
                text = stringResource(id = R.string.score_format, score, totalQuestions),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (!quizCompleted) {
                Text(
                    text = stringResource(id = R.string.remaining_format, unansweredQuestions.size),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 28.dp)
                )

                val currentQuestion = unansweredQuestions[currentIndex]

                // Питання або кольорова відповідь після вибору (Пункти 1, 3)
                if (!isAnswered) {
                    Text(
                        text = stringResource(id = currentQuestion.textResId),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 28.dp)
                    )
                } else {
                    val statusText = stringResource(
                        id = if (lastAnswerCorrect) R.string.correct_toast else R.string.incorrect_toast
                    )
                    val answerText = stringResource(
                        id = if (lastCorrectAnswerValue) R.string.answer_result_true else R.string.answer_result_false
                    )
                    val feedbackColor = if (lastAnswerCorrect) {
                        Color(0xFF2E7D32) // Зелений колір при правильній відповіді
                    } else {
                        Color(0xFFC62828) // Червоний колір при помилці
                    }

                    Text(
                        text = "$statusText\n$answerText",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = feedbackColor,
                        modifier = Modifier.padding(bottom = 28.dp)
                    )
                }

                // Кнопки варіантів відповідей (Пункти 1, 7)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Button(
                        onClick = { checkAnswer(true) },
                        enabled = !isAnswered
                    ) {
                        Text(text = stringResource(id = R.string.answer_true))
                    }
                    Button(
                        onClick = { checkAnswer(false) },
                        enabled = !isAnswered
                    ) {
                        Text(text = stringResource(id = R.string.answer_false))
                    }
                }

                // Графічні кнопки навігації зі стрілками (Пункт 5)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navigate(-1) },
                        enabled = isAnswered || unansweredQuestions.size > 1,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.arrow_left),
                            contentDescription = stringResource(id = R.string.prev_question_desc),
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground),
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    IconButton(
                        onClick = { navigate(1) },
                        enabled = isAnswered || unansweredQuestions.size > 1,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.arrow_right),
                            contentDescription = stringResource(id = R.string.next_question_desc),
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            } else {
                // Фінальний екран результатів (Пункт 7)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(id = R.string.quiz_finished, score, totalQuestions),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                Button(onClick = { restartQuiz() }) {
                    Text(text = stringResource(id = R.string.restart_quiz))
                }
            }
        }
    }
}

// Демонстраційна функція Greeting із Додаткової інформації до практичної №1 (Пункт 0)
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Surface(color = Color.Red) {
        Text(
            text = "Hello $name!",
            modifier = modifier.padding(24.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CyberQuizV20Theme {
        Greeting("Android")
    }
}

@Preview(showBackground = true)
@Composable
fun QuizScreenPreview() {
    CyberQuizV20Theme {
        QuizScreen()
    }
}
