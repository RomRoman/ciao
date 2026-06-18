package com.roko.ciao.convention

import com.android.build.api.variant.impl.capitalizeFirstChar
import org.gradle.api.Project
import org.gradle.kotlin.dsl.support.uppercaseFirstChar
import org.jetbrains.kotlin.konan.util.DependencySource
import java.util.Locale

fun Project.pathToPackageName(): String {
    val relativePackageName = path
        .replace(':', '.')
        .lowercase()

    return "com.roko$relativePackageName"
}

fun Project.pathToResourcePrefix(): String = path
    .replace(':', '_')
    .lowercase()
    .drop(1) + "_"

fun Project.pathToFrameworkName(): String {
  val parts = path.split(":", "-", "_", " ")
    return parts.joinToString("") { part ->
        part.capitalizeFirstChar()
    } + "Kit"
}
 
 