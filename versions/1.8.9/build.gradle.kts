plugins {
	id("net.fabricmc.fabric-loom-remap")
	id("ploceus")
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
val legacyLwjgl3Distribution by configurations.creating {
	isTransitive = false
}
val unpackLegacyLwjgl3Api by tasks.registering(Sync::class) {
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

dependencies {
	minecraft("com.mojang:minecraft:$minecraftVersion")
	mappings(ploceus.featherMappings(featherBuild))

	modImplementation("net.fabricmc:fabric-loader:${project.property("fabric_loader")}")

	ploceus.dependOsl(osl)

	modImplementation("com.terraformersmc:modmenu:0.4.0+mc1.8.9")

	api(include(project(path = ":common", configuration = "shadow"))!!)

	modImplementation(legacyLwjgl3)
	legacyLwjgl3Distribution(legacyLwjgl3)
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
}

// Configure the maven publication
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
	dependsOn(rootProject.tasks.getByName("generateVersionChangelog"))
}
