plugins {
    id("dev.kikugie.stonecutter")
    id("fabric-loom") version "1.19.7" apply false
    id("net.fabricmc.fabric-loom") version "1.19.7" apply false
}

stonecutter active "26.4.1"

stonecutter parameters {
    filters {
        include("**/*.json")
    }
    swaps["mod_version"] = "\"" + property("mod.version") + "\";"
    swaps["minecraft"] = "\"" + node.metadata.version + "\";"
    constants["release"] = property("mod.id") != "template"
    dependencies["fapi"] = node.project.property("deps.fabric_api") as String
}
