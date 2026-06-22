plugins {
    alias(libs.plugins.convention.android.application.compose)
}

dependencies {
    implementation(projects.shared)

    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)
}