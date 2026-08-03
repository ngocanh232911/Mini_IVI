package com.example.mini_ivi

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mini_ivi.theme.MiniIVITheme

class MainActivity : ComponentActivity() {
    private val TAG = "MainActivity_Lifecycle"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")
        enableEdgeToEdge()
        setContent {
            MiniIVITheme(darkTheme = true) { // Ép dùng Dark Theme cho giao diện xe hơi thêm ngầu
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
                    PremiumDashboardScreen(
                        onNavigateToMedia = {
                            startActivity(Intent(this, MediaActivity::class.java))
                        },
                        onNavigateToBluetooth = {
                            startActivity(Intent(this, BluetoothActivity::class.java))
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy called")
    }
}

@Composable
fun PremiumDashboardScreen(
    onNavigateToMedia: () -> Unit,
    onNavigateToBluetooth: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E1E2C), Color(0xFF121212))))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        Text(
            text = "MINI IVI SYSTEM",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            letterSpacing = 2.sp
        )
        Text(
            text = "Select a module to continue",
            color = Color.Gray,
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 48.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DashboardTile(
                modifier = Modifier.weight(1f),
                title = "Media",
                subtitle = "Now Playing",
                icon = Icons.Default.PlayArrow,
                gradientColors = listOf(Color(0xFFFF512F), Color(0xFFDD2476)),
                onClick = onNavigateToMedia
            )

            DashboardTile(
                modifier = Modifier.weight(1f),
                title = "Bluetooth",
                subtitle = "Not Connected",
                icon = Icons.Default.Bluetooth,
                gradientColors = listOf(Color(0xFF4776E6), Color(0xFF8E54E9)),
                onClick = onNavigateToBluetooth
            )
        }
    }
}

@Composable
fun DashboardTile(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .aspectRatio(1f) // Tile hình vuông
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(gradientColors))
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(48.dp)
            )
            
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
            }
        }
    }
}
