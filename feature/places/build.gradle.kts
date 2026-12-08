plugins {
    alias(libs.plugins.krawist.android.feature)
}

android {
    namespace = "com.tiop.feature.places"
}

dependencies {
    implementation(projects.core.data)
    // The map of the places, on OpenStreetMap tiles.
    implementation(libs.maplibre.android.sdk)

    testImplementation(testFixtures(projects.core.data))
    testImplementation(libs.kotlinx.coroutines.test)
}
