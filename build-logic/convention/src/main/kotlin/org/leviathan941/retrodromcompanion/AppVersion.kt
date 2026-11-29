/*
 * Copyright 2024 Alexey Kuzin <amkuzink@gmail.com>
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

class AppVersion {
    init {
        require(MAJOR in 1..MAX_MAJOR) { "MAJOR must be in 1..$MAX_MAJOR, is $MAJOR" }
        require(MINOR in 0..MAX_PART) { "MINOR must be in 0..$MAX_PART, is $MINOR" }
        require(PATCH in 0..MAX_PART) { "PATCH must be in 0..$MAX_PART, is $PATCH" }
        require(BUILD in 0..MAX_PART) { "BUILD must be in 0..$MAX_PART, is $BUILD" }
    }

    // Two decimal digits per part below MAJOR: 1.12.0 build 0 is 1120000.
    val code: Int = MAJOR * 1_000_000 + MINOR * 10_000 + PATCH * 100 + BUILD

    val name = "$MAJOR.$MINOR.$PATCH"

    // The contents of iosApp/Configuration/Version.xcconfig, which Config.xcconfig includes.
    val xcconfig: String = """
        |// Generated from build-logic's AppVersion by ./gradlew :app:ios:writeVersionXcconfig. Do not edit.
        |MARKETING_VERSION = $name
        |CURRENT_PROJECT_VERSION = $code
        |
    """.trimMargin()

    companion object {
        const val MAJOR = 1
        const val MINOR = 12
        const val PATCH = 0

        // Bump only to upload another build of the same version; reset to 0 on a version bump.
        const val BUILD = 0

        private const val MAX_PART = 99

        // Keeps the code below Google Play's limit of 2100000000.
        private const val MAX_MAJOR = 2099
    }
}
