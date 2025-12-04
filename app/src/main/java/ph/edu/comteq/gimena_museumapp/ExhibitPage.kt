package ph.edu.comteq.gimena_museumapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import ph.edu.comteq.gimena_museumapp.ui.theme.Gimena_MuseumAppTheme
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.abs

class ExhibitActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var artworks by remember { mutableStateOf<List<Artwork>>(emptyList()) }

            LaunchedEffect(Unit) {
                artworks = loadArtworksFromJson()
            }

            Gimena_MuseumAppTheme {
                if (artworks.isNotEmpty()) {
                    ExhibitScreen(artworks = artworks)
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF2C2C2C))
                    }
                }
            }
        }
    }

    private suspend fun loadArtworksFromJson(): List<Artwork> = withContext(Dispatchers.IO) {
        try {
            val inputStream = assets.open("artworks.json")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val jsonText = reader.use { it.readText() }
            val jsonArray = JSONArray(jsonText)
            val artworksList = mutableListOf<Artwork>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                artworksList.add(
                    Artwork(
                        title = obj.getString("title"),
                        years = obj.getString("years"),
                        bornAt = obj.getString("born_at"),
                        comment = obj.getString("comment")
                    )
                )
            }
            artworksList
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}

data class Artwork(
    val title: String,
    val years: String,
    val bornAt: String,
    val comment: String
)

// Custom fonts
val PlayfairDisplay = FontFamily(
    Font(R.font.playfairdisplayregular, FontWeight.Normal)
)

val Optima = FontFamily(
    Font(R.font.optima, FontWeight.Normal)
)

@Composable
fun ExhibitScreen(artworks: List<Artwork>) {
    val pagerState = rememberPagerState(pageCount = { artworks.size })
    val currentPage = pagerState.currentPage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Artwork Images with Petal Layout and Horizontal Swiping
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val artwork = artworks[page]
                val imgRes = when (artwork.title) {
                    "Mona Lisa" -> R.drawable.mona_lisa
                    "Lady Ermine" -> R.drawable.lady_ermine
                    "Litta Madonna" -> R.drawable.litta_madonna
                    else -> R.drawable.mona_lisa
                }

                // Calculate offset for petal effect (no tilt, just scale and alpha)
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val scale = 1f - (abs(pageOffset) * 0.15f).coerceIn(0f, 0.15f)
                val alpha = 1f - (abs(pageOffset) * 0.6f).coerceIn(0f, 0.6f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        .zIndex(1f - abs(pageOffset))
                ) {
                    Image(
                        painter = painterResource(id = imgRes),
                        contentDescription = artwork.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            }
        }

        // Info Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF5F5F5))
                .padding(24.dp)
        ) {
            val currentArtwork = artworks[currentPage]
            
            // Title and Details
            Text(
                text = currentArtwork.title,
                fontFamily = PlayfairDisplay,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2C2C2C)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${currentArtwork.years} • ${currentArtwork.bornAt}",
                fontFamily = Optima,
                fontSize = 15.sp,
                color = Color(0xFF757575)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Description/Comment - Updates as artworks are swiped
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.quote),
                        contentDescription = "Quote",
                        modifier = Modifier
                            .size(24.dp)
                            .padding(end = 4.dp)
                    )

                    Text(
                        text = currentArtwork.comment,
                        fontFamily = Optima,
                        fontSize = 15.sp,
                        color = Color(0xFF424242),
                        lineHeight = 22.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ExhibitPagePreview() {
    ExhibitScreen(
        artworks = listOf(
            Artwork(
                title = "Lady Ermine",
                years = "c. 1489–91",
                bornAt = "Milan, Italy",
                comment = "It is a captivating image of exquisite elegance and reveals the artistic genius of Leonardo's incomparable creative mind."
            ),
            Artwork(
                title = "Mona Lisa",
                years = "c. 1503-19",
                bornAt = "Florence, Italy",
                comment = "The best known, the most visited, the most written about, the most sung about, the most parodied work of art in the world"
            )
        )
    )
}