# Enriquecraft

Enriquecraft is the Fabric mod behind the Panitacraft private Minecraft server. It runs the things a community server needs: logging players in without a Microsoft account, chat, profiles and emblems, teams, moderation tools, a staff menu, and a bridge to the community's Discord.

It is built around one rule: **the server decides everything, and the client is optional.** Players join with a vanilla Minecraft client and get the full experience through chat, titles, dialogs and chests. Players who also install the optional client companion get nicer screens, pictures inside chat and a few shortcuts on top of the same features.

- Minecraft **26.3 and 26.4**, from the same jars. Java **25**.
- Mod id `enriquecraft` (server), `enriquecraft-client` (client companion) and `enriquecraft-lib` (shared code, bundled inside the other two).
- All player-visible text is in Spanish. Code, comments and documentation are in English.
- License: all rights reserved (see `LICENSE.txt`).

---

## Contents

1. [How it fits together](#1-how-it-fits-together)
2. [The lib: shared protocol and helpers](#2-the-lib-shared-protocol-and-helpers)
3. [Server features](#3-server-features)
4. [Client companion features](#4-client-companion-features)
5. [Setup](#5-setup)
6. [Configuration](#6-configuration)
7. [Permissions and placeholders](#7-permissions-and-placeholders)
8. [Building, testing and releasing](#8-building-testing-and-releasing)
9. [Project documents](#9-project-documents)

---

## 1. How it fits together

### Three jars from one repository

| Jar | Mod id | Environment | Who installs it |
|---|---|---|---|
| `enriquecraft-server-<version>.jar` | `enriquecraft` | server | The host. This is the only required part. |
| `enriquecraft-client-<version>.jar` | `enriquecraft-client` | client | Players who want the enhanced experience. Optional. |
| `enriquecraft-lib` | `enriquecraft-lib` | both | Nobody. It is bundled (jar-in-jar) inside the other two. |

Two more Gradle projects, `compat-263` and `compat-264`, hold the few places where Minecraft 26.3 and 26.4 differ. They are never published; their classes are packed into the server and client jars and the right one is picked when the game starts.

### Design rules

- **Server-authoritative.** All game logic, state and validation live on the server. Nothing a client sends is trusted.
- **Vanilla clients are first-class.** The mod adds no custom blocks, items, entities or registry entries and needs no resource pack, so a vanilla client always joins.
- **Every client enhancement has a vanilla fallback**, written on the server and delivered together with it. The server only sends custom messages to clients that announced support for them.
- **Modules.** The server is split into self-contained modules that load in a fixed order. Commands, listeners and config sections are discovered automatically; nothing is registered by hand.

### Server modules

| Module | What it is for |
|---|---|
| `core` | The framework (commands, config, data files, messages, menus, dialogs) plus `/tps`, `/ping`, `/stattracker`, `/broadcast` and `/enriquecraft`. |
| `staff` | The staff menu, saved coordinates and items, death inventory restore, the staff wands and `/stat`. |
| `auth` | Who may play and how they prove it: premium accounts, PIN accounts, held players, lockouts. |
| `chat` | Everything the server says in chat: channels, formatting, nicknames, private messages, AFK, ignoring, shared coordinates. |
| `link` | Keeps the whitelist in step with the accounts of the Panita website. |
| `discord` | The server's side of the bridge to the Panita Bot, and images from Discord. |
| `profile` | Player profiles, emblems and prank levels. |
| `moderation` | Kick, ban and mute screens and commands, voice chat muting, blocked client mods. |
| `team` | Teams made by staff, their emblems, base and private chat. |

---

## 2. The lib: shared protocol and helpers

`lib` holds only what both sides must agree on or what the client really needs. It depends on neither `server` nor `client`, and it never touches client classes, so it is safe on a dedicated server.

### The network protocol (`core.network`, `discord.network`)

`NetworkProtocol` registers every payload type, and both the server and the client call it once at startup. `NetworkProtocol.VERSION` (currently 21) is bumped on every change to a payload's layout.

| Message | Direction | Purpose |
|---|---|---|
| `HelloC2S` | client to server | Announces the protocol version and the features the client implements. Its layout never changes, so every release can read every other's hello. |
| `ClientVersionC2S` | client to server | The version of the client jar, sent before the hello, so the server can say when a newer release is out. |
| `OpenUiS2C`, `UpdateUiS2C`, `CloseUiS2C` | server to client | Show, redraw and close a screen described by the server. |
| `UiClickC2S`, `UiSubmitC2S`, `UiSelectC2S`, `UiDropC2S`, `UiClosedC2S` | client to server | Report what the player did on a screen, by element id only. |
| `InlineArtS2C` | server to client | Tells the client what an image used inside a line of text is. |
| `MediaPreviewS2C`, `MediaOpenS2C` | server to client | Allow a preview of a Discord image, or open it in the viewer. |
| `EmojiListS2C` | server to client | The custom emojis of the Discord server, for the picker. |
| `CopyTextS2C` | server to client | Puts a short text in the clipboard, only as the answer to the player's own command. |
| `ShareBeginC2S`, `ShareChunkC2S`, `ShareEndC2S` | client to server | Send a screenshot the player chose to share, in pieces. |

### Client features and version negotiation

`ClientFeature` lists the enhancements a client can offer. The client announces the ones it implements, and the server answers every question about them through one service, `ClientCapabilities.supports(player, feature)`.

| Feature | What it enables |
|---|---|
| `custom_ui` | Server-described screens instead of vanilla chests. |
| `inline_art` | Pictures inside lines of text: ranks, emblems, emojis. |
| `media_preview` | Pictures of Discord images shown when a label is pointed at, and a viewer. |
| `screenshot_share` | Sharing a screenshot to Discord and the chat. |
| `emoji_picker` | The emoji button above the chat input. |
| `clipboard` | Coordinates copied straight to the clipboard. |

Each feature records the first protocol version whose messages are the current ones. A client of an **older** release keeps every feature that did not change since its version, so an old companion still draws icons and emblems. A client of a **newer** version than the server is treated as vanilla, since the server cannot know what changed.

### Screens as data (`UiElement`)

Screens are described once, as a tree of elements: column, row, grid, label, button, text input, text area, toggle, dropdown, scroll, divider, detail, note, PIN pad and more. The codec for the tree lives here. The client draws it as its own screen; the server draws the same tree as a chest or a dialog for players without the companion.

### Helpers

| Class | What it does |
|---|---|
| `ArtLinks`, `BundledIcons` | Which image addresses are trusted (https, fixed hosts only), the ids of glyphs, and the bundled picture used for a team with no emblem. |
| `ImageFetcher`, `ImageDecoder`, `GifDecoder`, `ApngDecoder`, `AnimatedImages` | Safe downloading and decoding of images, GIFs and animated PNGs, with limits on size, dimensions and frames. |
| `ScreenshotEncoder` | Decodes and re-encodes a screenshot as a clean JPEG with no metadata. |
| `MediaLinks`, `MediaEntry`, `PreviewLayout`, `Protocol` | Trusted media hosts, the entries of the bridge protocol and the preview sizes. |
| `PlayerModels` | Builds the player model drawn in profiles. |
| `GameVersions`, `VersionedMixinPlugin` | Pick the implementation and the mixins for 26.3 or 26.4. |

---

## 3. Server features

Commands are listed with who can run them by default. A permission manager such as LuckPerms can change this; see [Permissions and placeholders](#7-permissions-and-placeholders).

### 3.1 Core

- **Command framework.** Commands are classes with one annotation; the permission node, aliases, nesting and help are derived from it. `/enriquecraft help` lists what the player may run.
- **Messages.** Every player-visible text is a constant in a message class and can be changed in `config/enriquecraft-messages.json5` without a rebuild. Texts accept text tags (`<bold>`) and legacy colour codes (`&c`).
- **Menus.** A screen is written once and shown as the companion's own screen, or as a chest (or a dialog) for everyone else.
- **Data files.** Game data (teams, saved items, mutes) is stored as SNBT in `<world>/enriquecraft/`, written atomically on every change. A file that cannot be read is moved aside as `.broken`, never overwritten.

| Command | Who | What it does |
|---|---|---|
| `/enriquecraft help`, `/enriquecraft info` | Everyone | The commands you may run, and the mod and server versions. Alias `/enrique`. |
| `/enriquecraft reload` | Administrators | Reloads the config file and the messages file. |
| `/tps` | Everyone | Ticks per second over the last 1, 5 and 15 minutes, coloured like Spigot's. |
| `/ping` | Everyone | Your latency. |
| `/stattracker <statistic> <results> [page]` | Everyone | The players with the most of a statistic (`deaths`, `play_time`, or a scoreboard name such as `"minecraft.mined:minecraft.stone"`), ten per page with previous and next links, up to 100 results. Counts players who are offline. |
| `/broadcast <prefixed\|raw> <message>` | Administrators | Sends a message to everyone, with a sound (`core.broadcast.*`). |

### 3.2 Authentication (`auth`)

The server runs with `online-mode=false`. The mod decides, per connection, whether a player is verified by Mojang or proves who they are with a PIN.

- **Two kinds of account.** A *premium* player is verified by Mojang's session servers. A *PIN* player (a "cracked" account) logs in with a 4 to 6 digit PIN. The whitelist decides which: an entry's UUID carries the mode.
- **Held players.** A player who must enter a PIN is moved to the spawn, kept invulnerable (optionally in spectator mode), and everything their client sends except what the PIN screen needs is dropped. Their real position and game mode are saved on disk and restored, so a crash cannot strand them.
- **PINs.** Stored only as a salted PBKDF2 hash mixed with a pepper kept in `config/enriquecraft-auth.key`. Remembered logins keep a keyed hash of the address, never the address.
- **Lockouts.** Wrong PINs kick the player. Repeated kicks block the address for a while.
- **Staff-only mode.** `auth.staffOnly.enabled` refuses everyone except a list of names, before any other check.
- **Skins.** The skin a player chose with SkinsRestorer is kept on the profile the login finishes with, so it shows once the player is in.

| Command | Who | What it does |
|---|---|---|
| `/pin change` | Everyone | Change your PIN. |
| `/logout` | Everyone | End your remembered session. |
| `/auth forcelogin`, `/auth mode`, `/auth reset` | Game masters | Let a player in without a PIN, change their account mode (their data is migrated), or reset their PIN. |
| `/whitelist add <name> [cracked\|premium]`, `remove` | As vanilla | The game's command, rewired to carry the account mode. |

### 3.3 Chat (`chat`)

- **Channels.** Configured in `chat.channels`: an id, aliases, a format, a permission and one default channel. `global` and `staff` always exist. A player writes in one channel and reads every channel they may use. Other modules can provide their own channels (the team chat does).
- **Formatting for players.** What a player types is read only as far as their permissions allow: colours, formats, gradients, hover text, click tags (open a link, suggest a command, copy text, never run a command), links and emojis.
- **Every line starts with the sender's head**, then prank level, rank, name, emblems and the message. Pointing at a part shows a tooltip; clicking the head opens their web profile, clicking the name opens their profile in the game.
- **Ranks.** A LuckPerms group is a rank. Its prefix is the text; its `rank_icon`, `rank_title` and `rank_description` meta set the picture and the tooltip. Creating a rank needs no mod update.
- **Nicknames.** Display only. The real name stays in auth, the whitelist, logs and hover text. A nickname can stand for the player in every command argument.
- **System messages.** Join, first join, leave, death and advancement messages are dressed like chat lines. Each can be turned off.
- **Mentions and private-message pings.** A player's name written in a line is coloured for them and plays a soft sound, with a cooldown. The sound can be turned off in the profile.
- **AFK.** After a configurable time without activity, or with `/afk`, a player's rank shows in a configurable colour. Going away and coming back can be announced.
- **Ignoring.** `/ignore` hides what a person says, in the game, in Discord or both, without telling them. Staff cannot be ignored.
- **Shared coordinates.** `/sharecoordinates`, `/nethercoords`, `/copycoords`, the totem alert.
- **Tab list and name tags.** The tab list name and the name above a head are built by the mod so images show in them.
- **Server list text.** The motd is built from the messages file and kept current.

| Command | Who | What it does |
|---|---|---|
| `/chat <channel>`, `/ac`, `/sc` | Everyone (staff channel: staff) | Pick the channel you write in, or send to global or staff once. |
| `/msg`, `/tell`, `/w`, `/me` | Everyone | The game's commands, rewired to the chat module. |
| `/reply`, `/r` | Everyone | Answer the last player you exchanged a private message with. |
| `/afk` | Everyone | Mark yourself away, or back. |
| `/ignore [global\|discord\|minecraft] <player> [all\|chat\|private]`, `/ignore list`, `/ignore remove <player>` | Everyone | Manage who you ignore. |
| `/nick`, `/realname` | Administrators, game masters | Change a nickname, or show who has one. |
| `/sudo <player> <text>` | Administrators | Make a player run a command or say a message, with their own permissions and never above the sender's level. |
| `/sharecoordinates [player]` | Everyone | Tell everyone, or one player, where you are. Aliases `/c`, `/coords`. |
| `/nethercoords [x z]` | Everyone | Convert a position between the Overworld and the Nether. Alias `/nc`. |
| `/copycoords` | Everyone | Copy your block coordinates. Alias `/cc`. |

### 3.4 Profiles, emblems and prank levels (`profile`)

- **Profile.** `/profile` (alias `/perfil`) opens a player's profile: model, rank, name, nationality, chosen emblems, pronouns, birthday, description, team, prank level, play time, deaths, base and, when shared, current location.
- **Data from the Panita API.** Profiles are read from the Panita API with a service key, cached, and refreshed only when older than `profile.cacheSeconds`. The mod never writes to the API.
- **Emblems.** A player shows up to `profile.loreMax` emblems next to their name; unfilled places show a small stand-in. Emblems have a text look for players without the companion.
- **Prank levels.** Every player shows exactly one level before their rank, from the list in `profile.pranks`. Changes wait `profile.prankCooldownSeconds` and are announced to everyone and to Discord. A level can be restricted to named players.
- **Personal settings.** Pronouns, description, base, location sharing and the sound of mentions are the mod's own data, never sent to the API.
- **Locator bar.** A player who hides their location is removed from the locator bar in both directions: they are not shown to others and do not see others. This is server-side, so it works for vanilla clients.

| Command | Who | What it does |
|---|---|---|
| `/profile`, `/profile view <player>`, `/profile edit` | Everyone | Open a profile, or edit your own. |
| `/profile refresh`, `/profile refresh <player>`, `/profile refresh all` | Everyone, game masters, administrators | Refresh from the API. |
| `/prank`, `/prank set <level>` | Everyone | List or change your prank level. |

### 3.5 Teams (`team`)

Teams are made by staff: an id, a name, a description, a colour, a prank level, an Overworld base and players. A player is in at most one team.

- **Staff tools.** `/staff team ...` and the **Equipos** section of the staff menu do the same thing through the same service.
- **Viewing.** Any player can run `/teams` (alias `/equipos`) or `/teams view <team>`. The screen shows the emblem, description, prank level, base and players, who open their profiles.
- **Team chat.** `/tc <message>` sends one message; `/chat team` switches channel. It reaches only teammates and the console, never Discord. Teammates hear a soft sound, at most once per `team.chat.pingCooldownSeconds`.
- **Emblems.** A team's emblem is a local emblem of the website with the id `team.emblemPrefix` plus the team id. The mod shows it only to players in the team. A team with no image shows a bundled banner.
- **Bases.** A base is shown in both dimensions: clicking it swaps between the Overworld position and its Nether equivalent.

| Command | Who | What it does |
|---|---|---|
| `/staff team list`, `info`, `create`, `delete`, `add`, `remove`, `set name\|description\|color\|prank\|base` | Game masters | Manage teams. |
| `/teams`, `/teams view <team>` | Everyone | Look at teams. |
| `/tc <message>` | Team members | Write to your team. |

### 3.6 Staff tools (`staff`)

- **Staff menu.** `/staff` (key U on the client) opens a menu whose cards are only shown to players who may run the matching command. Other modules add cards to it.
- **Staff mode.** `/staff mode` puts away the inventory, attributes, effects, health, food, experience and position of a staff member and gives them creative with an empty inventory; running it again gives everything back in survival, where they stood. The backup is saved with the player, so it survives a crash of the server.
- **Saved coordinates.** `/staff coords save`, `tp`, `remove`: named places with an icon, shared by all staff, with a menu to browse and reorder them.
- **Saved items.** `/staff item save`, `info`, `remove`: items kept with every component exactly, given back as copies. The menu also hands out the staff wands.
- **Death inventory restore.** `/staff invrestore` keeps a record of each death (inventory, location, cause) and gives it back.
- **Staff wands.** Five items that act when a staff member hits a player with them: a blaze rod toggles the voice chat mute, a bone toggles survival and adventure mode, a breeze rod toggles the player's PvP, a nether star takes back everything the wands did, and a stick teleports the player to a configured place.
- **Statistics.** `/stat <statistic> <set\|add\|remove> <players> <amount>` (administrators) changes a statistic of players online or not.

### 3.7 Moderation (`moderation`)

- **Kick.** The game's `/kick`, with the kick screen showing the mod prefix and the reason.
- **Ban.** `/ban <player> [time|permanent] [reason]` (administrators) writes to the game's own ban list, so `/pardon` and `/banlist` keep working. The time is a span such as `1w1d1m1s`. The ban screen shows how long is left and the reason, and appears every time the player tries to join.
- **Mute.** `/mute <player> [time|permanent] [reason]` and `/unmute <player>` (administrators). A muted player cannot write in channels, use `/me` or send private messages, and their lines never reach Discord.
- **Voice chat.** `/enriquecraft voicechat mute|unmute <player|all>` changes the permission a voice chat mod checks, through LuckPerms commands. No voice chat mod is a dependency.
- **Blocked client mods.** A client that announces a channel listed in `moderation.clientMods.blockedChannels` (by default the map mods that reveal the world id) is kicked. This is best effort.

### 3.8 Link (`link`)

Keeps the whitelist in step with the Panita accounts. It only reads `GET /v1/mod/players` of the Panita API with a service key. It adds, replaces, renames and removes entries it manages, never touches entries staff added by hand, and refuses a list that would remove more than `link.maxRemovalPercent` of the previous players. Premium names are resolved through Mojang on a worker thread. A sync runs at startup, on `/enriquecraft reload`, on `/whitelist reload` and on demand; there is no timer.

| Command | Who | What it does |
|---|---|---|
| `/link sync` | Administrators | Sync the whitelist now. |
| `/link status` | Game masters | Last result, and whether a key was found. |

### 3.9 Discord bridge (`discord`)

The mod never talks to Discord. The Panita Bot is the only Discord client; the mod keeps one authenticated WebSocket to it and exchanges small JSON frames. There is no Discord library and no Discord token in the mod.

- **Chat both ways.** Lines from the game go to Discord channels, and Discord lines are delivered to the game as plain text with the member's head, Discord rank, linked Minecraft name, emblems and, for replies, whose message they answer. Lines from Discord never go back out.
- **Events.** Joins, leaves, deaths, advancements, first joins, AFK, shared coordinates, Xaero waypoints and totem saves are reported when the bot offers the matching feature.
- **Queries.** The bot can ask for the player list, TPS, status and a player card.
- **Images.** Images posted in Discord show as `[name] (Link)`. Clicking runs `/imagen`, which shows the picture on a map held by the player (animated pictures play) without adding anything to their inventory. With the companion, the same label shows a preview on hover and a viewer on click.
- **Emojis and stickers.** Custom Discord emojis appear as pictures, animated ones included. Stickers show as images.
- **Screenshot sharing.** With the companion, a player can share a screenshot to Discord and the game chat. The server validates and re-encodes it before uploading.
- **Mentions.** A sender with the right permission can ping linked members with `@name`.
- **Connection.** Reconnects by itself with a growing wait, never blocks the server, and holds a few lines while the line is down.
- **Vanish.** With the optional Vanish mod, a player who vanishes is reported as leaving.

| Command | Who | What it does |
|---|---|---|
| `/discord status` | Game masters | Connection state, and whether a key was found. |
| `/discord reconnect` | Administrators | Reconnect to the bot now. |
| `/imagen <token>` | Everyone (internal) | Opens an image the server put in the chat. It accepts only a token the server issued. |

### 3.10 Update notice

A player whose client companion is older than the server's release gets one chat line per connection, after the PIN, telling them a newer release is out. Clients from 2.0.1 on report their exact version. Older ones are shown as the newest release that speaks their protocol. `chat.updateNotice.enabled` turns it off and the text is in the messages file.

### 3.11 Recipes

A data pack inside the server jar adds invisible item frames: an item frame (or glow item frame) and a glass pane, shapeless. A vanilla client crafts them like any recipe.

---

## 4. Client companion features

The client companion adds enhancements only. It never changes game rules, and on a server without the mod it does nothing.

### Screens

- **Server-described screens.** Menus, forms and lists are drawn as the companion's own screens: panels with a title, header buttons, grids, cards, scrolling areas, dropdowns, text fields, multi-line text areas and toggles. Screens grow from the previous panel's shape instead of popping, fit the window, and shrink their content when the window is small.
- **Drag and drop.** Lists that staff can arrange are reordered by dragging; the dragged item follows the mouse and the rest glide into place.
- **PIN pad.** A keypad screen for players on the PIN screen, with the keyboard mapped to the keys and a shake when a PIN is wrong.
- **Profile.** The profile shows a 3D model of the player, turnable by dragging, with emblem tiles, columns of fields, and an edit view.
- **Team screen**, **staff menu**, **coordinates**, **items** and **death** screens.

### Pictures inside text

- Ranks, emblems, emojis and the Discord icon are drawn as images inside chat, the tab list and name tags. Images are fetched only from fixed trusted hosts and cached.
- Animated emojis and stickers play while they are on screen, with a cap on how many play at once.
- A bundled picture is drawn for a team with no emblem image.

### Chat

- **Emoji picker.** A button above the chat input opens a panel with the custom emojis of the Discord server. Pictures are loaded when the list arrives, so the button already shows one the first time the chat opens. While nothing is ready the panel says `Cargando emojis...`. Picking one writes `:name:` in your message.
- **Discord images.** Pointing at an image label shows a preview under it; clicking opens a viewer.
- **Clipboard.** `/copycoords` puts the coordinates straight in your clipboard.
- **Name tags.** The name above a head is hidden when you hide the HUD with F1.

### Screenshots

- A `[Compartir]` button on the game's screenshot line, and a key to share the newest screenshot even when another mod replaces that line. The share screen shows the picture and a caption, offers a copy button and warns that a screenshot may show coordinates, chat and other players. Nothing is sent before you press share.

### Keys

All keys are rebindable under the Enriquecraft category in the controls. They only run a server command, so the server still decides what you may do.

| Default key | Action |
|---|---|
| U | Open the staff menu (`/staff`). |
| Enter | Open your profile (`/perfil`). |
| G | Share the last screenshot. |

### Client settings

`config/enriquecraft-client.properties` is read when you join a server. Missing keys mean the default, `true`.

```properties
# Pictures of Discord images in chat (preview on hover, viewer on click).
# false: the label opens the image on a map, like for a vanilla client.
chatImages=true

# The emoji button above the chat input.
emojiPicker=true
```

### Bundled assets

The Poppins SemiBold font (screen titles, SIL Open Font License, its license file ships next to it), the Panita Bot icon, and the team banner picture. The last two are the owner's own artwork.

---

## 5. Setup

### Requirements

- Java 25.
- Minecraft 26.3 or 26.4 with **Fabric Loader 0.19.5 or newer**.
- **Fabric API** for your Minecraft version. The mod uses its permission API (`fabric-permission-api-v1`), so no separate permissions library is needed.
- The Placeholder API is bundled inside the server jar.

Optional, never required:

| Mod | Used for |
|---|---|
| LuckPerms (Fabric) | Permissions, ranks and prefixes. The mod works with any mod that answers Fabric's permission API. |
| Vanish | A vanished player is reported to Discord as leaving. |
| SkinsRestorer | Skins; the mod shows whatever skin is on the player's profile. |
| A voice chat mod | `/enriquecraft voicechat` changes the permission such a mod checks. |
| A tab list mod (TAB) | The mod builds the tab list itself; if you use one, remove its tab name settings. |

### Install the server

1. Install a Fabric server for Minecraft 26.3 or 26.4, and put Fabric API in `mods/`.
2. Put `enriquecraft-server-<version>.jar` in `mods/`. Do not put the client jar there.
3. In `server.properties` set `online-mode=false`. The mod authenticates premium players itself, per connection, and PIN players with their PIN. Turn the whitelist on (`white-list=true`): it decides which players are premium and which use a PIN.
4. Start the server once. It creates:
   - `config/enriquecraft.json5`: the settings.
   - `config/enriquecraft-messages.json5`: every player-visible text.
   - `config/enriquecraft-auth.key`: the secret mixed into PIN hashes. **Back it up and never delete or regenerate it**, or every PIN stops working.
   - `<world>/enriquecraft/`: the data files.
5. Add players with `/whitelist add <name> cracked` (PIN account) or `/whitelist add <name> premium` (Microsoft account).

### Connect the Panita API (optional)

The link and profile modules read the Panita API.

1. Put the service key in `config/enriquecraft-link.key` (one line), or in the environment variable `ENRIQUECRAFT_LINK_API_KEY`. The key is never stored in `enriquecraft.json5` and is never logged or shown; `/link status` only says whether one was found.
2. Check `link.apiUrl` (default `https://api.panitacraft.com`) and `profile.editionId`.
3. Run `/link sync`. Without a key the mod does nothing with the API and says so once in the console.

Set `link.autoFetch` to `false` to make the mod read the API only on `/link sync`, `/profile refresh` and `/profile refresh all`.

### Connect the Discord bridge (optional)

1. Set `discord.url` to the bot's address (`wss://...`, or `ws://` for localhost only). An empty value keeps the module off.
2. Put the bridge key in `config/enriquecraft-discord.key` (one line), or in the environment variable `ENRIQUECRAFT_BRIDGE_KEY`. Each server needs a key of its own: the bot keeps one mod connection per key, and two servers sharing one key take the line from each other.
3. Run `/enriquecraft reload`, then `/discord status`.

### Install the client companion

1. Install Fabric Loader and Fabric API for your Minecraft version.
2. Put `enriquecraft-client-<version>.jar` in your `mods/` folder, or install it through the Panita Client.
3. Join the server. If the server runs the mod, your screens and pictures upgrade automatically; otherwise nothing changes.

Players without the companion need nothing. They join with a vanilla client and get chat, titles, dialogs and chests.

---

## 6. Configuration

### Files

| File | What it holds |
|---|---|
| `config/enriquecraft.json5` | Every setting, one top-level section per module. |
| `config/enriquecraft-messages.json5` | Every player-visible text, one section per module. |
| `config/enriquecraft-backups/` | A copy of a config file made before it is rewritten to add new settings (the newest 10 of each are kept). |
| `config/enriquecraft-auth.key` | The PIN pepper. Secret. |
| `config/enriquecraft-link.key` | The Panita API service key. Secret. Or `ENRIQUECRAFT_LINK_API_KEY`. |
| `config/enriquecraft-discord.key` | The bridge key. Secret. Or `ENRIQUECRAFT_BRIDGE_KEY`. |
| `config/enriquecraft-client.properties` | The player's own choices (client side). |
| `<world>/enriquecraft/*.snbt` | Data: `teams`, `mutes`, `coordinates`, `custom_items`, `chat_profiles`, `ignores`, `known_skins`, `linked_players`, `profile_cache`, `profile_details`, `emblem_selections` and `wand_effects`. |

### How the config file behaves

- It is JSON5: comments (`//`, `/* */`) are accepted when reading. Trailing commas in objects are not.
- A missing key is added to the file with its comment and default. A value that is missing, has the wrong type or breaks its rule uses the default and is reported.
- Keys nobody declares are kept and reported. A new default never replaces a value already in the file.
- A file that cannot be parsed is never overwritten: startup uses the defaults, and a reload keeps the previous values.
- Before the file is rewritten to add settings, the previous file is copied to `config/enriquecraft-backups/`.
- `/enriquecraft reload` reloads this file and the messages file. Text about config problems is in Spanish and lists only paths; the reasons are in English in the console.

Example:

```json5
{
  "auth": {
    "pin": { "length": 4, "maxAttempts": 3, "timeoutSeconds": 60 },
    "session": { "hours": 24 }
  },
  "chat": {
    "afk": { "enabled": true, "timeoutSeconds": 300 },
    "updateNotice": { "enabled": true }
  },
  "discord": {
    "url": "wss://bot.example.com/minecraft"
  }
}
```

### Settings by module

Defaults are shown where they are short; the file carries a comment for every setting, with its rule.

**`auth`**

| Setting | Meaning |
|---|---|
| `staffOnly.enabled`, `staffOnly.players` | Refuse everyone except the listed names, before any other check. Default off. |
| `pin.length` | Digits in a PIN, 4 to 6. Default 4. |
| `pin.maxAttempts` | Wrong PINs before a kick. Default 3. |
| `pin.timeoutSeconds` | Time to enter the PIN. Default 60. |
| `pin.spectatorWhileWaiting`, `pin.introSeconds` | Spectator mode while waiting, and how long a non-companion client sees the explanation before the chest. |
| `session.hours` | How long a login is remembered. Default 24. |
| `lockout.kicksBeforeBlock`, `lockout.windowSeconds`, `lockout.blockSeconds` | Kicks within a window that block an address, and for how long. Defaults 3, 600, 900. |
| `premiumLookup.cacheMinutes`, `premiumLookup.maxRequestsPerTenMinutes` | Cache and rate limit for Mojang lookups of unlisted names. |

**`chat`**

| Setting | Meaning |
|---|---|
| `channels` | The channels: id, aliases, format, permission, and the default. |
| `emojis` | Table of trigger to replacement (tags allowed). |
| `heads` | The sender's head at the start of a line. |
| `rankIconMeta`, `rankTitleMeta`, `rankDescriptionMeta` | The LuckPerms meta keys for a rank's picture, title and description. |
| `tooltipWidth` | Characters per line in tooltips. Default 40. |
| `nickname.minLength`, `.maxLength`, `.cooldownSeconds` | Nickname rules. Cooldown default 300. |
| `tabList.enabled`, `nameTag.enabled` | Build the tab list name and the name above heads. The name tag is off by default. |
| `afk.enabled`, `.announceAway`, `.announceBack`, `.timeoutSeconds`, `.color` | AFK. Timeout default 300. |
| `mentions.*`, `privateMessages.*` | Colour, sound and cooldown (defaults 10 and 5 seconds). |
| `ignore.maxPerPlayer` | Most people one player can ignore. Default 50. |
| `events.join.enabled`, `.firstJoin`, `.leave`, `.death`, `.advancement` | Show or hide each system message. |
| `welcome.enabled`, `updateNotice.enabled`, `motd.enabled` | The welcome message, the outdated-client notice, the server list text. |
| `shareCoordinates.*`, `totemAlert.*` | Enable and sounds. |

**`profile`**

| Setting | Meaning |
|---|---|
| `editionId` | Which emblems this server shows. |
| `pranks` | The prank levels, lowest first: id, title, description, text look, image and optional named players. |
| `prankCooldownSeconds` | Wait between prank changes. Default 7 days. |
| `loreMax` | Emblems a player may show. Default 3. |
| `refreshCooldownSeconds`, `cacheSeconds` | Wait between refreshes, and how long a read is kept. Defaults 60 and 1800. |
| `looks`, `categoryLooks` | How an emblem looks to a player with only text. |
| `emptyEmblemImage`, `nationalityPrefix`, `tooltipWidth` | The stand-in for an empty place, the nationality emblem prefix, tooltip width. |

**`link`**

| Setting | Meaning |
|---|---|
| `apiUrl` | The Panita API. Default `https://api.panitacraft.com`. |
| `autoFetch` | Let the mod read the API by itself. Default true. |
| `requestTimeoutSeconds` | Default 10. |
| `maxRemovalPercent` | Refuse a list that removes more than this share of the previous players. Default 50. |

**`discord`**

| Setting | Meaning |
|---|---|
| `enabled`, `url` | The bridge. An empty URL keeps it off. |
| `deliveryPrefix` | How the Discord rank in a game line is written. |
| `showReplies`, `showEmojis`, `emojiPicker`, `reportAfk` | Features the mod announces to the bot. |
| `mediaEnabled`, `mediaHosts` | Images from Discord and the hosts they may come from. |
| `mediaMapSeconds`, `mediaCooldownSeconds`, `mediaAnimate`, `mediaDither` | How the map view behaves. |
| `shareEnabled`, `sharePerMinute` | Screenshot sharing and its rate limit. |

**`moderation`**: `voiceChat.group`, `voiceChat.speakPermission`, `clientMods.enabled`, `clientMods.blockedChannels`.

**`staff`**: `deathRecords.maxPerPlayer`, `wands.cooldownSeconds`, `wands.loreWidth`, `wands.playSound`, `wands.sound.*`, and the teleport wand's target `wands.teleport.dimension`, `.x`, `.y`, `.z`. The default teleport target is a placeholder and must be set to a safe place.

**`team`**: `emblemPrefix` (default `enrique6_team_`), `chat.playSound`, `chat.sound`, `chat.pingCooldownSeconds` (default 30).

**`core`**: `broadcast.playSound`, `broadcast.sound` (default `minecraft:ui.toast.challenge_complete`).

### The messages file

`config/enriquecraft-messages.json5` lists every text, one section per module and one key per constant (`Pin.ENTER_TITLE` is `pin.enterTitle`). Edit a value and run `/enriquecraft reload`. Texts accept text tags (`<bold>`, `<gradient:...>`) and legacy colour codes (`&c`), and named arguments such as `{player}`. The prefix is `{{PREFIX}}` and `{{SEPARATOR}}`, set once in the `core.variables` group. A changed default in a new version does not replace a value already in the file; to pick up a new default, remove the key.

---

## 7. Permissions and placeholders

### Permission nodes

Every command has a node derived from its path: `enriquecraft.command.<path>`, for example `enriquecraft.command.ban` or `enriquecraft.command.staff.team`. Each command also has a vanilla permission level that applies when no permission mod decides (the tables above list it).

The mod asks Fabric API's permission API, which LuckPerms and other permission mods answer. LuckPerms maps the nodes to the same names, so existing nodes keep working.

Other nodes:

| Node | Allows |
|---|---|
| `enriquecraft.chat.color`, `.format`, `.gradient`, `.hover`, `.click`, `.links`, `.emoji` | What a player's own text may use. |
| `enriquecraft.chat.nick.color`, `.nick.bypass` | Colours in a nickname, and skipping the nickname cooldown. |
| `enriquecraft.chat.ignore.exempt` | Staff who cannot be ignored. |
| `enriquecraft.chat.afk.bypass` | Never shown as AFK. |
| `enriquecraft.staff.wand` | Using the staff wands. |
| `enriquecraft.profile.prank.bypass` | Changing a prank level without the wait. |
| `enriquecraft.profile.refresh.others` | Refreshing another player's profile. |
| `enriquecraft.discord.mention` | Pinging linked members from the game. |

### LuckPerms meta for ranks

| Meta key | Meaning |
|---|---|
| `rank_icon` | The https address of the rank's image (companion clients). |
| `rank_title` | The title in the rank's tooltip. |
| `rank_description` | The description in the rank's tooltip. |

### Placeholder API placeholders

| Placeholder | Value |
|---|---|
| `%enriquecraft:nickname%`, `%enriquecraft:channel%` | The player's nickname and the channel they write in. |
| `%enriquecraft:rank%` | The player's rank, with its image for companion clients. |
| `%enriquecraft:emblems_system%`, `%enriquecraft:emblems_lore%` | The prank level, and the emblems the player chose. |
| `%enriquecraft:rank_text%`, `%enriquecraft:emblems_system_text%`, `%enriquecraft:emblems_lore_text%`, `%enriquecraft:name_text%` | Plain-text variants for tab list mods that print anything but literal text. |

---

## 8. Building, testing and releasing

### Build

```
./gradlew build
```

This builds the three jars, runs the tests and puts the two jars to install in `dist/`.

| Command | What it does |
|---|---|
| `./gradlew build` | Build, test and collect the jars in `dist/`. |
| `./gradlew compileJava` | A quick compile check. |
| `./gradlew :server:runServer` | Run a dev server (the server jar does not run in a singleplayer world). |
| `./gradlew :client:runClient` | Run a dev client. |

The code is compiled against Minecraft 26.3 and must also compile against 26.4:

```
./gradlew compileJava -Pminecraft_version=26.4 -Pfabric_version=<the 26.4 Fabric API build>
```

Versions live in `gradle.properties`: `minecraft_version`, `minecraft_version_next`, `fabric_version`, `loader_version`, `placeholder_api_version` and the mod version.

### Tests

Logic that does not need the game (config, codecs, commands, rankings) has JUnit 5 tests in `server/src/test`. Anything that needs a real player is checked on a dev server. A change that compiles the same but is called differently in 26.4 only shows at runtime, so a jar is also run on 26.4 before a release.

### Versioning and releases

- `mod_version` follows Semantic Versioning and names the jars. A branch bumps it before it is pushed: patch for fixes, minor for features, major for breaking changes.
- `NetworkProtocol.VERSION` is a separate number for the client and server handshake.
- When a version reaches `master`, the release workflow (`.github/workflows/release.yml`) builds the jars and publishes a GitHub release `vX.Y.Z` with `enriquecraft-server` and `enriquecraft-client` attached. A push without a new version releases nothing.
- Commits follow Conventional Commits with the area first: `chat, feat: add /afk`.

### Compatibility with two Minecraft versions

What differs between 26.3 and 26.4 is written twice, in `compat-263` and `compat-264`, behind the interfaces `ServerCompat` and `ClientCompat`, which pick the implementation when first used. Mixins for one version are named `...Since264` or `...Until264` and applied only there. Code of the mod never branches on the version.

---

## 9. Project documents

- `AGENTS.md`: the source of truth for how work is done here, with the full architecture and the rules of every module.
- `docs/`: design plans for the auth, chat, link, Discord bridge and media modules, and the API requirements.
- `LICENSE.txt`: license.
