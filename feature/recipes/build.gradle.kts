plugins {
    alias(libs.plugins.krawist.android.feature)
}

android {
    namespace = "com.tiop.feature.recipes"
}

dependencies {
    implementation(projects.core.data)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.work.runtime)
    ksp(libs.androidx.hilt.compiler)

    testImplementation(testFixtures(projects.core.data))
    testImplementation(libs.kotlinx.coroutines.test)
}
