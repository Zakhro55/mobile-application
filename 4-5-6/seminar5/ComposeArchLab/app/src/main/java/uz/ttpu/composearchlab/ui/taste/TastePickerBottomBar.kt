package uz.ttpu.composearchlab.ui.taste

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun TastePickerBottomBar(
    likedCount: Int,
    required: Int,
    canContinue: Boolean,
    onContinueClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { (likedCount.toFloat() / required).coerceAtMost(1f) }
                )
                Text("$likedCount")
            }
            Text("Pick $required artists you like", modifier = Modifier.weight(1f))
            TextButton(onClick = onSkipClick) { Text("Later") }
            Button(onClick = onContinueClick, enabled = canContinue) { Text("Continue") }
        }
    }
}

@Preview
@Composable
fun BottomBarZeroPreview() {
    TastePickerBottomBar(0, REQUIRED_LIKES, canContinue = false, onContinueClick = {}, onSkipClick = {})
}

@Preview
@Composable
fun BottomBarTwoPreview() {
    TastePickerBottomBar(2, REQUIRED_LIKES, canContinue = false, onContinueClick = {}, onSkipClick = {})
}

@Preview
@Composable
fun BottomBarThreePreview() {
    TastePickerBottomBar(3, REQUIRED_LIKES, canContinue = true, onContinueClick = {}, onSkipClick = {})
}
