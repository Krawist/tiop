plugins {
    alias(libs.plugins.krawist.android.library)
    alias(libs.plugins.krawist.android.hilt)
    alias(libs.plugins.krawist.android.room)
}

android {
    namespace = "com.tiop.core.data"

    // Fakes shared by the tests of the modules that use this one.
    testFixtures.enable = true
}

dependencies {
    api(projects.core.engine)
    implementation(projects.core.sources)
    api(libs.androidx.datastore.preferences)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.work.runtime)
    implementation(libs.play.services.location)
    // The meals sent to Samsung Health.
    implementation(libs.androidx.health.connect.client)
    implementation(libs.kotlinx.coroutines.core)
    ksp(libs.androidx.hilt.compiler)

    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.sqlite.bundled.jvm)
}
