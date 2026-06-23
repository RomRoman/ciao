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
                apply("com.android.kotlin.multiplatform.library")
                apply("org.jetbrains.kotlin.multiplatform")
                apply("org.jetbrains.compose")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("org.jetbrains.kotlin.plugin.serialization")
            }

            configureAndroidLibraryTarget()
            configureIosTargets()

            dependencies {
                add(
                    "androidMainImplementation",
                    libs.findLibrary("androidx-compose-ui-tooling").get()
                )
            }
        }
    }

}