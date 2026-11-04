tasks.withType<JavaExec>().configureEach {
    // ChunkAPI (required by EndlessIDs) asks for /fml confirm on existing worlds, which the server console can't answer
    jvmArgs("-Dfml.queryResult=confirm")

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
