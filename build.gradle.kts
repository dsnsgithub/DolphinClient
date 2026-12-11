import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import kotlin.io.path.*

plugins {
	java
	`maven-publish`
	id("io.freefair.lombok") version "9.2.0"
	id("me.modmuss50.mod-publish-plugin") version "2.0.0"
	id("com.gradleup.shadow") version "9.3.1"
	id("dev.yumi.gradle.licenser") version "2.0.+"
	id("net.fabricmc.fabric-loom-remap") version "1.17.+"
	id("ploceus") version "1.17.+"
}

val minecraftVersion = "1.8.9"
val featherBuild = "1"
val lwjglVersion = "3.4.2"
val legacyLwjgl3Release = "CddhCwpB" // Legacy LWJGL3 1.4.3
val osl = "0.20.3"
base.archivesName = "DolphinClient"
group = project.property("maven_group")!!
version = "${project.property("version")}+$minecraftVersion"

repositories {
	maven("https://maven.terraformersmc.com/releases")
	maven("https://maven.fabricmc.net")
	maven("https://maven.quiltmc.org/repository/release")
	maven("https://maven.parchmentmc.org")
	maven("https://libraries.minecraft.net/")
	exclusiveContent {
		forRepository {
			maven("https://api.modrinth.com/maven")
		}
		filter {
			includeGroup("maven.modrinth")
		}
	}
	mavenLocal()
	mavenCentral()
	maven("https://central.sonatype.com/repository/maven-snapshots")
	exclusiveContent {
		forRepository { mavenCentral() }
		filter { includeGroup("org.lwjgl") }
	}
}

loom {
	accessWidenerPath.set(file("src/main/resources/dolphinclient.classtweaker"))

	mods {
		create("dolphinclient") {
			sourceSet("main")
		}
		create("dolphinclient-test") {
			sourceSet("test")
		}
	}
	uncompressNestedJars = true
}

ploceus {
	setIntermediaryGeneration(2)
}

val legacyLwjgl3 = "maven.modrinth:lpiIRiAZ:$legacyLwjgl3Release"
val legacyLwjgl3Distribution = configurations.create("legacyLwjgl3Distribution") {
	isTransitive = false
}
val unpackLegacyLwjgl3Api = tasks.register<Sync>("unpackLegacyLwjgl3Api") {
	from({ zipTree(legacyLwjgl3Distribution.singleFile) }) {
		include("META-INF/jars/api-1.4.3.jar")
	}
	into(layout.buildDirectory.dir("dev-lwjgl"))
}

val os = System.getProperty("os.name").lowercase()
val arch = System.getProperty("os.arch")
val lwjglNativePlatform = when {
	os.startsWith("windows") -> "windows"
	os.startsWith("mac") -> "macos"
	os.startsWith("linux") -> "linux"
	else -> null
}
val lwjglNativeClassifier = lwjglNativePlatform?.let {
	"natives-$it" + if (arch == "aarch64" || arch == "arm64") "-arm64" else ""
}

val bundledLibraries = configurations.create("bundledLibraries") {
	isTransitive = false
}

val discordRuntime = tasks.register<ShadowJar>("discordRuntime") {
	archiveBaseName.set("dolphin-discord-runtime")
	archiveVersion.set("")
	destinationDirectory.set(layout.buildDirectory.dir("nested"))
	from("gradle/discord-runtime.mod.json") {
		rename { "fabric.mod.json" }
	}
	entryCompression = ZipEntryCompression.STORED
	configurations = listOf(bundledLibraries)
	mergeServiceFiles()
	relocate("com.jagrosh", "io.github.dolphinclient.shadow.jagrosh")
}

dependencies {
	minecraft("com.mojang:minecraft:$minecraftVersion")
	mappings(ploceus.featherMappings(featherBuild))

	modImplementation("net.fabricmc:fabric-loader:${project.property("fabric_loader")}")

	ploceus.dependOsl(osl)

	modImplementation("com.terraformersmc:modmenu:0.4.0+mc1.8.9")

	compileOnly("org.jetbrains:annotations:24.0.0")
	compileOnly("it.unimi.dsi:fastutil:8.5.9")
	compileOnly("org.slf4j:slf4j-api:2.0.1")

	implementation("io.github.cdagaming:DiscordIPC:0.11.3") { isTransitive = false }
	add(bundledLibraries.name, "io.github.cdagaming:DiscordIPC:0.11.3")
	for (module in listOf("junixsocket-common", "junixsocket-native-common")) {
		implementation("com.kohlschutter.junixsocket:$module:2.10.1")
		add(bundledLibraries.name, "com.kohlschutter.junixsocket:$module:2.10.1")
	}

	testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
	testImplementation("com.google.code.gson:gson:2.10")
	testRuntimeOnly("org.slf4j:slf4j-api:2.0.1")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")

	modImplementation(legacyLwjgl3)
	add(legacyLwjgl3Distribution.name, legacyLwjgl3)
	// Loom strips nested libraries from remapped mods on the development classpath.
	val legacyTextInputApi = files(unpackLegacyLwjgl3Api.map { it.destinationDir.resolve("META-INF/jars/api-1.4.3.jar") })
	compileOnly(legacyTextInputApi)
	runtimeOnly(legacyTextInputApi)
	runtimeOnly("org.kamranzafar:jtar:2.3")
	runtimeOnly("org.tukaani:xz:1.10")
	for (module in listOf("lwjgl", "lwjgl-glfw", "lwjgl-openal", "lwjgl-opengl", "lwjgl-sdl")) {
		implementation("org.lwjgl:$module:$lwjglVersion")
		lwjglNativeClassifier?.let { runtimeOnly("org.lwjgl:$module:$lwjglVersion:$it") }
	}

	include(implementation("com.mojang:brigadier:1.0.18")!!)
}

