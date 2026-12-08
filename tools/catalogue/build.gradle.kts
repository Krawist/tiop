plugins {
    alias(libs.plugins.krawist.jvm.library)
    alias(libs.plugins.kotlin.serialization)
    application
}

application {
    mainClass = "com.tiop.tools.catalogue.MainKt"
}

// Run from the repository, so the tool finds the food table and writes into the app's assets.
tasks.named<JavaExec>("run") {
    workingDir = rootDir
}

dependencies {
    implementation(projects.core.engine)
    implementation(projects.core.sources)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
}
