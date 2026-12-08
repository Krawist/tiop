plugins {
    alias(libs.plugins.krawist.jvm.library)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.serialization.core)
    implementation(libs.javax.inject)

    testImplementation(libs.mockk)
}
