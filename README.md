# FALTU OS Playground

Everything that only FALTU OS has: the Zinda home page of Settings, the bill about the phone, the colors, the wallpapers and the Playground itself.

This is not an app of its own. It is built into [Settings](https://github.com/FaltuOS/android_packages_apps_Settings), which only contains the few lines that connect it.

| Folder | Contents |
|---|---|
| `src` | The code, `PlaygroundActivity` has the list of features |
| `res` | Texts, fonts and wallpapers |

## Faltu Island and Faltu Depth

These two come with the builds of FALTU OS, and their source isn't public. Everything else builds without them, and Playground has no tiles for them then. `stub` contains what stands in for them.

The license is Apache 2.0. The fonts have their own, see `NOTICE-fonts`.
