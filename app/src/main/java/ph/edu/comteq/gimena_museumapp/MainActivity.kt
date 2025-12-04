// MainActivity.kt
package ph.edu.comteq.gimena_museumapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ph.edu.comteq.gimena_museumapp.ui.theme.Gimena_MuseumAppTheme


val playfairdisplayregular = FontFamily(
    Font(resId = R.font.playfairdisplayregular, weight = FontWeight.Normal)
)
val optima = FontFamily(
    Font(resId = R.font.optima, weight = FontWeight.Normal)
)

@Composable
fun TypingText(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle,
    typingSpeed: Long = 50L
) {
    var displayedText by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }

    LaunchedEffect(text) {
        displayedText = ""
        isTyping = true
        for (i in text.indices) {
            displayedText = text.substring(0, i + 1)
            delay(typingSpeed)
        }
        isTyping = false
    }

    Text(
        text = displayedText,
        modifier = modifier,
        style = style
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Gimena_MuseumAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Homepage(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Homepage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    
    // Animation states
    var museumVisible by remember { mutableStateOf(false) }
    var titleStart by remember { mutableStateOf(false) }
    var introStart by remember { mutableStateOf(false) }
    var buttonVisible by remember { mutableStateOf(false) }
    
    // Museum image animation - slide from top to bottom
    val museumOffsetY by animateFloatAsState(
        targetValue = if (museumVisible) 0f else -2000f,
        animationSpec = tween(
            durationMillis = 1200,
            easing = FastOutSlowInEasing
        ),
        label = "museum_slide"
    )
    
    val museumAlpha by animateFloatAsState(
        targetValue = if (museumVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 1200,
            easing = LinearOutSlowInEasing
        ),
        label = "museum_fade"
    )

    // Button fade-in animation
    val buttonAlpha by animateFloatAsState(
        targetValue = if (buttonVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
        label = "button_fade"
    )

    // Start animations in sequence
    LaunchedEffect(Unit) {
        // Start museum animation
        museumVisible = true
        delay(1200) // Wait for museum animation to complete
        
        // Start title typing animation
        titleStart = true
        val titleText = "Experience Art"
        val titleTypingDuration = titleText.length * 80L // 80ms per character
        delay(titleTypingDuration) // Wait for title to finish typing
        
        // Start introduction text typing animation
        introStart = true
        val introText = "We are thrilled to invite you to join us for\nan extraordinary event that will immerse\nyou in the world of art."
        val introTypingDuration = introText.length * 30L // 30ms per character
        delay(introTypingDuration) // Wait for intro text to finish typing
        
        // Show button after intro text animation completes
        buttonVisible = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        // Museum image with slide-down and fade-in animation
        Image(
            painter = painterResource(id = R.drawable.louvre),
            contentDescription = "Louvre Museum",
            modifier = Modifier
                .align(Alignment.Center)
                .size(500.dp)
                .graphicsLayer {
                    translationY = museumOffsetY
                    alpha = museumAlpha
                },
            contentScale = ContentScale.Fit
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Gallery Logo",
                modifier = Modifier
                    .size(140.dp)
                    .padding(top = 40.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Title with typing animation
            if (titleStart) {
                TypingText(
                    text = "Experience Art",
                    modifier = Modifier.padding(bottom = 16.dp),
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = playfairdisplayregular,
                        fontSize = 32.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    ),
                    typingSpeed = 80L
                )
            }

            // Introduction text with typing animation
            if (introStart) {
                TypingText(
                    text = "We are thrilled to invite you to join us for\nan extraordinary event that will immerse\nyou in the world of art.",
                    modifier = Modifier.padding(bottom = 40.dp),
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = optima,
                        fontSize = 16.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    ),
                    typingSpeed = 30L
                )
            }

            // Button appears only after intro text animation completes
            if (buttonVisible) {
                Button(
                    onClick = {
                        val intent = Intent(context, ExploreActivity::class.java)
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .alpha(buttonAlpha),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD4AF37)
                    ),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text(
                        text = "Explore Now",
                        fontFamily = optima,
                        fontSize = 18.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomepagePreview() {
    Gimena_MuseumAppTheme {
        Homepage()
    }
}

