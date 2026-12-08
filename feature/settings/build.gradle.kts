plugins {
    alias(libs.plugins.krawist.android.feature)
}

android {
    namespace = "com.tiop.feature.settings"
}

dependencies {
    implementation(projects.core.ai)
    implementation(projects.core.data)
    implementation(libs.androidx.health.connect.client)

    testImplementation(testFixtures(projects.core.ai))
    testImplementation(testFixtures(projects.core.data))
}
