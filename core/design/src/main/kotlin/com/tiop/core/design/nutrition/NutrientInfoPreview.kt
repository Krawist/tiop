package com.tiop.core.design.nutrition

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

// A modal sheet does not show in a preview: its content is previewed on the background of the sheet.
@Preview(heightDp = 760)
@Composable
private fun TiopNutrientInfoSheetPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            Box(Modifier.padding(TiopSpacing.space4)) {
                NutrientInfoContent(
                    figure = NutrientFigure(
                        name = "Protéines",
                        amount = 78.0,
                        unit = NutrientUnit.Gram,
                        zone = NutrientZone(min = 86.0, max = 158.0),
                        status = NutrientStatus.NotEnough,
                    ),
                    info = NutrientInfo(
                        period = "aujourd'hui",
                        zoneDetail = "Bon entre 86 et 158 g pour toi · il manque 8 g au minimum",
                        purpose = "Les protéines réparent et construisent tes muscles, surtout après la salle.",
                        need = "1,6 g par kilo les jours de sport : 115 g pour 72 kg.",
                        sources = listOf(
                            "Poisson braisé · 40 g",
                            "Œufs · 6 g l'un",
                            "Haricots · 15 g",
                            "Poulet · 30 g",
                        ),
                    ),
                    limit = false,
                )
            }
        }
    }
}
