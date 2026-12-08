package com.tiop.feature.settings.exclusions

import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Preparation

/**
 * A food the user keeps out, with all the variants they excluded with it.
 *
 * @property name The food, such as « Piment ».
 * @property preparation The only preparation excluded; `null` for every form.
 * @property exclusions Its variants, such as « Piment, frais, cru » and « Piment rouge, séché ».
 */
internal data class ExclusionGroup(val name: String, val preparation: Preparation?, val exclusions: List<Exclusion>)
