<h1 align="center">
  <br>
  <img src="./icon.png" alt="Godot Native Rating" width=512>
  <br>
  Godot Native Rating
  <br>
</h1>

<h4 align="center">Godot plugin to request Native Rating on Android/iOS. Supports Godot 3 & 4</a>.</h4>

<p align="center">
  <a href="https://github.com/kyoz/godot-native-rating/releases">
    <img src="https://img.shields.io/github/v/tag/kyoz/godot-native-rating?label=Version&style=flat-square">
  </a>
  <span>&nbsp</span>
  <a href="https://github.com/kyoz/godot-native-rating/actions">
    <img src="https://img.shields.io/github/actions/workflow/status/kyoz/godot-native-rating/release.yml?label=Build&style=flat-square&color=00ad06">
  </a>
  <span>&nbsp</span>
  <a href="https://github.com/kyoz/godot-native-rating/releases">
    <img src="https://img.shields.io/github/downloads/kyoz/godot-native-rating/total?style=flat-square&label=Downloads&color=de3f00">
  </a>
  <span>&nbsp</span>
  <img src="https://img.shields.io/github/stars/kyoz/godot-native-rating?style=flat-square&color=c99e00">
  <span>&nbsp</span>
  <img src="https://img.shields.io/github/license/kyoz/godot-native-rating?style=flat-square&color=fc7b03">
</p>

<p align="center">
  <a href="#about">About</a> •
  <a href="#installation">Installation</a> •
  <a href="#usage">Usage</a> •
  <a href="#api">API</a> •
  <a href="#notes">Notes</a> •
  <a href="#contribute">Contribute</a> •
  <a href="https://github.com/kyoz/godot-native-rating/releases">Downloads</a> 
</p>

<p align="center">
  <img src="./demo.jpg" style="max-width: 580px; border-radius: 24px">
</p>

# About

This plugin helps you request native rating on mobile (Android/iOS).

Built using automation scripts combined with CI/CD to help speed up the release progress as well as the release of hotfixes which save some of our time.

Supports Godot 3 & 4.

# Installation

Download the plugin from [Releases](https://github.com/kyoz/godot-native-rating/releases). Choose the files that match your Godot version:

- `android-template-<godot version>.zip` for Android
- `ios-template-<godot version>.zip` for iOS

Then follow the guide for your version: [Godot 4.2+](#godot-42) or [Godot 3.x, 4.0, 4.1](#godot-3x-40-41).

## Godot 4.2+

### Android

1. Extract the Android zip to the root folder of your project (where `project.godot` is).
2. Open `Project > Project Settings > Plugins` and enable `Rating`.
3. Open `Project > Install Android Build Template...` and install it, if you haven't yet.
4. Open `Project > Export...`, select your Android preset and enable `Use Gradle Build`.

The Google Play libraries are added automatically, you don't have to do anything else.

> **Upgrading from an old version?** Remove `Rating.gdap` and `rating-release.aar` from `android/plugins` first, or the build can fail because of duplicate classes. Your code stays the same.

### iOS

1. Extract the iOS zip to `ios/plugins` in your project.
2. Open `Project > Export...`, select your iOS preset and enable `Rating` in the `Plugins` section.

### Autoload

1. Download [Rating.gd](./autoload/godot_4/Rating.gd) and put it in your project, for example `autoload/Rating.gd`.
2. Open `Project > Project Settings > Globals > Autoload` (or the `Autoload` tab on older versions) and add it with the name `Rating`.

Your project should look like this:

```
your_project/
├── addons/
│   └── rating/
│       ├── rating-release.aar
│       ├── rating_export_plugin.gd
│       └── plugin.cfg
├── autoload/
│   └── Rating.gd
├── ios/
│   └── plugins/
│       └── rating/
│           ├── rating.debug.a
│           ├── rating.gdip
│           └── rating.release.a
└── project.godot
```

Now go to [Usage](#usage).

## Godot 3.x, 4.0, 4.1

### Android

1. Install the Android build template, and enable the [custom/Gradle build](https://docs.godotengine.org/en/stable/tutorials/export/android_gradle_build.html) in your Android export preset.
2. Extract the Android zip to `android/plugins` in your project.
3. In your Android export preset, enable the `Rating` plugin.

### iOS

1. Extract the iOS zip to `ios/plugins` in your project.
2. Enable the `Rating` plugin in your iOS export preset.

### Autoload

Download the autoload file for [Godot 3](./autoload/godot_3/Rating.gd) or [Godot 4](./autoload/godot_4/Rating.gd), then add it to your project's Autoload list with the name `Rating`.

# Usage

An `autoload` script is provided for easier use of this plugin.

Download [autoload file](./autoload) (match your Godot version). Add it to your project `autoload` list.

Then you can easily use the plugin anywhere with:

```gdscript
Rating.init()
Rating.show()

# Godot 3
Rating.connect("on_completed", self, "_on_completed")

# Godot 4
Rating.on_completed.connect(_on_completed)
```

"Why do I have to call `init()`?"  

Well, if you don't want to, you can change `init()` to `_ready()` on the `autoload` file. But in my experience, when using a lot of plugins, initializing all plugins on `_ready()` is not a good idea. This way, you can choose whenever to initialize the plugin e.g. when showing a loading scene, etc.

For more detail, see [examples](./example/)

# API

## Methods

```gdscript
void show() # Requests and shows rating Popup
```

## Signals

```gdscript
signal on_error(error_code) # Rating request failed, returning error_code
signal on_completed() # Rating request displayed and completed
```

## Error Codes

> `ERROR_GOOGLE_PLAY_UNAVAILABLE`

Android only. Happens when there's no Google Play Services on the user's phone. Rarely happens, because normally they will install your app through Google Play.

> `ERROR_NO_ACTIVE_SCENE`

iOS only. Happens when the plugin can't find an active scene. Make sure you calling `show()` method when the app is runing in foreground.

> `ERROR_UNKNOWN`

Rarely happens also. For example, on Android, if the user is in China Mainland, they are not allowed native rating. It could also happen if the user installed your app from sources other than Google Play, or closed your app before the rating popup is ready.

# Notes

Testing on iOS is pretty simple.  

However, when testing on Android, you have to publish your app to Google Play Console, or at least make it public to [Internal Testing](https://play.google.com/console/about/internal-testing/) or else the rating Popup will not show.

When calling `show()`. If you get `on_completed` signal, it means the request has been completed. There is no further need to do anything except some storage caching to not show it again.

*WARNING*:

- Do NOT spam `show()`. You can call it after the user has completed some levels or after the user has come back to your game a few times. And most importantly, after showing, whenever you get `on_completed` or `on_error`, do NOT try to `show()` again, or else your app/game may get rejected when reviewed by Google/Apple.

- This plugin is sufficient for the rating process. Call `show()` and that's it. Do NOT show a Toast notification or a Dialog to tell the user to rate 5 star. Google/Apple will likely reject your game when reviewing.

# Contribute

I want to contribute to the Godot community so I create these plugins. I've prepared almost everything to help simplify and speed up the development and release progress.

With only one command, you can build and release this plugin. Read [DEVELOP.md](./DEVELOP.md) for more information.

If you find bugs, please open issues.

If you have time to fix bugs or improve the plugins, please open PR. It's always welcomed and appreciated.

# License

MIT © [Kyoz](mailto:banminkyoz@gmail.com)