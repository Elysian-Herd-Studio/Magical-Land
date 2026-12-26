<div align="center">

<img src="Resources/Icon/full-缩放.png" alt="Magical Land logo" width="45%">

# Magical Land

Bring your own pony into Minecraft.

English | [简体中文](README_ZH.md)

</div>

**Magical Land** is a fan mod inspired by *My Little Pony: Friendship Is Magic*. Mix pony styles, choose colors, draw cutie marks, and save your own character presets.

[Downloads](https://github.com/Elysian-Herd-Studio/Magical-Land/releases) · [User and developer documentation (Chinese)](docs/README.md) · [Report an issue](https://github.com/Elysian-Herd-Studio/Magical-Land/issues)

## Character customization

- **Styles**: Choose the front mane, back mane, tail, and eye shape separately. Each mane section and the tail can be mirrored independently.
- **Colors**: Customize the body, mane, and eyes. Body and mane highlights and shadows can be matched automatically or set by hand.
- **Custom streaks** let you dye up to six regions each on the front mane, back mane, and tail.
- **Custom cutie marks**: Draw on a 12×12 pixel canvas. Share a design between both sides or create one for each side.
- **Character presets**: Save your favorite looks or duplicate a preset to try something new.

Ponies blink, twitch their ears, and look at nearby creatures, with expressions for some actions. Items held by unicorns sway with their movements, accompanied by magical glows, sparkles, and sounds.

During flight, winged characters flap their wings while wingless characters hover. The optional [Harmony add-on](docs/module-split.md) adds tribe abilities and achievements. For multiplayer with Harmony, install the NeoForge 1.21.1 versions of both mods on the client and server.

<p align="center">
  <img src="https://github.com/user-attachments/assets/9d5d3c8d-fb6e-4066-bb05-3bfdbf14ad2d" alt="Twilight Sparkle pony model showcase" width="45%">
  <img src="https://github.com/user-attachments/assets/be96510c-c7bc-45e5-a75e-e2c09c7155fb" alt="Another view of Twilight Sparkle" width="45%">
</p>

*Early in-game screenshots showing the models and art style.*

## Installation and use

This branch targets **Minecraft Java 1.21.1**. Use **Java 21** and **NeoForge 21.1.248**. Clients also need **GeckoLib 4.9.2 for NeoForge 1.21.1**.

Place the regular Magical Land JAR and GeckoLib in the client’s `mods` folder. Keep the Fabric and NeoForge installations in separate game directories. To reuse presets, copy `config/magicaland/ponies` into the new instance with the game closed.

Open **Preset Library** at the bottom right of the main menu. Select a local preset, click **Edit**, then **Save & apply** to keep your changes. Open settings with **F9** or the NeoForge Mods screen. See the [customization guide (Chinese)](docs/customization-ui.md) for more details.

## Multiplayer

| Installation | Features |
| --- | --- |
| Magical Land and GeckoLib on the client | Local pony appearance and customization. |
| Magical Land and GeckoLib on the client, Magical Land on the dedicated server | Synchronized pony appearances, animations, and gaze. |

Dedicated servers use the same Magical Land JAR. Magical Land requires GeckoLib only on the client. Servers running GeckoLib 4.9.2 may reject NeoForge clients that lack its data component registry entry.

## Development and feedback

The project is still in development. You're welcome to try it and share feedback. See the [project task list (Chinese)](TODO.md) for known issues and future plans.

When reporting an issue, include the game and mod versions, whether the issue occurs in singleplayer or multiplayer, steps to reproduce it, and relevant screenshots or logs. Check logs for personal information before posting them publicly.

## Get involved

We want to keep refining the models, hand-painted textures, animations, and customization experience. Contributions in Java development, modeling and animation, art, testing, and translation are welcome. You can also share ideas through [Issues](https://github.com/Elysian-Herd-Studio/Magical-Land/issues).

Developer resources (Chinese): [Separate-repository guide](docs/module-split.md) · [Public API](docs/appearance-api.md)

- QQ: 2026010008
- Discord: mayhooves
- Email: w2026010008@outlook.com

This is an unofficial fan project. See [LICENSE.txt](LICENSE.txt) for the repository license and the relevant documentation for asset information. The [magic sound source records (Chinese)](docs/magic-sounds.md) are still being completed.
