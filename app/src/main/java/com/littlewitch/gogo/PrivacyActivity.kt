package com.littlewitch.gogo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shown by Health Connect when you ask why Gogo wants your step count. */
class PrivacyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Column(
                Modifier.fillMaxSize().background(Color(0xFF2A1B3D)).verticalScroll(rememberScrollState()).padding(28.dp)
            ) {
                Text("Why Gogo reads your steps", color = Color(0xFFF2C46D), fontSize = 28.sp,
                    fontFamily = Cormorant, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Little Witch Gogo only reads your step count from Health Connect. When you walk, Gogo goes " +
                        "exploring and finds things; reading steps from Health Connect means steps taken while the " +
                        "app is closed still count, on the right day.\n\n" +
                        "Gogo reads no other health data. The step count stays on your phone: there is no server, " +
                        "no account and nothing is shared or sold. You can remove the permission at any time in " +
                        "Health Connect, and Gogo will go back to the phone's own step counter.",
                    color = Color.White, fontSize = 16.sp, lineHeight = 22.sp
                )
                Spacer(Modifier.height(20.dp))
                Text("Close", color = Color(0xFF2A1B3D), fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(Color(0xFFF2C46D)).clickable { finish() }.padding(horizontal = 20.dp, vertical = 10.dp))
            }
        }
    }
}
