plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ktlint) apply false
}

// Fails the build when something that must stay out of the repository is tracked.
val checkTrackedFiles by tasks.registering {
    group = "verification"
    description = "No build output, IDE state, packaged apps, keys or machine settings in git."
    val root = rootDir
    val listing =
        providers
            .exec {
                commandLine("git", "ls-files", "-z")
                workingDir = rootDir
            }.standardOutput.asText
    doLast {
        val forbiddenName =
            Regex(
                """(^|/)(\.gradle|\.idea|\.kotlin|\.cxx|\.externalNativeBuild|captures|artifacts)/|""" +
                    """^(app/)?build/|\.(apk|aab|jks|keystore|p12|pem|iml)$|(^|/)(\.env[^/]*|\.DS_Store)$|""" +
                    """(^|/)(local|keystore)\.properties$|(^|/)google-services\.json$""",
                RegexOption.IGNORE_CASE,
            )
        val apiKey = Regex("""AIza[0-9A-Za-z_-]{35}""")
        // A properties key is separated from its value by "=", ":" or white space.
        val machineSetting =
            Regex("""(?im)^\s*([\w.]*(password|proxyuser|proxyhost)|sdk\.dir|ndk\.dir|org\.gradle\.java\.home)(\s*[=:]|[ \t]+\S)""")
        val literalPassword = Regex("""(?i)password\s*=\s*"[^"$]+"""")
        val binary = Regex("""\.(jar|png|jpg|jpeg|webp|ttf)$""", RegexOption.IGNORE_CASE)
        val problems =
            listing.get().split('\u0000').filter { it.isNotEmpty() }.flatMap { path ->
                val file = root.resolve(path)
                buildList {
                    if (forbiddenName.containsMatchIn(path)) add("$path: must not be tracked")
                    if (file.isFile && !binary.containsMatchIn(path)) {
                        val text = file.readText()
                        if (apiKey.containsMatchIn(text)) add("$path: holds an API key")
                        if (path.endsWith(".properties") && machineSetting.containsMatchIn(text)) {
                            add("$path: holds a password or machine setting")
                        }
                        if (path.endsWith(".gradle.kts") && literalPassword.containsMatchIn(text)) {
                            add("$path: holds a password")
                        }
                    }
                }
            }
        if (problems.isNotEmpty()) throw GradleException(problems.joinToString("\n"))
    }
}

subprojects {
    tasks.matching { it.name == "check" }.configureEach { dependsOn(checkTrackedFiles) }
}
