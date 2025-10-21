package ph.edu.comteq.gimena_museumapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader

class ExhibitActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var artwork by remember { mutableStateOf<Artwork?>(null) }

            LaunchedEffect(Unit) {
                artwork = loadFirstArtworkFromJson()
            }

            artwork?.let {
                ExhibitScreen(
                    title = it.title,
                    years = it.years,
                    bornAt = it.bornAt,
                    comment = it.comment
                )
            } ?: Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF2C2C2C))
            }
        }
    }

    private suspend fun loadFirstArtworkFromJson(): Artwork? = withContext(Dispatchers.IO) {
        try {
            val inputStream = assets.open("artworks.json")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val jsonText = reader.use { it.readText() }
            val jsonArray = JSONArray(jsonText)

            if (jsonArray.length() > 0) {
                val obj = jsonArray.getJSONObject(0)
                Artwork(
                    title = obj.getString("title"),
                    years = obj.getString("years"),
                    bornAt = obj.getString("born_at"),
                    comment = obj.getString("comment")
                )
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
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
fun ExhibitScreen(title: String, years: String, bornAt: String, comment: String) {
    val imgRes = when (title) {
        "Mona Lisa" -> R.drawable.mona_lisa
        "Lady Ermine" -> R.drawable.lady_ermine
        "Litta Madonna" -> R.drawable.litta_madonna
        else -> R.drawable.mona_lisa
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Artwork Image
        Image(
            painter = painterResource(id = imgRes),
            contentDescription = title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(24.dp)
        )

        // Info Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF5F5F5))
                .padding(24.dp)
        ) {
            // Title and Details
            Text(
                text = title,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2C2C2C)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$years • $bornAt",
                fontSize = 15.sp,
                color = Color(0xFF757575)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Description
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
                    Icon(
                        painter = painterResource(id = R.drawable.quote),
                        contentDescription = "Quote",
                        tint = Color(0xFFBDBDBD),
                        modifier = Modifier
                            .size(24.dp)
                            .padding(end = 4.dp)
                    )

                    Text(
                        text = comment,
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
        title = "Lady Ermine",
        years = "c. 1489–91",
        bornAt = "Milan, Italy",
        comment = "It is a captivating image of exquisite elegance and reveals the artistic genius of Leonardo's incomparable creative mind."
    )
}