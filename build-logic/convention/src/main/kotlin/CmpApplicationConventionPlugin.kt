import com.roko.ciao.convention.configureAndroidLibraryTarget
import com.roko.ciao.convention.configureIosTargets
import com.roko.ciao.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class CmpApplicationConventionPlugin: Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.roko.convention.android.application.compose")
                apply("org.jetbrains.kotlin.multiplatform")
                apply("org.jetbrains.compose")
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            configureAndroidLibraryTarget()
            configureIosTargets()

            dependencies {
                add(
                    "debugImplementation",
                    libs.findLibrary("androidx-compose-ui-tooling").get()
                )
            }
        }
    }

}