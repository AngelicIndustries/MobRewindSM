tasks.withType<JavaExec>().configureEach {
    // ChunkAPI (required by EndlessIDs) asks for /fml confirm on existing worlds, which the server console can't answer
    jvmArgs("-Dfml.queryResult=confirm")
    // MB1_LINKAGE_CHECK=1 loads every converted class at startup and logs the ones that don't link
    if (System.getenv("MB1_LINKAGE_CHECK") != null) jvmArgs("-Dmobbackportone.linkageCheck=true")

    if (name.startsWith("runServer")) {
        doFirst("stripClientOnlyMods") {
            // Declared inside the action so the configuration cache can serialize it
            val clientOnlyModIds = listOf("angelica", "ModularUI2")
            classpath = classpath.filter { file ->
                clientOnlyModIds.none { file.name.contains(it, ignoreCase = true) }
            }
        }
    }
}

// Applied scripts get no typed accessors
val sourceSets = extensions.getByType<SourceSetContainer>()

// The pinned Skarrier Mobs release from dependencies.gradle, as constants for the mod
val generateSourceArtifact = tasks.register("generateSourceArtifact") {
    inputs.properties((project.extra["skarrierMobs"] as Map<*, *>).entries.associate { it.key.toString() to it.value.toString() })
    outputs.dir(layout.buildDirectory.dir("generated/sources/sourceArtifact/java"))
    doLast {
        val values = inputs.properties
        val fileId = values.getValue("curseForgeFileId").toString().toInt()
        val version = values.getValue("version")
        val minecraftVersion = values.getValue("minecraftVersion")
        val dir = outputs.files.singleFile.resolve("industries/angelic/mobbackportone/source")
        dir.mkdirs()
        dir.resolve("SourceArtifact.java").writeText(
            """
            |package industries.angelic.mobbackportone.source;
            |
            |/** Generated from skarrierMobs in dependencies.gradle. */
            |public final class SourceArtifact {
            |
            |    public static final String VERSION = "$version";
            |    public static final String MINECRAFT_VERSION = "$minecraftVersion";
            |    public static final int CURSEFORGE_FILE_ID = $fileId;
            |    public static final String SHA256 = "${values.getValue("sha256")}";
            |    public static final String FILE_NAME = "skarrier_mobs-$version-forge-$minecraftVersion.jar";
            |    public static final String DOWNLOAD_BASE_URL = "https://mediafilez.forgecdn.net/files/${fileId / 1000}/${fileId % 1000}";
            |
            |    private SourceArtifact() {}
            |}
            |""".trimMargin(),
        )
    }
}
sourceSets.named("main") { java.srcDir(generateSourceArtifact) }

