pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "My Finance"

include(":app")

// Os plugins do Android, o lint, o KSP e os testes têm classpaths independentes.
// Eleve apenas versões transitivas antigas, mantendo a variante Android/JRE do Guava.
gradle.beforeProject {
  val minimums = mapOf(
    "org.apache.commons:commons-lang3" to "3.18.0",
    "org.apache.httpcomponents:httpclient" to "4.5.14",
    "org.bitbucket.b_c:jose4j" to "0.9.6",
    "org.jdom:jdom2" to "2.0.6.1"
  )
  val secureDependencies = Action<Configuration> {
    resolutionStrategy.eachDependency {
      val version = requested.version ?: return@eachDependency
      val minimum = when {
        requested.group == "io.netty" && version.startsWith("4.1.") -> "4.1.142.Final"
        requested.group == "org.bouncycastle" && requested.name.endsWith("-jdk18on") -> "1.87"
        requested.group == "com.google.guava" && requested.name == "guava" ->
          if (version.endsWith("-android")) "33.8.0-android" else "33.8.0-jre"
        else -> minimums["${requested.group}:${requested.name}"] ?: return@eachDependency
      }
      val parts = version.split('.', '-')
      for ((i, part) in minimum.split('.', '-').withIndex()) {
        val target = part.toIntOrNull() ?: break
        val current = parts.getOrNull(i)?.toIntOrNull() ?: 0
        if (current > target) break
        if (current < target) {
          useVersion(minimum)
          because("Correções de segurança das dependências transitivas")
          break
        }
      }
    }
  }
  buildscript.configurations.configureEach(secureDependencies)
  configurations.configureEach(secureDependencies)
}
