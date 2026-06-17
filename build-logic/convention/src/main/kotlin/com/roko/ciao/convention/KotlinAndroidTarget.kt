package com.roko.ciao.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

internal fun Project.configureAndroidLibraryTarget() {
    dependencies {
        add(
            "coreLibraryDesugaring",
            libs.findLibrary("android-desugarJdkLibs").get()
        )
    }
}