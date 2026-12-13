plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom-remap") version "1.19+" apply false
    id("me.modmuss50.mod-publish-plugin") version "1.0.+" apply false
    id("org.moddedmc.wiki.toolkit") version "0.4+" apply false
}

stonecutter active "1.21.4"

stonecutter parameters {
    constants["release"] = providers.gradleProperty("release").map(String::toBoolean).orElse(true).get()
    constants["dev"] = providers.gradleProperty("dev").map(String::toBoolean).orElse(false).get()
    constants["legacy"] = current.parsed < "26"

    replacements {
        string(current.parsed >= "26") {
            replace("FabricDataOutput", "FabricPackOutput")
            replace("FabricBlockLootTableProvider", "FabricBlockLootSubProvider")
        }

        string(current.parsed >= "26.2") {
            replace("BLACK_WOOL", "WOOLS.black()")
            replace("PURPLE_WOOL", "WOOLS.purple()")
            replace("WHITE_WOOL", "WOOLS.white()")
            replace("BROWN_WOOL", "WOOLS.brown()")
        }

        string(current.parsed >= "26.3") {
            replace("RegistryWrapper", "RegistryView")
        }

        string(current.parsed >= "26.4") {
            replace("AbstractTexture", "TextureWithSampler")
        }
    }

    properties {
        tags(current.version)
    }
}