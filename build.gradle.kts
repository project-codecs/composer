import net.fabricmc.loom.task.AbstractRunTask
import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    id("com.modrinth.minotaur") version "2+"
    id("me.modmuss50.mod-publish-plugin")
    id("net.fabricmc.fabric-loom-remap")
    id("org.moddedmc.wiki.toolkit")
    id("maven-publish")
    id("java")
}

fun prop(key: String): String? = sc.properties.getOrNull<String>(key)

val buildNum = providers.environmentVariable("GITHUB_RUN_NUMBER")
    .filter { it.isNotBlank() }
    .map { "build.$it" }
    .orElse("local")
    .get()

group = prop("mod.group")!!
version = "${prop("mod.version")}+mc${sc.current.version}"
base.archivesName = prop("mod.archives_base_name")

val requiredJava = when {
    sc.current.parsed >= "26" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.6" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

fun env(key: String): String = providers.environmentVariable(key).orElse("").get()
fun present(key: String): Boolean = providers.environmentVariable(key).isPresent

repositories {
    fun strictMaven(url: String, alias: String, mavenGroup: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { includeGroup(mavenGroup) }
    }

    strictMaven("https://www.cursemaven.com", "CurseForge", "curse.maven")
    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
    maven("https://maven.ladysnake.org/releases") { name = "Ladysnake" }
    maven("https://maven.terraformersmc.com/") { name = "Terraformers" }
    maven("https://maven.nucleoid.xyz/") { name = "Nucleoid" }
    maven("https://repo.codemc.io/repository/relativitymc/") { name = "RelativityMc" }
    maven("https://maven.sinytra.org") { name = "Sinytra" }
    maven("https://maven.zn0n.cc/releases") { name = "zn0n3 Maven" }

    mavenCentral()
}

dependencies {
    val yarn = if (sc.current.parsed <= "1.21.11") "net.fabricmc:yarn" else "org.relativitymc:modern-yarn"
    minecraft("com.mojang:minecraft:${sc.current.version}")
    mappings("$yarn:${prop("deps.yarn")}:v2")
    modImplementation("net.fabricmc:fabric-loader:${prop("deps.fabric_loader")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fapi")}")

    testImplementation(platform("org.junit:junit-bom:${prop("deps.junit")}"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("net.fabricmc:fabric-loader-junit:${prop("deps.fabric_loader")}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation("com.codex:ambarella:${prop("deps.ambarella")}")
    include("com.codex:ambarella:${prop("deps.ambarella")}")

    if (sc.constants["dev"] == true) {
        if (sc.current.version == "1.21.11") {
            modRuntimeOnly("org.sinytra:wiki-exporter-fabric:${prop("r.deps.wiki_exporter")}")
        }
        modLocalRuntime("com.terraformersmc:modmenu:${prop("r.deps.mod_menu")}")
    }
}

wiki {
    docs.create("composer") {
        root = rootProject.file("docs/")
    }
    wikiAccessToken = env("WIKI_PUBLISH_KEY")
}

loom {
    accessWidenerPath = sc.process(
        rootProject.file("src/main/resources/composer.accesswidener"),
        "build/processer.accesswidener"
    )

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1")
    }

    runConfigs.all {
        generateRunConfig = true
        runDirectory = rootProject.file("run")
    }

    if (sc.current.parsed >= "26") {
        useIntermediateMappings = true
        intermediaryUrl = $$"https://repo.codemc.io/repository/relativitymc/org/relativitymc/intermediary/%1$s/intermediary-%1$s-v2.jar"
    }
}

fabricApi {
    configureDataGeneration {
        client = true
    }

    if (sc.current.version == "1.21.4") {
        configureTests {
            createSourceSet = true
            modId = "composer-test"
            enableGameTests = true
            enableClientGameTests = false
            eula = true
        }
    }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
}

val canPublish = present("CLOUDSMITH_USERNAME") && present("CLOUDSMITH_API_KEY")
tasks {
    processResources {
        val props = mapOf(
            "id" to prop("mod.id"),
            "name" to prop("mod.name"),
            "version" to prop("mod.version"),
            "minecraft" to prop("mod.mc_dep"),
            "loader" to prop("deps.fabric_loader"),
            "fapi" to prop("deps.fapi")
        )
        inputs.properties(props)
        filesMatching("fabric.mod.json") { expand(props) }

        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        inputs.property("mixinJava", mixinJava)
        filesMatching("*.mixins.json") { filter { line -> line.replace($$"${java}", mixinJava) } }
    }

    register<Delete>("cleanArtifacts") {
        description = "Cleans the /artifacts directory."
        delete(rootProject.file("artifacts"))
    }

    register<Copy>("buildAndCollect") {
        description = "Builds all subprojects and copies their libs to main /build"
        group = "build"
        from(remapJar.flatMap { it.archiveFile }, remapSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.dir("libs/${prop("mod.version")}"))
        dependsOn("build")
    }

    register<Copy>("collectArtifacts") {
        description = "Copies all mod jar files to /artifacts."
        group = "build"
        dependsOn("buildAndCollect")
        from(remapJar.flatMap { it.archiveFile })
        into(rootProject.file("artifacts"))
    }

    val toolchains = project.extensions.getByType<JavaToolchainService>()
    withType<AbstractRunTask>().configureEach {
        javaLauncher = toolchains.launcherFor {
            languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion.toInt())
        }
    }

    withType<Test>().configureEach {
        javaLauncher = toolchains.launcherFor {
            languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion.toInt())
        }

        useJUnitPlatform()
        workingDir = layout.buildDirectory.dir("junit").get().asFile
        doFirst { workingDir.mkdirs() }

        testLogging {
            events("passed", "skipped", "failed")
            exceptionFormat = TestExceptionFormat.FULL
        }
    }

    withType<PublishToMavenRepository>().configureEach {
        onlyIf {
            if (!canPublish) {
                logger.lifecycle(
                    """
                    Running a Cloudsmith dry run for ${project.path} because credentials are missing.
                    Would publish ${prop("mod.group")}:${prop("mod.archives_base_name")}:${project.version} to Cloudsmith.
                    Minecraft: ${prop("mod.mc_dep")}
                    Fabric Loader: ${prop("deps.fabric_loader")}
                    Fabric API: ${prop("deps.fapi")}
                    """.trimIndent()
                )
            }
            canPublish
        }
    }

    val archiveBase = "${prop("mod.archives_base_name")}-${prop("mod.version")}+$buildNum-mc${sc.current.version}"
    remapJar {
        archiveFileName.set("$archiveBase.jar")
    }
    remapSourcesJar {
        archiveFileName.set("$archiveBase-sources.jar")
    }
}

