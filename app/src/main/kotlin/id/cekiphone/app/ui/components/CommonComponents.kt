package id.cekiphone.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.cekiphone.app.data.VerdictType
import id.cekiphone.app.ui.theme.AppTheme

@Composable
fun verdictPalette(verdict: VerdictType): Triple<Color, Color, ImageVector> {
  val semantic = AppTheme.semantic
  return when (verdict) {
    VerdictType.BUY -> Triple(semantic.safe, semantic.safeContainer, Icons.Rounded.CheckCircle)
    VerdictType.NEGOTIATE -> Triple(semantic.warning, semantic.warningContainer, Icons.Rounded.WarningAmber)
    VerdictType.DONT_BUY -> Triple(semantic.danger, semantic.dangerContainer, Icons.Rounded.Block)
    VerdictType.INCOMPLETE -> Triple(semantic.neutral, semantic.neutralContainer, Icons.Rounded.HourglassTop)
  }
}

@Composable
fun VerdictBadge(
  verdict: VerdictType,
  modifier: Modifier = Modifier,
) {
  val (fg, bg, icon) = verdictPalette(verdict)
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(999.dp))
      .background(bg)
      .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = fg,
      modifier = Modifier.size(15.dp),
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = verdict.title,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = fg,
    )
  }
}

@Composable
fun PillTag(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(999.dp))
      .background(containerColor)
      .padding(horizontal = 8.dp, vertical = 3.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      fontWeight = FontWeight.SemiBold,
    )
  }
}
