

package com.example.quiztrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuizApp()
        }
    }
}

@Composable
fun QuizApp() {
    val questions = listOf(
        Question(
            text = "Аниме Созданный в Бездне не имеет жанра",
            answers = listOf("Мукбанг", "Триллер", "Приключения", "Фентези"),
            correctAnswerIndex = 0
        ),
        Question(
            text = "Сколько частей в 4 сезоне атаки Титанов?",
            answers = listOf("2", "3", "4", "5"),
            correctAnswerIndex = 1
        ),
        Question(
            text = "Продолжите диалог: «Hello everynyan! How are you? I'm fine.»",
            answers = listOf("Excuse me?", "Who are you?", "Oh my god!", "BRUH"),
            correctAnswerIndex = 2
        ),
        Question(
            text = "Кто рисовал 3 сезон Ванпанчмена?",
            answers = listOf("Mappa", "Funimation", "J.C. Staff", "Kagura"),
            correctAnswerIndex = 2
        ),
        Question(
            text = "Аниме про человека, который просто хотел быть счастливым",
            answers = listOf("Коносуба", "Фрирен", "Маг-целитель", "Берсерк"),
            correctAnswerIndex = 3
        )
    )

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Welcome) }
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var selectedAnswerIndex by remember { mutableStateOf<Int?>(null) }
    var answered by remember { mutableStateOf(false) }

    fun startQuiz() {
        currentQuestionIndex = 0
        score = 0
        selectedAnswerIndex = null
        currentScreen = Screen.Question
    }

    fun selectAnswer(index: Int) {
        selectedAnswerIndex = index
    }

    fun nextQuestion() {
        if (selectedAnswerIndex == questions[currentQuestionIndex].correctAnswerIndex) {
            score++
        }

        if (currentQuestionIndex < questions.lastIndex) {
            currentQuestionIndex++
            selectedAnswerIndex = null
            answered = false
        } else {
            currentScreen = Screen.Result
        }
    }

    fun questionAnswered(){
        answered = true
    }

    when (currentScreen) {
        Screen.Welcome -> WelcomeScreen(onStartClick = ::startQuiz)
        Screen.Question -> QuestionScreen(
            question = questions[currentQuestionIndex],
            questionNumber = currentQuestionIndex + 1,
            totalQuestions = questions.size,
            selectedAnswerIndex = selectedAnswerIndex,
            onAnswerSelected = ::selectAnswer,
            onNextClick = ::nextQuestion,
            answerEnabled = selectedAnswerIndex != null && !answered,
            answered = answered,
            onAnswered = ::questionAnswered,
        )
        Screen.Result -> ResultScreen(
            score = score,
            totalQuestions = questions.size,
            onRestartClick = ::startQuiz
        )
    }
}

sealed class Screen {
    object Welcome : Screen()
    object Question : Screen()
    object Result : Screen()
}

data class Question(
    val text: String,
    val answers: List<String>,
    val correctAnswerIndex: Int
)

@Composable
fun WelcomeScreen(onStartClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Аниме-пахан",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "Простая викторина с простыми вопросами и не менее простыми ответами." +
                        "Главной темой вопросов является аниме. 5 вопросов по 4 ответа." +
                        "Всё просто - жми и отвечай!",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = "НАЧАТЬ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
@Composable
fun QuestionScreen(
    question: Question,
    questionNumber: Int,
    totalQuestions: Int,
    selectedAnswerIndex: Int?,
    onAnswerSelected: (Int) -> Unit,
    onNextClick: () -> Unit,
    onAnswered: () -> Unit,
    answerEnabled: Boolean,
    answered: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Номер вопроса
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Вопрос $questionNumber/$totalQuestions",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF6200EE)
                )
            }

            // Текст вопроса
            Text(
                text = question.text,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            )

            // Варианты ответов
            question.answers.forEachIndexed { index, answer ->
                val isSelected = selectedAnswerIndex == index
                val isCorrect = isSelected && index == question.correctAnswerIndex && answered
                val isIncorrect = isSelected && index != question.correctAnswerIndex && answered

                val backgroundColor = when {
                    isCorrect -> Color(0xFF00C853).copy(alpha = 0.15f)
                    isIncorrect -> Color(0xFFF44336).copy(alpha = 0.15f)
                    isSelected -> Color(0xFF6200EE).copy(alpha = 0.1f)
                    else -> MaterialTheme.colorScheme.surface
                }

                val textColor = when {
                    isCorrect -> Color(0xFF00C853)
                    isIncorrect -> Color(0xFFF44336)
                    isSelected -> Color(0xFF6200EE)
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(backgroundColor)
                        .clickable { onAnswerSelected(index) }
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = answer,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Normal,
                        color = textColor,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Кнопка "Ответить"
            Button(
                onClick = onAnswered,
                enabled = answerEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (answerEnabled) Color(0xFF6200EE) else Color.Gray,
                    disabledContainerColor = Color.Gray.copy(alpha = 0.4f)
                )
            ) {
                Text(
                    text = "Ответить",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Кнопка "Далее"
            Button(
                onClick = onNextClick,
                enabled = answered,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (answered) Color(0xFF6200EE) else Color.Gray,
                    disabledContainerColor = Color.Gray.copy(alpha = 0.4f)
                )
            ) {
                Text(
                    text = "ДАЛЕЕ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ResultScreen(
    score: Int,
    totalQuestions: Int,
    onRestartClick: () -> Unit
) {
    val percentage = (score * 100) / totalQuestions
    val comment = when {
        percentage >= 90 -> "Да ты анимешник!"
        percentage >= 70 -> "Наааааайс!"
        percentage >= 50 -> "Неплохо! Хотя нет, плохо"
        else -> "Мдээээ..."
    }

    val resultColor = when {
        percentage >= 90 -> Color(0xFF00C853)
        percentage >= 70 -> Color(0xFF6200EE)
        percentage >= 50 -> Color(0xFFFF9800)
        else -> Color(0xFF37474F)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Результат",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = resultColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(resultColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score/$totalQuestions",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = resultColor
                    )
                    Text(
                        text = "${percentage}%",
                        style = MaterialTheme.typography.headlineSmall,
                        color = resultColor.copy(alpha = 0.8f)
                    )
                }
            }

            Text(
                text = comment,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = resultColor,
                modifier = Modifier
                    .padding(vertical = 32.dp)
                    .fillMaxWidth()
            )

            Button(
                onClick = onRestartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = "НАЧАТЬ ЗАНОВО",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}