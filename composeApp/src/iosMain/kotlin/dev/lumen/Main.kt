@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package dev.lumen

import dev.lumen.core.JvmRuntime
import kotlinx.cinterop.*
import kotlinx.cinterop.ByteVar
import kotlin.Byte
import platform.posix.*
import platform.Foundation.*
import platform.darwin.*

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import org.jetbrains.compose.resources.painterResource
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeUIViewController
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import lumen.res.*
import org.jetbrains.compose.resources.stringResource

data class Account(val name: String, val uuid: String, val token: String)

// Ely.by sign-in. With two-factor on, enter the password as "password:code".
fun elyLogin(user: String, password: String, done: (Account?, String) -> Unit) {
    val req = NSMutableURLRequest(uRL = NSURL.URLWithString("https://authserver.ely.by/auth/authenticate")!!)
    req.setHTTPMethod("POST")
    req.setValue("application/json", forHTTPHeaderField = "Content-Type")
    val body = mapOf<Any?, Any?>("username" to user, "password" to password, "clientToken" to NSUUID().UUIDString)
    req.setHTTPBody(NSJSONSerialization.dataWithJSONObject(body, 0u, null))
    NSURLSession.sharedSession.dataTaskWithRequest(req) { data, _, error ->
        val json = data?.let { NSJSONSerialization.JSONObjectWithData(it, 0u, null) } as? Map<*, *>
        val profile = json?.get("selectedProfile") as? Map<*, *>
        val token = json?.get("accessToken") as? String
        dispatch_async(dispatch_get_main_queue()) {
            if (profile != null && token != null)
                done(Account(profile["name"] as String, profile["id"] as String, token), "Signed in")
            else done(null, json?.get("errorMessage") as? String ?: error?.localizedDescription ?: "Sign-in failed")
        }
    }.resume()
}

fun jitEnabled(): Boolean = memScoped {
    val csops = dlsym(dlopen(null, RTLD_NOW), "csops")
        ?.reinterpret<CFunction<(Int, UInt, COpaquePointer, ULong) -> Int>>() ?: return false
    val flags = alloc<IntVar>()
    csops(getpid(), 0u, flags.ptr, 4uL) == 0 && (flags.value and 0x10000000) != 0
}

// Expects jre/, lwjgl/ and authlib-injector.jar inside the app bundle, and Documents/game/launch.txt.
// launch.txt: version, asset index, then one classpath entry (relative to game/) per line.
fun play(account: Account, memoryMb: Int, status: (String) -> Unit) {
    if (!jitEnabled()) return status("Enable JIT first")
    val root = NSBundle.mainBundle.bundlePath
    val text = NSString.stringWithContentsOfFile("${gameDir()}/launch.txt", NSUTF8StringEncoding, null)
        ?: return status("Game files are missing")
    val lines = text.lines().filter { it.isNotBlank() }
    val args = listOf("-javaagent:$root/authlib-injector.jar=ely.by") + minecraftArgs(
        lines.drop(2).map { "${gameDir()}/$it" } + (NSFileManager.defaultManager.contentsOfDirectoryAtPath("$root/lwjgl", null)
            ?.map { it.toString() }?.filter { it.endsWith(".jar") }?.map { "$root/lwjgl/$it" }.orEmpty()), "net.minecraft.client.main.Main", gameDir(), "${gameDir()}/assets",
        lines[1], lines[0], account.name, account.uuid, account.token, "$root/lwjgl", memoryMb)
    status("Starting...")
    dispatch_async(dispatch_get_global_queue(0, 0u)) {
        val code = IosJvm("$root/jre").launch(args)
        dispatch_async(dispatch_get_main_queue()) { status("Java exited: $code") }
    }
}

