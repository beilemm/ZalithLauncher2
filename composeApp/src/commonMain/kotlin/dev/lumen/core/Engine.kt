package dev.lumen.core

// Plug your own implementations in here; nothing depends on Amethyst.
interface Renderer { val name: String; fun attach(metalLayer: Any) }
interface JvmRuntime { fun launch(args: List<String>): Int }
interface LwjglNatives { val libraryPath: String }
interface Jit { fun isAvailable(): Boolean }

class Engine(val renderer: Renderer, val jvm: JvmRuntime, val lwjgl: LwjglNatives, val jit: Jit)
