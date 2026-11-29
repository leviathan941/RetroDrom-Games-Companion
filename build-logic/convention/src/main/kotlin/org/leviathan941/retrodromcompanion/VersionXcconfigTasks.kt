/*
 * Copyright 2026 Alexey Kuzin <amkuzink@gmail.com>
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.leviathan941.retrodromcompanion

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

/** Writes [AppVersion.xcconfig] to [xcconfig]. */
@DisableCachingByDefault(because = "Writes one small file into the source tree")
abstract class WriteVersionXcconfig : DefaultTask() {
    @get:Input
    abstract val text: Property<String>

    @get:OutputFile
    abstract val xcconfig: RegularFileProperty

    @TaskAction
    fun write() {
        xcconfig.get().asFile.writeText(text.get())
    }
}

/**
 * Fails if [xcconfig] differs from [AppVersion.xcconfig], or if [xcodeProject] sets a version
 * itself: a target setting, which Xcode's General tab writes, overrides the xcconfig.
 */
@DisableCachingByDefault(because = "Compares two small files")
abstract class CheckVersionXcconfig : DefaultTask() {
    @get:Input
    abstract val text: Property<String>

    // @InputFiles, unlike @InputFile, accepts a missing file, which the check then reports.
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val xcconfig: ConfigurableFileCollection

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val xcodeProject: RegularFileProperty

    @TaskAction
    fun check() {
        val file = xcconfig.singleFile
        check(file.isFile && file.readText() == text.get()) {
            "$file does not match AppVersion; run ./gradlew :app:ios:writeVersionXcconfig"
        }
        val overridden = VERSION_SETTING.find(xcodeProject.get().asFile.readText())
        check(overridden == null) {
            "${xcodeProject.get().asFile} sets ${overridden?.groupValues?.get(1)}; " +
                "remove it so the version comes from Version.xcconfig"
        }
    }

    private companion object {
        val VERSION_SETTING = Regex("""\b(MARKETING_VERSION|CURRENT_PROJECT_VERSION)\s*=""")
    }
}
