package app.podkast.ui.component.model

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kit.theme.Space
import app.kit.ui.Bone
import app.kit.ui.Skeleton
import app.kit.ui.TextBone
import app.podkast.R

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PodcastGridSkeleton() {
    Skeleton(
        label = stringResource(R.string.common_loading),
        modifier = Modifier.fillMaxSize()
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(100.dp),
            contentPadding = PaddingValues(Space.S16),
            userScrollEnabled = false
        ) {
            items(18) {
                Column(Modifier.padding(Space.S8)) {
                    Bone(Modifier.size(96.dp), MaterialTheme.shapes.small)
                    Spacer(Modifier.height(Space.S8))
                    TextBone(MaterialTheme.typography.titleSmallEmphasized, Modifier.width(88.dp))
                    Spacer(Modifier.height(Space.S4))
                    TextBone(MaterialTheme.typography.labelMedium, Modifier.width(64.dp))
                }
            }
        }
    }
}
