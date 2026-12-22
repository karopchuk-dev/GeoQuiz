package com.masters.geoquiz

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masters.geoquiz.ui.theme.GeoQuizTheme

data class Question(
    val text: String,
    val answer: Boolean
)

private val questions = listOf(
    Question("Canberra is the capital of Australia.", true),
    Question("The Pacific Ocean is larger than the Atlantic Ocean.", true),
    Question("The Suez Canal connects the Red Sea and the Indian Ocean.", false),
    Question("The source of the Nile River is in Egypt.", false),
    Question("The Amazon River is the longest river in the Americas.", true),
    Question("Lake Baikal is the world's oldest and deepest freshwater lake.", true)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GeoQuizTheme {
                GeoQuizScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeoQuizScreen() {

    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var answered by rememberSaveable { mutableStateOf(false) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var showResult by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current

    fun checkAnswer(userAnswer: Boolean) {
        if (answered) return

        val message = if (userAnswer == questions[currentIndex].answer) {
            score++
            "Correct!"
        } else {
            "Incorrect!"
        }

        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

        answered = true

        if (currentIndex == questions.lastIndex) {
            showResult = true
        }
    }

    if (showResult) {
        AlertDialog(
            onDismissRequest = {
                showResult = false
            },
            title = {
                Text("Result")
            },
            text = {
                Text("Correct answers: $score / ${questions.size}")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResult = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GeoQuiz") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = questions[currentIndex].text,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (!answered) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = { checkAnswer(true) }) {
                        Text("TRUE")
                    }

                    Button(onClick = { checkAnswer(false) }) {
                        Text("FALSE")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!(currentIndex == questions.lastIndex && answered)) {
                Button(
                    onClick = {
                        if (answered && currentIndex < questions.lastIndex) {
                            currentIndex++
                            answered = false
                        }
                    },
                    enabled = answered && currentIndex < questions.lastIndex,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("NEXT")
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun GeoQuizPreview() {
    GeoQuizTheme {
        GeoQuizScreen()
    }
}