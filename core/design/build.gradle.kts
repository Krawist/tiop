plugins {
    alias(libs.plugins.krawist.android.library)
    alias(libs.plugins.krawist.android.compose)
}

android {
    namespace = "com.tiop.core.design"
}

dependencies {
    // Glass surfaces and backdrop of the kit, used by every screen.
    api("io.github.krawist:design")
    // Moods, nutrient statuses and the display style, which the theme colours.
    api(projects.core.engine)
    // Photos of the dishes, loaded from their URL.
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