fun MainViewController() = ComposeUIViewController {
    var user by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var account by remember { mutableStateOf<Account?>(null) }
    var status by remember { mutableStateOf("") }
    var signIn by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(Page.Home) }
    var memoryMb by remember { mutableStateOf(savedMemory()) }
    val log = remember { mutableStateListOf<String>() }
    val report: (String) -> Unit = { status = it; log.add(it) }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding()) {
                // Top bar, same icon order as the original
                Row(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Lumen", Modifier.weight(1f).clickable { page = Page.Home }, style = MaterialTheme.typography.titleMedium)
                    listOf(Res.drawable.ic_assignment_filled, Res.drawable.ic_folder_filled, Res.drawable.ic_group_filled,
                        Res.drawable.ic_download_2_filled, Res.drawable.ic_settings_filled).forEachIndexed { i, icon ->
                        val target = Page.entries[i + 1]
                        IconButton({ page = if (page == target) Page.Home else target }) {
                            Icon(painterResource(icon), target.name,
                                tint = if (page == target) MaterialTheme.colorScheme.primary else LocalContentColor.current)
                        }
                    }
                }
                if (page != Page.Home) Box(Modifier.fillMaxSize().padding(12.dp)) {
                    when (page) {
                        Page.Log -> LogPage(log)
                        Page.Files -> FilesPage()
                        Page.Accounts -> AccountsPage(account, { signIn = true }) { account = null; report("Signed out") }
                        Page.Versions -> VersionsPage(status, report)
                        Page.Settings -> SettingsPage(memoryMb) { memoryMb = it; saveMemory(it) }
                        Page.Home -> {}
                    }
                } else Row(Modifier.fillMaxSize().padding(12.dp)) {
                    // Home card area (7), action menu (3)
                    Box(Modifier.weight(7f).fillMaxHeight().padding(end = 12.dp)) {
                        Text(stringResource(Res.string.lumen_unofficial), style = MaterialTheme.typography.labelSmall)
                    }
                    Card(Modifier.weight(3f).fillMaxHeight(), shape = MaterialTheme.shapes.extraLarge) {
                        Column(Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(Modifier.clickable { signIn = true }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(painterResource(Res.drawable.ic_add), null, Modifier.size(40.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(account?.name ?: stringResource(Res.string.account_add_new_account),
                                    maxLines = 1, style = MaterialTheme.typography.titleSmall)
                            }
                            Spacer(Modifier.weight(1f))
                            Text(status, style = MaterialTheme.typography.labelSmall)
                            Button({ account?.let { a -> play(a, memoryMb, report) } ?: run { signIn = true } },
                                Modifier.fillMaxWidth()) { Text("Launch game") }
                        }
                    }
                }
            }
            if (signIn) AlertDialog(
                onDismissRequest = { signIn = false },
                title = { Text("Ely.by") },
                text = {
                    Column {
                        OutlinedTextField(user, { user = it }, label = { Text("Username or email") }, singleLine = true)
                        OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true,
                            visualTransformation = PasswordVisualTransformation())
                    }
                },
                confirmButton = {
                    TextButton({
                        signIn = false; report("Signing in...")
                        elyLogin(user, password) { a, m -> account = a; report(m); password = "" }
                    }) { Text("Sign in") }
                },
            )
        }
    }
}

// Starts a JVM through JLI_Launch. JIT must already be enabled; call off the main thread.
class IosJvm(private val javaHome: String) : JvmRuntime {
    override fun launch(args: List<String>): Int = memScoped {
        val lib = listOf("lib/libjli.dylib", "lib/jli/libjli.dylib")
            .firstNotNullOfOrNull { dlopen("$javaHome/$it", RTLD_NOW or RTLD_GLOBAL) } ?: return -1
        val jli = dlsym(lib, "JLI_Launch")?.reinterpret<CFunction<(
            Int, CPointer<CPointerVar<ByteVar>>, Int, COpaquePointer?, Int, COpaquePointer?,
            CPointer<ByteVar>, CPointer<ByteVar>, CPointer<ByteVar>, CPointer<ByteVar>,
            Byte, Byte, Byte, Int) -> Int>>() ?: return -2
        setenv("JAVA_HOME", javaHome, 1)
        val all = listOf("$javaHome/bin/java") + args
        val argv = allocArray<CPointerVar<ByteVar>>(all.size + 1)
        all.forEachIndexed { i, a -> argv[i] = a.cstr.ptr }
        argv[all.size] = null
        val name = "java".cstr.ptr
        jli(all.size, argv, 0, null, 0, null, name, name, name, name, 0, 1, 0, 0)
    }
}

// accessToken and uuid come from the player's Microsoft sign-in.
fun minecraftArgs(
    classpath: List<String>, mainClass: String, gameDir: String, assetsDir: String,
    assetIndex: String, version: String, username: String, uuid: String, accessToken: String,
    lwjglDir: String, memoryMb: Int = 2048,
) = listOf(
    "-Xmx${memoryMb}M", "-Dorg.lwjgl.librarypath=$lwjglDir", "-Djava.library.path=$lwjglDir",
    "-Duser.home=$gameDir", "-cp", classpath.joinToString(":"), mainClass,
    "--username", username, "--uuid", uuid, "--accessToken", accessToken,
    "--version", version, "--gameDir", gameDir, "--assetsDir", assetsDir, "--assetIndex", assetIndex,
)