// The converter turns the downloaded jar into the cache jar. It needs ASM 9 and JvmDowngrader, which must not meet
// FML's ASM 5 or the shadow relocation (that would rewrite JvmDowngrader's stub names), so it ships as nested jars
// under META-INF/mobbackportone/converter and runs in its own classloader.
// Declared here as well because this script runs before dependencies.gradle
val converterLibs = configurations.maybeCreate("converterLibs")
val converterTestApi = configurations.maybeCreate("converterTestApi")
val converter = sourceSets.create("converter") {
    compileClasspath += converterLibs
}
tasks.named<JavaCompile>("compileConverterJava") {
    // Runs on the game's Java, which can be 8
    options.release.set(8)
    options.compilerArgs.add("-Xlint:-options")
}
val converterJar = tasks.register<Jar>("converterJar") {
    archiveFileName.set("mobbackportone-converter.jar")
    destinationDirectory.set(layout.buildDirectory.dir("converter"))
    from(converter.output)
}
val converterIndex = tasks.register("converterIndex") {
    inputs.files(converterJar, converterLibs)
    outputs.file(layout.buildDirectory.file("converter/index/index.txt"))
    doLast {
        outputs.files.singleFile.writeText(inputs.files.files.joinToString("\n", postfix = "\n") { it.name })
    }
}
// The bridge index tells the converter what the bridge classes provide. It's read from their annotations and members,
// plus Salamander's GeckoLib classes, which converted code can call directly.
val bridgeIndexDir = layout.buildDirectory.dir("generated/bridgeIndex")
val bridgeIndex = tasks.register<JavaExec>("bridgeIndex") {
    description = "Indexes the bridge classes for the converter."
    val mainOutput = sourceSets.getByName("main").output.classesDirs
    val salamander = configurations.getByName("runtimeClasspath").filter { it.name.contains("salamander", ignoreCase = true) }
    val aliases = layout.projectDirectory.file("src/main/bridge/type-aliases.txt")
    val hierarchy = layout.projectDirectory.file("src/main/bridge/hierarchy-1.20.1.txt")
    val output = layout.buildDirectory.file("generated/bridgeIndex/META-INF/mobbackportone/bridge-index.txt")
    dependsOn("compileJava")
    inputs.files(mainOutput, salamander, aliases, hierarchy)
    outputs.file(output)
    classpath = converter.output + converterLibs
    mainClass.set("industries.angelic.mobbackportone.converter.BridgeIndexer")
    argumentProviders.add(
        CommandLineArgumentProvider {
            listOf(output.get().asFile.absolutePath, aliases.asFile.absolutePath, hierarchy.asFile.absolutePath) +
                mainOutput.files.map { it.absolutePath } + salamander.files.map { it.absolutePath }
        },
    )
}
tasks.named<ProcessResources>("processResources") {
    into("META-INF/mobbackportone/converter") {
        from(converterJar)
        from(converterLibs)
        from(converterIndex)
    }
    dependsOn(bridgeIndex)
    from(bridgeIndexDir)
}

// Converter tests run on the real jar when one is around: -PskarrierJar=<path>, skarrierJar=<path> in local.properties,
// or a copy a dev run downloaded. Without one (CI) they're skipped.
val converterTest = sourceSets.create("converterTest") {
    compileClasspath += converter.output + converterLibs
    runtimeClasspath += converter.output + converterLibs
}
dependencies { "converterTestImplementation"("junit:junit:4.13.2") }
val testConverter = tasks.register<Test>("testConverter") {
    description = "Converts the real Skarrier Mobs jar and checks the result."
    group = "verification"
    testClassesDirs = converterTest.output.classesDirs
    classpath = converterTest.runtimeClasspath
    val skarrier = project.extra["skarrierMobs"] as Map<*, *>
    val jarName = "skarrier_mobs-${skarrier["version"]}-forge-${skarrier["minecraftVersion"]}.jar"
    val localProperties = project.extra["localProperties"] as java.util.Properties
    val skarrierJar = (project.findProperty("skarrierJar") ?: localProperties.getProperty("skarrierJar"))
        ?.let { project.file(it) }
        ?: listOf("run/client", "run/server")
            .flatMap { listOf("$it/mobbackportone/source", "$it/mods/1.7.10") }
            .map { project.file("$it/$jarName") }
            .firstOrNull { it.isFile }
    systemProperty("mobbackportone.skarrierJar", skarrierJar?.absolutePath ?: "")
    if (skarrierJar != null) inputs.file(skarrierJar)
    inputs.files(converterTestApi)
    dependsOn(bridgeIndex)
    val indexFile = bridgeIndexDir.get().file("META-INF/mobbackportone/bridge-index.txt").asFile.absolutePath
    inputs.file(indexFile)
    systemProperty("mobbackportone.bridgeIndex", indexFile)
    val report = layout.buildDirectory.file("converter/coverage.txt")
    outputs.file(report)
    systemProperty("mobbackportone.coverageReport", report.get().asFile.absolutePath)
    val apiPath = converterTestApi.asPath
    jvmArgumentProviders.add(CommandLineArgumentProvider { listOf("-Dmobbackportone.jvmdgApi=$apiPath") })
}
tasks.named("check") { dependsOn(testConverter) }