val changelogText = rootProject.file("CHANGELOG.md").readText()
val regex = Regex("""## \[\d+(?:\.\d+)*\] - \d{4}-\d{2}-\d{2}[\s\S]*?(?=\n## \[|$)""")
val latestChange = regex.find(changelogText)?.value ?: "No changelog available"

publishMods {
    file = tasks.remapJar.flatMap { it.archiveFile }
    displayName = "${prop("mod.version")} for ${sc.current}"
    version = "${prop("mod.version")}-$buildNum+mc${sc.current.version}"
    changelog = latestChange
    type = when (val release = prop("mod.release")!!.lowercase()) {
        "stable" -> STABLE
        "beta" -> BETA
        "alpha" -> ALPHA
        else -> error("Invalid mod.release: $release")
    }
    modLoaders.add("fabric")
    dryRun = !present("MODRINTH_TOKEN")

    modrinth {
        projectId = prop("publish.modrinth")
        accessToken = env("MODRINTH_TOKEN")
        minecraftVersions.addAll(sc.properties.rawOrNull("mod", "mc_targets")?.asList().orEmpty().map { it.toString() })

        requires {
            slug = "fabric-api"
            version = prop("deps.fapi")
        }

        optional {
            slug = "modmenu"
            version = prop("r.deps.mod_menu")
        }
    }
}

modrinth {
    syncBodyFrom = rootProject.file("README.md").readText()
    token = env("MODRINTH_TOKEN")
    projectId = prop("publish.modrinth")
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            groupId = prop("mod.group")
            artifactId = prop("mod.archives_base_name")
            version = project.version.toString()
        }
    }

    repositories {
        maven("https://maven.zn0n.cc/releases") {
            name = "zn0n3"

            credentials {
                username = env("REPOSILITE_UNAME")
                password = env("REPOSILITE_SECRET")
            }

            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }
}
