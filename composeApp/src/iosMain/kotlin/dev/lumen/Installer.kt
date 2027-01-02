@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package dev.lumen

import platform.Foundation.*
import platform.darwin.*
import kotlin.concurrent.Volatile

private const val ASSET_HOST = "https://resources.download.minecraft.net"

fun gameDir(): String =
    (NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String) + "/game"

// Blocking download. Call off the main thread.
private fun fetch(url: String): NSData {
    var result: NSData? = null
    val done = dispatch_semaphore_create(0)
    NSURLSession.sharedSession.dataTaskWithURL(NSURL.URLWithString(url)!!) { data, response, _ ->
        if ((response as? NSHTTPURLResponse)?.statusCode?.toInt() == 200) result = data
        dispatch_semaphore_signal(done)
    }.resume()
    dispatch_semaphore_wait(done, DISPATCH_TIME_FOREVER)
    return result ?: error("Download failed: $url")
}

private fun save(data: NSData, path: String) {
    NSFileManager.defaultManager.createDirectoryAtPath(path.substringBeforeLast('/'), true, null, null)
    check(data.writeToFile(path, true)) { "Cannot write $path" }
}

// Files are written atomically, so an existing file is complete and is skipped.
private fun download(url: String, path: String) {
    if (!NSFileManager.defaultManager.fileExistsAtPath(path)) save(fetch(url), path)
}

private fun json(data: NSData) = NSJSONSerialization.JSONObjectWithData(data, 0u, null) as Map<*, *>
private fun Map<*, *>.obj(key: String) = this[key] as Map<*, *>
private fun Map<*, *>.str(key: String) = this[key] as String

private fun allowed(library: Map<*, *>): Boolean {
    val rules = library["rules"] as? List<*> ?: return true
    var result = false
    for (rule in rules.map { it as Map<*, *> }) {
        val os = (rule["os"] as? Map<*, *>)?.get("name")
        if (os == null || os == "osx") result = rule["action"] == "allow"
    }
    return result
}

private fun install(id: String, versionUrl: String, progress: (String) -> Unit) {
    val root = gameDir()
    val version = json(fetch(versionUrl))

    progress("$id: downloading client")
    val client = "versions/$id/$id.jar"
    download(version.obj("downloads").obj("client").str("url"), "$root/$client")

    val classpath = mutableListOf(client)
    val libraries = (version["libraries"] as List<*>).map { it as Map<*, *> }
    libraries.forEachIndexed { i, library ->
        val name = library.str("name")
        // LWJGL has to be the iOS build shipped in the app, not Mojang's desktop one.
        if (!allowed(library) || name.startsWith("org.lwjgl") || ":natives-" in name) return@forEachIndexed
        val artifact = (library["downloads"] as? Map<*, *>)?.get("artifact") as? Map<*, *> ?: return@forEachIndexed
        val path = "libraries/" + artifact.str("path")
        progress("$id: library ${i + 1}/${libraries.size}")
        download(artifact.str("url"), "$root/$path")
        classpath.add(path)
    }

    val index = version.obj("assetIndex")
    val indexData = fetch(index.str("url"))
    save(indexData, "$root/assets/indexes/${index.str("id")}.json")
    val assets = json(indexData).obj("objects").values.map { (it as Map<*, *>).str("hash") }
    assets.forEachIndexed { i, hash ->
        if (i % 50 == 0) progress("$id: assets $i/${assets.size}")
        val part = "${hash.take(2)}/$hash"
        download("$ASSET_HOST/$part", "$root/assets/objects/$part")
    }

    // Written last, so a partial install is never launched.
    val launch = (listOf(id, index.str("id")) + classpath).joinToString("\n")
    save(NSString.create(string = launch).dataUsingEncoding(NSUTF8StringEncoding)!!, "$root/launch.txt")
}

@Volatile
private var installing = false

fun installVersion(id: String, versionUrl: String, report: (String) -> Unit) {
    if (installing) return report("Another download is running")
    installing = true
    val main = { message: String -> dispatch_async(dispatch_get_main_queue()) { report(message) } }
    dispatch_async(dispatch_get_global_queue(0, 0u)) {
        try {
            install(id, versionUrl, main)
            main("$id installed")
        } catch (e: Exception) {
            main("$id failed: ${e.message}")
        } finally {
            installing = false
        }
    }
}
