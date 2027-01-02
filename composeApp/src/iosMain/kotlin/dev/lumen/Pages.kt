@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package dev.lumen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import platform.Foundation.*
import platform.darwin.*
import kotlin.math.roundToInt

enum class Page { Home, Log, Files, Accounts, Versions, Settings }

private const val MEMORY_KEY = "memoryMb"

fun savedMemory(): Int =
    NSUserDefaults.standardUserDefaults.integerForKey(MEMORY_KEY).toInt().takeIf { it > 0 } ?: 2048

fun saveMemory(value: Int) =
    NSUserDefaults.standardUserDefaults.setInteger(value.toLong(), MEMORY_KEY)

@Composable
fun LogPage(log: List<String>) {
    if (log.isEmpty()) Text("Nothing logged yet")
    else LazyColumn(Modifier.fillMaxSize()) { items(log) { Text(it) } }
}

@Composable
fun FilesPage() {
    val files = remember {
        val home = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String
        NSFileManager.defaultManager.contentsOfDirectoryAtPath(home, null)?.map { it.toString() }?.sorted().orEmpty()
    }
    if (files.isEmpty()) Text("The game folder is empty")
    else LazyColumn(Modifier.fillMaxSize()) { items(files) { ListItem({ Text(it) }) } }
}

@Composable
fun AccountsPage(account: Account?, signIn: () -> Unit, signOut: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(account?.name ?: "No account signed in", style = MaterialTheme.typography.titleMedium)
        if (account == null) Button(signIn) { Text("Sign in with Ely.by") }
        else OutlinedButton(signOut) { Text("Sign out") }
    }
}

// Releases from Mojang's public manifest. Tap one to download it.
@Composable
fun VersionsPage(status: String, report: (String) -> Unit) {
    var versions by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var message by remember { mutableStateOf("Loading...") }
    LaunchedEffect(Unit) {
        val url = NSURL.URLWithString("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")!!
        NSURLSession.sharedSession.dataTaskWithURL(url) { data, _, error ->
            val json = data?.let { NSJSONSerialization.JSONObjectWithData(it, 0u, null) } as? Map<*, *>
            val list = (json?.get("versions") as? List<*>).orEmpty().mapNotNull { entry ->
                val v = entry as? Map<*, *>
                if (v?.get("type") == "release") (v["id"] as String) to (v["url"] as String) else null
            }
            dispatch_async(dispatch_get_main_queue()) {
                versions = list
                message = if (list.isEmpty()) error?.localizedDescription ?: "Could not load versions" else ""
            }
        }.resume()
    }
    Column {
        if (message.isNotEmpty()) Text(message)
        if (status.isNotEmpty()) Text(status)
        LazyColumn(Modifier.fillMaxSize()) { items(versions) { (id, url) ->
                ListItem({ Text("Minecraft $id") }, Modifier.clickable { installVersion(id, url, report) })
            } }
    }
}

@Composable
fun SettingsPage(memoryMb: Int, onChange: (Int) -> Unit) {
    Column {
        Text("Java memory: $memoryMb MB")
        Slider(
            value = memoryMb.toFloat(),
            onValueChange = { onChange((it / 256).roundToInt() * 256) },
            valueRange = 512f..4096f,
        )
    }
}
