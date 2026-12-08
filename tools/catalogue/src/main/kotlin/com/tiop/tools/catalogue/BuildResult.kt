package com.tiop.tools.catalogue

import com.tiop.core.sources.catalogue.Catalogue

/**
 * The catalogue built, with its report.
 *
 * @property catalogue The catalogue to ship in the app.
 * @property report What the build did.
 */
internal data class BuildResult(val catalogue: Catalogue, val report: BuildReport)