configurations.configureEach {
	exclude("org.lwjgl.lwjgl")
	resolutionStrategy {
		dependencySubstitution {
			substitute(module("io.netty:netty-all:4.0.23.Final")).using(module("io.netty:netty-all:4.0.56.Final"))
		}
		force("io.netty:netty-all:4.0.56.Final")
	}
}

tasks.processResources {
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.runClient {
	classpath(sourceSets.getByName("test").runtimeClasspath)
	jvmArgs("-XX:+AllowEnhancedClassRedefinition", "-XX:+IgnoreUnrecognizedVMOptions")
	environment("LEGACY_LWJGL3_USE_SDL", "true")
}

tasks.withType(JavaCompile::class).configureEach {
	options.encoding = "UTF-8"

	if (JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_18)) {
		options.release = 17
	}
}

java {
	sourceCompatibility = JavaVersion.VERSION_17
	targetCompatibility = JavaVersion.VERSION_17
	withSourcesJar()
}

tasks.test {
	useJUnitPlatform()
}

tasks.withType<AbstractArchiveTask>().configureEach {
	isPreserveFileTimestamps = false
	isReproducibleFileOrder = true
}

tasks.shadowJar {
	archiveClassifier.set("shadow-dev")
	configurations = emptyList()
	relocate("com.jagrosh", "io.github.dolphinclient.shadow.jagrosh")
	from("LICENSE")
}

tasks.remapJar {
	inputFile.set(tasks.shadowJar.flatMap { it.archiveFile })
	nestedJars.from(discordRuntime.flatMap { it.archiveFile })
}

// Configure the Maven publication
publishing {
	publications {
		create<MavenPublication>("mavenJava") {
			artifactId = base.archivesName.get()
			from(components["java"])
		}
	}

	providers.gradleProperty("dolphinPublishUrl").orNull?.let { endpoint ->
		repositories {
			maven {
				name = "dolphinMaven"
				url = uri(endpoint)
				credentials(PasswordCredentials::class)
				authentication { create<BasicAuthentication>("basic") }
			}
		}
	}
}

license {
	// Match original DolphinClient files first, then modified upstream
	// files, then unmodified upstream files. LGPL requires keeping the
	// original copyright on derived files.
	rule(rootProject.file("HEADER_NEW"))
	rule(rootProject.file("HEADER_FORK"))
	rule(rootProject.file("HEADER"))
	include("**/*.java")
	exclude("**/oldanimations/**")
}

publishMods {
	file.set(tasks.remapJar.flatMap { it.archiveFile })
	additionalFiles.from(tasks.remapSourcesJar.flatMap { it.archiveFile })
	changelog.set(rootProject.layout.buildDirectory.file("changelog").map { it.asFile.readText() })
	type.set(STABLE)
	modLoaders.add("ornithe")

	modrinth {
		accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
		projectId.set("p2rxzX0q")
		minecraftVersions.set(listOf(minecraftVersion))
		requires { slug = "fabric-api" }
	}

	// CurseForge doesn't support Ornithe
}

tasks.getByName("publishModrinth") {
	dependsOn("generateVersionChangelog")
}

tasks.register<Copy>("collectBuilds") {
	from(tasks.remapJar, tasks.remapSourcesJar)
	into("builds")
}

tasks.register("publishUnstable") {
	if (version.toString().contains("beta") || version.toString().contains("alpha")) {
		dependsOn("publish")
	}
}

tasks.register("generateVersionChangelog") {
	actions.addLast {
		val changelogText = file("CHANGELOG.md").takeIf { it.isFile }?.readText().orEmpty()
		val regexVersion =
			project.version.toString().split("+")[0].replace("\\.".toRegex(), "\\.").replace("\\+".toRegex(), "+")
		val changelogRegex = "###? ${regexVersion}\\n\\n(( *- .+\\n)+)".toRegex()
		val matcher = changelogRegex.find(changelogText)

		val out = project.layout.buildDirectory.file("changelog").get().asFile.toPath()
		out.parent.createDirectories()
		if (matcher != null) {
			var changelogContent = matcher.groups[1]?.value!!

			val changelogLines = changelogText.split("\n")
			val linkRefRegex = "^\\[([A-z0-9 _\\-/+.]+)]: ".toRegex()
			for (line in changelogLines.reversed()) {
				if ((linkRefRegex.matches(line)))
					changelogContent += "\n" + line
				else break
			}

			out.writeText(changelogContent)
		} else {
			out.writeText("")
		}
	}
}

