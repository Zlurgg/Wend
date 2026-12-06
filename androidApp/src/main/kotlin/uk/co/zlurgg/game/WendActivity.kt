package uk.co.zlurgg.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import uk.co.zlurgg.WendApplication

class WendActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as WendApplication
        // S136b — `adb shell am start -n uk.co.zlurgg/.game.WendActivity --es arm default-v11`.
        // Absent is the unnamed launch, which plays the default.
        app.selectLaunchArm(intent.getStringExtra(EXTRA_ARM))
        setContent {
            val engineState by app.engineLoadState.collectAsState()
            GameScreen(
                engineLoadState = engineState,
                session = app.gameSession,
            )
        }
    }

    companion object {
        const val EXTRA_ARM = "arm"
    }
}
