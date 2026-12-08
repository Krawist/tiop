plugins {
    alias(libs.plugins.krawist.android.feature)
}

android {
    namespace = "com.tiop.feature.nutrition"
}

dependencies {
    implementation(projects.core.data)

    testImplementation(testFixtures(projects.core.data))
    testImplementation(libs.kotlinx.coroutines.test)
}
