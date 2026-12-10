# Open Parties and Claims - Team Claims fork

A fork of [Open Parties and Claims](https://github.com/thexaero/open-parties-and-claims)
v0.32.7 by Xaero96 (the `1.21` branch), licensed under LGPL-3.0-only, adding a "Team Claims" layer on top
of the original party/claims system.

Supported: Minecraft 1.21.1 on **Fabric** (Fabric Loader 0.14 or newer, Fabric API and Forge Config API Port) and on
**NeoForge** (21.1.x). The mod id is still `openpartiesandclaims`, so it replaces the original mod; it cannot be
installed next to it. Install it on the server and on every client. FTB Teams is optional (see "FTB Teams sync").

## Updating from 1.7.x

Version 1.7.2 changes only claims admin mode (`/oclaims admin-mode`) and adds an **Act as** section to the Admin page of
the hub, and lets the PvP switch work with pvp=false in server.properties (new server option `pvpOverridesServerProperty`,
default true). No save or network change (7001); see "Claims admin mode". Updating from 1.7.0 or 1.7.1 needs nothing
else; update the server and the clients together to get the new buttons.

## Updating from 1.6.x

Version 1.7.0 adds a PvP switch per player and duels between members of the same party. It is still based on Open
Parties and Claims 0.32.7. See "PvP switch and party duels".

* **Behaviour change: members of the same party can no longer hurt each other** (melee, projectiles, harmful potions,
  tamed pets), except in a duel. Set `partyMemberDamage = true` in `openpartiesandclaims-teamclaims-server.toml` to
  allow it again (still only when both have PvP on). Allies are not affected.
* **PvP is on for everybody by default** (`pvpDefaultEnabled = true`), so damage between players who are not in the same
  party works as before until a player turns it off with `/pvp off` or the hub.
* **New server options** `pvpDefaultEnabled`, `pvpToggleAllowed`, `pvpToggleCombatCooldownSeconds`, `partyMemberDamage`
  and `duelRequestTimeoutSeconds`; they are added to the existing Team Claims server config at the next start.
* **Update the server and every client together.** The network version (7001) is unchanged, but the server sends a new
  packet (id 114) with the player's PvP state for the hub. Mixing 1.6.x and 1.7.0 was not tested.
* The PvP switches are saved per world (saved data `opacteamclaims_pvp`). Going back to 1.6.x ignores them.

## Updating from 1.5.0

Version 1.6.0 adds a colour picker for the claim colour and a claim opacity. It is still based on Open Parties and Claims
0.32.7. See "Claim colour and opacity".

* **New player config option `claims.opacity`** (0 to 100 %, default 100 %), with the same main config, sub-config,
  team and permission rules as `claims.color`. `claims.color`, its text field and the commands work as before; a colour
  saved with 8 digits (for example `FFRRGGBB`) is kept as it is and drawn as in 1.5.0, at 100 %.
* **Existing worlds:** on the first start with 1.6.0, `"claims.opacity"` is added once to the server config lists
  `playerConfigurablePlayerConfigOptions` and `opConfigurablePlayerConfigOptions` (in `openpartiesandclaims-server.toml`)
  wherever `"claims.color"` is in that list.
* **New world with an existing server config:** a new world started with an `openpartiesandclaims-server.toml` from
  1.5.0 (for example the one of an existing server or a modpack) does not get that change. Add `"claims.opacity"` by hand
  to `playerConfigurablePlayerConfigOptions`, next to `"claims.color"` (and to `opConfigurablePlayerConfigOptions` if
  `"claims.color"` is there). Otherwise players cannot change their opacity.
* **The network version (7001) and the packets of 1.5.0 are unchanged;** the opacity is only sent where both sides have
  1.6.0. A 1.5.0 client on a 1.6.0 server sees all claims and colours as before, at 100 %. A 1.6.0 client on a 1.5.0
  server shows no opacity option, and all claims are drawn at 100 %. Update the server and the clients anyway: only
  1.6.0 on both sides has the opacity.
* **Xaero's maps:** the opacity is shown on Xaero's World Map 1.47.0 and Xaero's Minimap 26.6.0 (Fabric and NeoForge).
  Other versions of these maps work as before but draw every claim at 100 %, and the log has one warning per such map.
  Map editions with another mod id (for example Fair-Play Minimap) draw every claim at 100 % without a warning.
* Going back to 1.5.0 was not tested with saved opacity values. Keep a backup of the world and the configs.

## Updating from 1.4.0

Version 1.5.0 makes the hub the single OPAC menu and adds entries and a button for Xaero's World Map (Fabric). It is still
based on Open Parties and Claims 0.32.7. Everything new is on the client; nothing about the world or the network changed.

* **No world or protocol change.** The network version (7001), the NeoForge protocol version (`1.11.0-teamclaims.1`) and
  the packets are the same as in 1.4.0, and claims, parties, team files and configs load as they are. The server
  defaults (OPAC's and the Team Claims server config) are unchanged, and existing configs keep their values. Update the
  clients and the server anyway: only a 1.5.0 client has the new pages, entries and options.
* **New client config.** The first start of a 1.5.0 client creates `config/openpartiesandclaims-teamclaims-client.toml`
  (World Map button on or off and its place, the zoom the Claims map starts with). See "Client config"; it is also
  editable on the Settings page of the hub.
* **The old OPAC menu is replaced by the hub.** The OPAC menu key (apostrophe), **P** and the OPAC button of Xaero's World Map
  all open the hub, and its pages hold what the old main menu and config menu had; the detailed config screens got
  groups, a search box and a reset-to-default button. There are no new key bindings and nothing is lost from your key
  settings. See "Hub (P)" and "Config screens".
* **Claims map:** the Claims page shows the terrain, has three zoom steps, borders and a category for allies.
* **Team page:** the convert radius button goes up to 16 (the server option `convertMaxRadius`, 4 by default, still
  limits it).
* **Fabric only:** with Xaero's World Map 1.47.0, the right-click menu of the map has **Claim as Team**, **Claim as
  Private**, a switch for the claim mode and **Open claims menu**, and the map has a button with the claim mode and the
  claims used. See "Xaero's World Map". NeoForge builds are the same without it.
* **Going back to 1.4.0:** put the 1.4.0 jar back (the file of 1.4.0 on CurseForge, or build the tag `v1.4.0` of
  the repository with `gradlew.bat :Fabric:build :NeoForge:build`). Because nothing changed in the world or the network,
  no conversion is needed, and 1.4.0 ignores the client toml, which you can delete.
* Coming from 1.3.0 or older? "Updating from 1.3.0" and the sections after it apply to you as well.

## Updating from 1.3.0

Version 1.4.0 adds the hub screen on the **P** key (see "Hub (P)"), an admin menu for server owners (see "Admin menu")
and a per-team bonus for team claims and team forceloads. It is still based on Open Parties and Claims 0.32.7.

* **Update the server and every client together.** The network version changed (7 to 7001, the fork's revision on top of
  upstream's 7; the NeoForge protocol version is now `1.11.0-teamclaims.1`) and ten new packets (ids 104-113) belong to
  the hub and the admin menu. A 1.3.0 client cannot join a 1.4.0 server and a 1.4.0 client cannot join a 1.3.0 server:
  the login is refused.
* **Existing worlds load as they are.** Nothing is unclaimed by the update. The team JSON files get the optional fields
  `bonusClaims` and `bonusForceloads` only for teams that have a bonus; a file without them means a bonus of 0.
* **The hub key is P.** The party screen (key **O**, "Open Party Menu") is now the Party tab of the hub, and the hub has
  a new key binding, "Open Parties and Claims Hub", default **P**. A new binding means everybody gets P, also players
  who had rebound or kept O; a rebinding of the old key is lost. P is also vanilla's "Social Interactions" key: while both
  are on P, P opens the hub; rebind Social Interactions in Minecraft's Controls to use it.
* **Fixed:** in the party screen the member rows no longer move when a rank changes (they were sorted by rank, so the
  row you had just clicked jumped to another place). The rows are now ordered by owner, then name.
* **Servers that do not use the new features see no change:** the Admin tab and `/teamclaims bonus` are only for
  permission level 2 or the permission node `xaero.pac_admin_menu`, and a team without a bonus behaves as in 1.3.0.
* Coming from 1.2.0 or older? "Updating from 1.2.0" and "Updating from 1.1.0" apply to you as well.

## Updating from 1.2.0

Version 1.3.0 is based on Open Parties and Claims 0.32.7 (1.2.0 was based on 0.31.6) and contains everything of
upstream's changes in between. The reason for the update: Xaero's World Map 1.47.0 (and Xaero's Minimap 26.6.0) call
OPAC API that upstream added in 0.32.x. With 1.2.0 installed, every right-click on the world map crashed the client with
`NoSuchMethodError ... IClientClaimsManagerAPI.usingAnchorBasedClaiming()`. The new part of upstream is anchor-based
claiming (see "Anchor-based claiming and team claims"); it is off by default.

* **Update the server and every client together.** Upstream raised its network version (6 to 7; the NeoForge protocol
  version went from 1.10.0 to 1.11.0), and the four packets of the party screen moved to new ids (50-53 to 100-103,
  id 50 now belongs to upstream's anchors packet). A 1.2.0 client cannot join a 1.3.0 server and a 1.3.0 client cannot
  join a 1.2.0 server.
* **Existing worlds load as they are.** Claims, team claims, parties, player and team configs, the team config files
  under `<world>/data/opacteamclaims/` and the saved data `opacteamclaims_data` are kept, and nothing is unclaimed by the
  update. Upstream's claim files get an empty list of anchors the next time they are saved.
* **Make a backup first.** Going back to 1.2.0 after 1.3.0 has run on a world is not supported.
* **New server options.** The options of upstream's anchor-based claiming appear in OPAC's server config
  (`openpartiesandclaims-server.toml`) with upstream's defaults, `anchorBasedClaiming` being `false`. The Team Claims
  server config (`openpartiesandclaims-teamclaims-server.toml`) has one new option, `overLimitEnforcement`, which
  defaults to `true` (the 1.2.0 behaviour); `false` lets a team above its limit keep everything, see "Over the limit".
* **While `anchorBasedClaiming` is off and `overLimitEnforcement` is `true`, Team Claims behaves exactly as in 1.2.0:**
  the separate budgets, the limits, the over-limit unclaim after the grace period, the FTB Teams sync, the party screen
  and its key.
* **If you turn anchors on,** claiming works differently for everybody, team claims included: read "Anchor-based
  claiming and team claims" first.
* Coming from 1.1.0 or older? "Updating from 1.1.0" applies to you as well, in particular the team claim limit of
  single-member teams.

## Updating from 1.1.0

Version 1.2.0 splits the claim budget (see "Claim budgets"). World data, claims, parties and team configs load
unchanged, but one thing needs your attention before you update a server:

* **A team with a single member has a team claim limit of 0** with the default `teamClaimsMinMembers = 2`. When the
  1.2.0 server starts, every such team that has team claims is over its limit: its members get the warning (at their
  next login if they are offline) and, after the grace period (`overLimitGraceHours`, 7 days by default, counted in
  real time, also while the server is off), the newest team claims are unclaimed, until none are left. Same for team
  forceloads. A team of two or more members is checked the same way against the new limits (the 1.1.0 budget was
  measured differently), so it is only affected if it has more team claims or team forceloads than they allow.
* The ways out, before the deadline: a second member joins the party, the members turn the team claims into private
  claims with `/teamclaims convert topersonal` (they have to fit into the players' own claim limit), they unclaim what
  they do not need, or you lower `teamClaimsMinMembers` (for example to `1`) in the Team Claims server config.
* **Update the server and every client together.** The party screen and the budget numbers use new packets, so a 1.1.0
  client with a 1.2.0 server (or the other way round) is not a supported mix.
* On the first start the new options of the Team Claims server config are added with their defaults (see "Server
  config"). The FTB Teams sync does nothing unless FTB Teams is installed.

## Team Claims behaviour notes

**Forceloads.** A team's forceloaded chunks stay loaded while any member of the team is online. After the last member
left they are released right away, or after `forceloadGraceMinutes` (see "Server config"). Team forceloads behave like
OPAC's own: forceloaded chunks get random ticks and natural spawning, and a dimension holding them keeps ticking
without players.

**Membership changes.** Joining, leaving, kicking, ownership changes and removing a party are handled by events and
take effect at the end of the same server tick, so even a member who joins and leaves again within a moment is not
missed.

**Going back to stock OPAC.** Team sub-configs are called `team_<name>`. Stock OPAC 0.32.7 only accepts sub-config ids
of up to 16 characters (`PlayerConfig.isValidSubId`; this fork lifts that limit for `team_*` ids, up to 100), so a team
sub-config fits only when the name takes at most 11 characters (an id made unique with a suffix is longer). Those keep working in stock as ordinary sub-configs.
Stock does not load a longer one (`PlayerConfig.createSubConfig` refuses it, its file is silently left unused), and the
claims that used it become ordinary claims of the claimer's main config when stock loads them
(`PlayerClaimInfoManagerIO.onObjectLoad`), with their forceload kept. Team sharing, roles and the team budget are gone
in stock either way, and in stock all of a player's claims count against that player's own limit. Back up the world
before going back.

**Team config files.** The team configs are saved off the server thread. A team config file that cannot be read is
not deleted: it is renamed to `<party>.json.corrupt-<timestamp>` in the same folder and the team gets a fresh config.

**Leaving a party.** When a member leaves or is kicked from a party that still exists, every team claim technically
owned by them (the claims they made) is re-assigned to the current party owner (keeping the forceload flag, in every
dimension), so the team keeps its territory. The claims stay team claims, so the team's totals and every player's
private claims are unchanged. What changes is the team limit, which shrinks with the member count: a team that ends up
above it gets the warning described in "Over the limit". It works while the leaver and/or the owner are offline, and
members that left while the server was down are caught up at the next start. The leaver's own private claims stay
theirs.

**`partyOwnedClaims` (upstream's native party claims).** Team Claims works with the server option enabled. Native
party claims are owned by the *party owner's* UUID, so OPAC counts them as the owner's private claims, against the
owner's own limit, in both `player` and `party` claiming mode (those two modes show the same number for the owner).
`claimBonusPerPartyMember` / `claimBonusForPartyOwner` raise that private limit of the owner. Native party claims
never count against the team's budget, and the owner's team claims are not part of the number the party mode shows. A
native party claim made with the owner's `team_*` sub-config is indistinguishable from a team claim of the owner and is
treated as one (it counts against the team budget instead). The server logs one WARN line stating this at start-up
while the option is enabled.

## Claim budgets

Private claims and team claims are two separate budgets. Neither counts against the other.

* **Private claims** are all claims of a player that are not team claims. They count against OPAC's own per-player
  limits only: `maxPlayerClaims` and `maxPlayerClaimForceloads` of the OPAC server config (defaults 500 and 10), plus
  the usual OPAC bonus options and permission-based limits. A team claim never uses up a private claim.
* **Team claims** are the claims made while the team sub-config (`team_<name>`) is the selected sub-claim. They count
  against the team's pool only, whoever of the members made them, and a team claim never uses up anybody's private
  limit. Team forceloads (the forceload of a team claim) count against the team's forceload pool, private forceloads
  against the player's own forceload limit.

The limits of the team pool depend only on the number of members (the owner included, invited players not):

| Option (Team Claims server config) | Default | Meaning |
| --- | --- | --- |
| `teamClaimsMinMembers` | 2 | A team with fewer members has a team claim limit **and** a team forceload limit of 0. |
| `teamClaimsBase` / `teamForceloadsBase` | 500 / 10 | The limit of a team with exactly `teamClaimsMinMembers` members. |
| `teamClaimsPerExtraMember` / `teamForceloadsPerExtraMember` | 25 / 2 | Added for every member beyond `teamClaimsMinMembers`. |

So the team claim limit is `teamClaimsBase + (members - teamClaimsMinMembers) * teamClaimsPerExtraMember`, and the
team forceload limit is `teamForceloadsBase + (members - teamClaimsMinMembers) * teamForceloadsPerExtraMember`. With
the defaults a team of 1 member has 0 team claims and 0 team forceloads, 2 members 500 and 10, 3 members 525 and 12,
4 members 550 and 14. A team at or above a limit can make no new team claims (or team forceloads); the message says
which limit it is and, for a team that is too small, how many members it needs.

**Team bonus (1.4.0).** A server admin can give one team extra team claims and extra team forceloads on top of that
formula, in the admin menu (tab "Teams") or with `/teamclaims bonus`. The limit is then the formula plus the bonus, **also
below `teamClaimsMinMembers`**: a team of one member with a bonus of 100 team claims has a limit of 100. The bonus is
stored in the team JSON (`bonusClaims`, `bonusForceloads`; missing means 0). Lowering a bonus can put a team over its
limit, and "Over the limit" then applies as it does when a member leaves.

The claim counter of OPAC's claim UI and map shows the team's numbers while the team sub-config is the selected
sub-claim, and the player's private numbers otherwise. `/teamclaims info` shows both, `/oclaims about` shows the private
numbers. A team claim is still technically owned by the member who made it (OPAC's data stays compatible); mods that
use the OPAC API still see a player's own team claims in `getClaimCount()`.

## Over the limit

A team is over its limit when it has more team claims than its team claim limit, or more team forceloads than its team
forceload limit (each is tracked separately). That happens when a member leaves or is kicked (the limits shrink with the
member count), when the limits in the Team Claims server config are lowered, and after the update from 1.1.0. Teams
are checked on every membership change, at server start, when a team with a running deadline loses a team claim or
forceload, and once a minute (which is how a changed config is noticed).

* **Warning.** When a team is found over its limit, the deadline starts, `overLimitGraceHours` of real time from now (7
  days by default), and every online member gets a chat message with the number over the limit, the time left and the
  ways out. A member who is offline then gets the message with the time left at every login while the deadline runs.
  While it runs, the online members are reminded once every 24 hours. `/teamclaims info` and the party screen show the
  countdown. During that time the team can make no new team claims.
* **After the deadline** the most recently made team claims are unclaimed until the team is within its limit again,
  newest first (the order in which the chunks became team claims of that team; a hand-over to the owner keeps a claim's
  place). The online members are told how many. The team forceloads work the same way: the forceload of the most
  recently forceloaded team claims is turned off, the claims stay. The claims are handled first, because unclaiming a
  forceloaded team claim also takes a team forceload away. `overLimitGraceHours = 0` removes the excess at the next
  check instead (at the latest a minute later, at once on a membership change). If a claim cannot be changed right
  then (a claim transfer of its owner is running), it is tried again at the next check.
* **A running deadline keeps its end time** when `overLimitGraceHours` is changed.
* **Back within the limit** at any time before: the deadline is cancelled, nothing is removed, and the online members
  are told. (Inviting a member who left back therefore ends the countdown as soon as the larger team is within the
  limit; if the team is over its limit again later, a new full grace period starts.)
* **Ways out:** unclaim team claims (or turn off team forceloads), get more members, turn team claims into private claims
  with `/teamclaims convert topersonal` (they have to fit into the converting player's own limits), or, as the
  admin, raise the limits.

**Keeping everything: `overLimitEnforcement = false`.** With this option off in the Team Claims server config (default
`true`, everything above), a team above its limit simply keeps all its team claims and team forceloads:

* No deadline starts and nothing is ever unclaimed or turned off because of the limit.
* No warnings: no chat messages when a team goes over, no reminders, no message at login, and no countdown in
  `/teamclaims info` or on the party screen. (Both still show the team claims and team forceloads against the limits,
  for example `5 / 3`.)
* **The limits themselves stay.** A team above them can still make no new team claims or team forceloads, with the same
  message as before, until it is back within them. This only stops the removal and the warnings.
* A deadline that is running when you switch the option off (or that is stored in the world) is dropped at the next
  check, within a minute, without a message. Switch the option back on and a team that is still above its limit gets a
  fresh deadline at the next check, the full `overLimitGraceHours` from then, as if it had just gone over.
* The option applies right away, no restart needed.

## Disbanding a party

When a party is removed (the owner disbands it with `/oparties destroy confirm` or the party screen, it expires, an
admin removes it, or it is deleted by the FTB Teams sync), its team claims stop being team claims, because the team
sub-configs go with it, and become private claims of whoever technically owns them (the member who made them, or the
party owner for claims handed over from a member who left). They only stay as far as that player has room in their own
private limit: the oldest team claims are kept, the rest is **unclaimed at once, newest first**. Of the kept claims, the
forceloads that were made first stay forceloaded as far as the player has private forceload room, the others lose their
forceload and stay claimed. Disbanding therefore never turns a team pool into extra private land. It also works for
players who are offline; online players get a chat line with how many claims they kept and how many were unclaimed. The
confirmation of the party screen says: the party will be deleted for all of its members, team claims become private
claims of the members who made them as far as their own claim limit allows, the rest is unclaimed, and this cannot be
undone.

## Anchor-based claiming and team claims

Anchor-based claiming is a feature of upstream OPAC (since 0.32). With the OPAC server option `anchorBasedClaiming`
(default `false`) turned on, a player can only claim chunks within the range of one of their own **claiming anchors**.
The anchors are per player and per dimension. Team Claims does not change that: there is no team pool of anchors, and a
team claim is a claim of the member who makes it, so it obeys that member's anchors.

| Option (OPAC server config) | Default | Meaning |
| --- | --- | --- |
| `anchorBasedClaiming` | `false` | Turns anchor-based claiming on. |
| `maxPlayerClaimingAnchors` | `3` | Anchors a player can have in a dimension. |
| `claimingAnchorRange` | `16` | Chunks in every direction from an anchor (a square) in which the player can claim. |
| `claimingAnchorBonusPerPartyMember` / `claimingAnchorBonusForPartyOwner` | `0.1` / `0` | Extra anchors for party members, like the claim bonus options; they apply with `partyOwnedClaims`. |
| `maxPlayerClaimingAnchorsPermission` / `claimingAnchorRangePermission` | permission nodes | Permission nodes that override the two values above (empty = never check permissions). |

The player config has the options `claims.bonusAnchors` (extra anchors) and `claims.bonusAnchorRange` (extra range).
Anchors are placed and removed with `/oclaims anchor [<x> <z>]` and `/oclaims unanchor [<x> <z>] confirm` (block
coordinates, without them your own position; both also take `in <dimension>`), or with the anchor buttons of the OPAC
menu. An anchor on a chunk that is not claimed yet makes it a **private** claim of the player first, which needs a free
private claim; a chunk the player already owns (a team claim, too) just gets the anchor.

With anchors on, for team claims:

* **Making a team claim** needs an anchor of the member who makes it in range. An anchor of another member does not
  count.
* **Removing an anchor** unclaims the claims of the anchor's owner that are in its range and in no other anchor's
  range. That includes the owner's team claims, whatever rank the team requires to unclaim. Claims of other members are
  never touched.
* **A chunk with an anchor cannot be unclaimed** by anybody, teammates included; the anchor has to be removed first.
  Other team claims are unclaimed as before (every member, unless the team requires a higher rank).
* **When a member leaves** (or is kicked), their team claims go to the party owner only where the owner has an anchor in
  range or receives one with the claim. An anchor on a handed-over claim goes along when the owner has room for another
  anchor in that dimension, an anchor range at least as large as the leaver's, and none of the claims the leaver keeps
  depends on that anchor. Every other team claim stays a private claim of the leaver, with its anchor.
* **Automatic unclaims skip chunks with an anchor:** when a team is over its limit after the grace period, and when a
  party is removed and the former team claims do not fit into a member's private limit (the next older claim goes
  instead). A team can therefore stay above its limit with claims that carry an anchor.

The budgets, the limits and the rest of Team Claims are the same as with anchors off.

## PvP switch and party duels

Every player has a PvP switch (`/pvp on|off`, or the **PvP** button on the Overview page of the hub). Player A can hurt
player B only when both have PvP on and, unless the server option `partyMemberDamage` is `true`, they are not in the same
party. A running duel between the two overrides both rules for that pair. Allies are not affected by the party rule.

* **What counts as player damage:** damage a player deals directly, or through a projectile they own (arrow, trident,
  thrown potion, fireworks, ...), a lingering potion cloud or a tamed animal. Harmful potion effects are kept off a
  protected player the same way; beneficial ones always apply. Damage to yourself, explosions (TNT, end crystals) and
  lightning are never blocked. Only players are protected, never their pets.
* **Default:** players who never used the switch have `pvpDefaultEnabled` (on by default). With `pvpToggleAllowed = false`
  players cannot switch; everybody keeps `pvpDefaultEnabled` or what an admin set.
* **Combat cooldown:** after dealing or taking damage from another player, you cannot switch your PvP for
  `pvpToggleCombatCooldownSeconds` (10 by default; 0 = no wait). The hub button shows the seconds left.
* **Join reminder:** while players may switch, every join shows a grey line with your PvP state and the clickable buttons
  **[Turn PvP off]** (or **[Turn PvP on]**) and **[Dismiss]**. `/pvp dismiss` hides it for good.
* **Duels:** `/pvp duel <player>` challenges an online member of your party (not while either of you is in a duel, one
  open challenge at a time). The challenged player gets **[Accept]** and **[Decline]** in chat (or uses the Party page)
  and has `duelRequestTimeoutSeconds` (60 by default) to answer; `/pvp duel cancel` withdraws it. While the duel runs,
  the two can hurt each other whatever their switches and the party rule say. It ends when one of them dies, leaves the
  server, is no longer in the same party as the other, runs `/pvp duel cancel`, or when the server stops.
* **server.properties:** with `pvpOverridesServerProperty = true` (default) the switch, the party rule and duels decide
  alone, even with `pvp=false` in server.properties. Set it to `false` to let `pvp=false` turn off all PvP, duels included.
* **Admins** (permission level 2) set the switch of any player, also offline, with `/pvp set <player> on|off`; an online
  player is told.

The switches and the dismissed reminders are saved per world. All of `/pvp` and the PvP rules are inactive while
`enabled` is `false` in the Team Claims server config.

## Hub (P)

The hub is the one OPAC menu: a screen with a **sidebar** on the left (an icon and a label per page) and one page at a
time on the right. All of these open it:

* the key **P** (the default; "Open Parties and Claims Hub" in Minecraft's Controls under the category "Open Parties and
  Claims"),
* OPAC's own menu key ("Open Parties and Claims Menu", the apostrophe key by default), which used to open the old main
  menu,
* the OPAC button of Xaero's World Map and the **Open claims menu** entry of the map's right-click menu (see "Xaero's
  World Map"),
* other mods, through the API call `openMainMenuScreen`.

The old OPAC main menu and config menu screens are not shown any more; their functions are pages of the hub. The hub
opens on the **Overview** the first time in a game session and afterwards on the page you used last (on the Overview if
that page is not shown any more). Pressing P or the OPAC menu key again closes it while no text field has the focus.
P is also vanilla's "Social Interactions" key: while both are on P, P opens the hub; rebind Social Interactions in
Controls to use it. When the window is narrow (less than 360 pixels left for the page at the current GUI scale) the
sidebar shows only the icons. On a server without the mod, or with parties or claims disabled, the parts of the pages
that need it only say so.

The pages, in the order of the sidebar: **Overview**, **Party**, **Claims**, **Team** (only while your party is a team),
**Settings** and, only for admins, **Admin**.

**Overview page.** Three blocks. *Party*: the party name and member count, and a button to the Party page. *Claims*: the
**Claim as: Private / Team** button (see the Claims page) and the budget lines (your private claims and forceloads and,
in a team, the team claims and forceloads against the limits). *This chunk*: the coordinates of your chunk, whether it
is claimed, its owner and the claim name, and the buttons **Claim** (it unclaims when the chunk is already yours),
**Forceload**, **Anchor** (only while the server has `anchorBasedClaiming` on) and **About** (the party information in
chat). They send the same commands as the buttons of the old main menu.
Below them, once the server sent your PvP state, the **PvP: On / Off** button sends `/pvp off` or `/pvp on`; it is
disabled (the tooltip says why) while the server does not let players switch or during the combat cooldown, with the
seconds left. Under it a line shows a running duel, your open challenge or the challenges you received.

**Claims page.** A map of the chunks around you, for claiming without commands.

* The map shows the **terrain** of the chunks your client has loaded, drawn like a vanilla map (height shading, water
  depth), and the claims over it in their colours, with a border along the edge of every claim. Chunks that are not
  loaded show a checkerboard with the claim colour only. The map follows by itself when the server sends a claim change.
* **Zoom:** three steps (a chunk is drawn 6, 12 or 24 pixels wide; the middle one is the default) with the **-** and **+**
  buttons or the mouse wheel over the map. The map shows as many chunks as fit at that step, up to 24 to each side of you.
  The step the map starts with is a client option ("Map zoom"), see "Client config"; a step you pick yourself is kept
  until the game closes.
* Click a chunk, or drag a rectangle, to select it, then press **Claim**, **Unclaim**, **Forceload** or **Unforceload**.
  The buttons send the same area requests as the claim UI of Xaero's World Map, so every OPAC rule applies (limits,
  anchors, team roles) and the server answers as usual. The four buttons are disabled while the selection is larger
  than the OPAC server option `maxSingleClaimActionSize` (121 chunks by default); the page then names the limit. A right
  click on the map or **Clear selection** deselects. The arrow keys move the map (Shift moves it further) and
  **Centre** brings it back to your chunk.
* A small mark in the top left corner of a chunk tells whose claim it is: white for your own private claims, yellow for
  your team's claims, green for claims of other party members, pink for claims of an **ally** party and light blue for
  server claims (expired claims are grey); the claims of other players have no mark. Forceloaded chunks carry a white
  square in the bottom right corner and your own chunk a red outline. Hover a chunk for its coordinates, what kind of
  claim it is, its owner, the claim name and the forceload state. A legend is shown next to the map.
  The client knows the names of the allied parties but not their members, so a claim counts as an ally's when the party
  that owns it has an allied party's name (or, for the claims of an ally's owner, that party's default name "<owner>'s
  Party"); members of an ally who claim privately show as other players.
* The **Claim as: Private / Team** button decides who owns what you claim: only you, or your team. It switches the
  selected sub-claim (`claims.usedSub`, the main config or the team sub-config), and so it **also decides what Xaero's
  World Map "Claim Selected" claims**. Without a team only Private is possible. It applies while you claim as a player;
  players who may claim as a party or as the server get a dropdown for the claiming mode above it.
* The budget lines show your private claims and forceloads and, in a team, the team claims and forceloads against the
  limits.

**Team page.** Your team at a glance: the team name and member count, the team budget (team claims and team forceloads
against the limit, bonus included, a line with the bonus if the team has one, and the countdown while the team is over
its limit), the lowest rank required to claim, unclaim and forceload (a click on the button picks the next rank; the
party owner and admins can change them, everybody else sees them read-only), your own switch for the claim welcome
messages, the claim colour and claims name of the team, the same Private / Team switch for claiming as the Claims page,
a button to the protection and appearance settings of the team (read-only for everybody but the party owner and
admins), and **To team** and **To personal** under "Convert claims around you", with a radius button and a confirmation.
The radius button goes from 0 to 16 (a square of up to 33 x 33 chunks). The client does not know the server option
`convertMaxRadius` (4 by default), so a bigger radius is offered but the server refuses it with a message: the option is
the limit. The page does what `/teamclaims info`, `roles`, `territorymessages` and `convert` do, and the server checks
everything as before.

**Settings page.** What the old config menu had, in two columns: *My settings* (My Player Config, and Party Claims Config
while you are in a party that owns claims) and *Server* (Default Player Config, Server Claims Config, Expired Claims
Config, Wilderness Config, and for operators **Edit Config** of another player by name). Each button opens the detailed
config screen of that config, see "Config screens". Below *My settings* is the block **Client options**: the options of
the client config (map zoom and, with Xaero's World Map on Fabric, the World Map button), see "Client config".

**Admin page.** Only with the permission described in "Admin menu".

**Party page.** The party screen of 1.3.0, below.

## Config screens

The detailed player config screens (the ones the Settings page opens, and the player config of Xaero's World Map) are the
same screens as before with three additions that make the long option lists easier to handle:

* **Groups.** The options are sorted into groups by their id: Claims, Parties, General, and the protection options split
  into Blocks, Block Triggers, Entities, Players, Portals and Teleporting, Item Use, Item Pickup, Spawning and Other. A
  group header collapses and expands its options. A config with 12 options or fewer shows everything expanded; a longer
  one starts with only its first group open. The state of the groups is kept per config type while the game runs. Options
  that other mods add are grouped by the first part of their id.
* **Search.** The search box under the list ("Search options...") filters the options: every word of the search has to be
  in the option's name, its id or its tooltip, in any case. While a search is active the matching groups are open
  whatever their state, and the headers do not collapse.
* **Reset to default.** A button next to an option you may edit puts its default back; it only shows while the value
  differs from the default. For a sub-config the default is "inherit from the main config" (the value is cleared); for the
  main player config and the party claims config it is the value of the server's default player config; for every other
  config it is the option's own default. A reset is saved like any other change.

## Claim colour and opacity

**Claim opacity.** The player config option `claims.opacity` (0 to 100 %, default 100 %) sets how strongly your claims
are drawn: on the Claims page of the hub and on Xaero's World Map 1.47.0 and Xaero's Minimap 26.6.0. It applies to
automatic colours too. At 0 % the claim is not drawn at all; its protection, name and tooltips stay as they are. A
sub-config can have its own opacity or inherit the main config's. Other players see your claims with your opacity, and
a change shows on the maps at once. Without a 1.6.0 server the option is not shown and claims are drawn at 100 %.

**Colour picker.** The claim colour option of the config screens has a button with four coloured squares. It opens a
picker with sliders for red, green and blue, for hue, saturation and lightness, and for the opacity (only where the
server has the option), a hex field, and the old and new colour side by side on a checkerboard.

* The hex field takes `RRGGBB`, or `AARRGGBB` where `AA` is the opacity (00 = 0 %, FF = 100 %). Without the opacity
  option, 8 digits are refused.
* **Automatic** picks the automatic colour (stored as 0); the preview shows the colour your claims really get when the
  game knows it, otherwise "Auto". Black is stored as `010101`, because 0 means automatic. In a sub-config, a colour that
  is inherited from the main config stays inherited until you change it; the reset button of the option goes back to
  inherited.
* **Done** saves only what changed, through the same checks as the option's text field, and says what the server did:
  saved, refused (with the option), or no reply within about 5 seconds (then treated as not saved). Changes to another
  player's config (operators) are sent but not confirmed by the server. When the config changes while the picker waits,
  it says that the result is unknown. **Cancel** and **Escape** save nothing.
* Options you may not change are read-only in the picker too. Tab moves between the controls; the arrow keys move a
  slider by 1, with Shift by 10.
* When an installed Xaero map draws claims at 100 % (another version than the ones above), the picker says so.
* **Known limits:** when another answer of the server for the same option arrives at the same time (for example another
  operator changes the same server claims config), the picker can show "refused" for a change that was saved; it never
  shows "saved" for a change that was not. A party admin who is not the owner gets no answer when the server refuses a
  change to the party claims config, so the picker shows "no reply" after about 5 seconds.

## Xaero's World Map

**Fabric only.** With Xaero's World Map installed on a Fabric client (tested with 1.47.0), Team Claims adds claiming
entries to the map screen. World Map is not needed and not included: without it nothing of this exists, and on NeoForge
the map screen is unchanged (use the Claim as button of the hub to switch between private and team claims there).

**Right-click menu.** Select an area on the map as usual and right-click. Next to World Map's own entries (they are
only added where World Map offers **Claim Selected** or **Unclaim Selected**, so on a server with the mod and with a
selection) you get:

* **Claim as Team** and **Claim as Private** (only next to **Claim Selected**, not on a selection that World Map shows
  as claimed and offers **Unclaim Selected** for): claim the selection once, as the team or as yourself, whatever the
  claim mode is. This is a *one-shot*: the claim mode (`claims.usedSub`, the same switch as **Claim as** in the hub) is
  set to your choice, the claim request goes out, and the mode is put back to what it was. Nothing is changed if the
  choice is the mode you are in. The request is the one **Claim Selected** sends (the same area, limited to the claim
  distance unless you are in admin mode, and the same message for a large area), so every OPAC rule applies. They are
  disabled while the claiming mode is not "player" (party or server claiming), and Claim as Team also while you have
  no team.
* **Switch to Team claiming** or **Switch to Private claiming** (it names the other mode, so it reads the opposite of
  the mode you are in; it is also there on a selection with **Unclaim Selected**): switches the claim mode for good,
  exactly like the **Claim as** button of the hub; it decides what **Claim Selected** claims from then on.
* **Open claims menu** (also on a selection with **Unclaim Selected**): opens the hub on the page you used last. Back returns to the map.

**Button on the map.** A button on the map screen shows the claim mode and what is used of its pool, for example
**Claiming: Team 34/120** or **Claiming: Private 12/50**, and a click switches the mode like the entry above. The
numbers are the private claims against your private limit, or the team claims against the team limit; the server sends
them together with the team information, which the button asks for every five seconds while the map is open, so the
numbers are missing for a moment after the map opens and the button is disabled when claiming as a team is not
possible (it says why in a tooltip). It is hidden on a server without the mod. Its place and whether it is shown at all
are options of the client config, see below. It is 150 pixels wide; the default place, top centre, is below the
coordinates World Map writes there.

**Known limitation.** The one-shot claim changes the claim mode first, and the server refuses that change when you are
over a claim limit (and not an operator); the claim request is sent regardless. A one-shot claim then uses the mode you
were in, not the one you picked (the server resends the old value, so the mode stays unchanged). If the entry claims the
wrong kind of claim, switch the mode with the button or the hub first. A mode other than private or team (a third
sub-config you made) is put back as Private after a one-shot.

**If World Map changes.** The entries are added by a mixin into World Map's `SupportOpenPartiesAndClaims`
(`addRightClickOptions`) and only applied when World Map is installed; the button is added to its map screen by name. If
a World Map update changes either, the entries or the button are missing, and nothing crashes.

## Client config

The client options of Team Claims are in their own file, `openpartiesandclaims-teamclaims-client.toml`, in the `config/`
folder of the game (next to the other configs; it is created at the first start of the client, on Fabric and on
NeoForge, and it only exists on clients). You can edit it with a text editor, or in the game on the **Settings** page of
the hub, in the block **Client options** below "My settings"; a change there is saved at once. The block shows the map
zoom, and the two World Map options only on Fabric with Xaero's World Map installed. The button options are read when the
map screen opens.

| Option | Default | Meaning |
| --- | --- | --- |
| `worldMap.worldMapButton` | `true` | Whether the map screen of Xaero's World Map (Fabric only) shows the claim mode button. The entries of the right-click menu are not affected. Settings page: "World Map button". |
| `worldMap.worldMapButtonPosition` | `TOP_CENTER` | Where the button sits: `TOP_LEFT`, `TOP_CENTER`, `TOP_RIGHT`, `BOTTOM_LEFT` or `BOTTOM_RIGHT`. Settings page: "Button position". |
| `claimsMap.claimsMapZoom` | `1` (0..2) | The zoom step the map of the Claims page starts with: 0, 1 or 2 are chunks of 6, 12 or 24 pixels ("Small", "Medium", "Large" on the Settings page). It only decides the start: once you zoom the map in a game session, your step is kept until the game closes. Settings page: "Map zoom". |

The client config has no effect on servers, and the server defaults (Team Claims server config, OPAC server config) are
unchanged in 1.5.0.

## Party screen

The Party page of the hub: what used to be typed as `/oparties ...` commands. Every action sends the same `/oparties` command a
player would type, so the server's checks and messages are the same; the screen only offers the actions the player's
rank allows.

* **Without a party:** create a party (the name is optional; characters OPAC does not allow in a party name turn the
  box red), and a list of the invitations sent to you with **Accept** and **Decline**. The list is refreshed every couple
  of seconds while the screen is open.
* **In a party:** the owner, the member and invitation counts, the rename box (owner), the members (owner first, then alphabetical, a row keeps its place when its
  rank changes) with a rank button that cycles through the ranks you may give, **Kick**, and **Make owner**
  (owner only, with a confirmation), the pending invitations with **Cancel**, an invite box with buttons for online
  players who are not in the party yet (inviting and kicking need the rank moderator or higher, changing ranks admin or
  higher), and **Leave party** or, for the owner, **Disband party** (both with a confirmation).
* **Budget lines:** "Private claims / Forceloads" with your numbers, and for a team "Team claims / Forceloads" (the tooltip
  says what one more member adds to the limits). A team with fewer members than `teamClaimsMinMembers` gets a yellow
  hint instead, and a team over its limit a red line with the countdown to the removal.
* **Duels:** each online member other than you has a **Duel** button (`/pvp duel <name>`, disabled while you are in a
  duel or have challenged someone else). It turns into **Cancel request** for the member you challenged, **Accept** and
  **Decline** for a member who challenged you, and **End duel** for your opponent (`/pvp duel cancel`, `/pvp duel
  accept|decline <name>`). On a narrow page they get short labels; the tooltips say what they do. A line above the list
  shows the duel state ("Dueling ...", "Challenged ...", "Duel request from ...").

## Commands

| Command | Who | What it does |
| --- | --- | --- |
| `/teamclaims create <name>` | A player in no party | Creates a party with that team name, sets up the team config and every member's team sub-config (`team_<name>`; a name without any letter or digit, or one already taken by another team, gets a short suffix from the party id, so the id is always unique). The name is validated first (not empty, at most `maxTeamNameLength` characters), and nothing is created when it is rejected. Needs the server option `partiesEnabled`. |
| `/oparties create [teamname]` | A player in no party | OPAC's own party create command. With the optional team name argument it does the same as `/teamclaims create`, through the same validated code path. |
| `/teamclaims info` | Everybody in a team | Overview of your team: the team name and owner; the team claims and team forceloads against the team limits (red when one is at its limit); the member count and what one more member would add to the limits, and a yellow line when the team has fewer members than `teamClaimsMinMembers`; the running over-limit countdowns; the forceload state (only when the team has forceloads: active, inactive because no member is online, or active during the grace period with the minutes left); the team roles; and one line per member (owner first, then by rank, then alphabetical) with the online marker, the member's **private** claims and private forceloads against their own limits (in red when at or over a limit) and how many team claims they technically own. |
| `/teamclaims info <player>` | Permission level 2 | The same overview for the team of another player (also offline). |
| `/teamclaims list [page]` | Everybody in a team | The team claims, 10 per page, sorted by dimension, then x, then z: dimension, chunk, block coordinates of the chunk's centre, the member who made it and whether it is forceloaded. The `[<]` and `[>]` in the footer are clickable. A team without team claims gets a hint on how to make one. |
| `/teamclaims territorymessages [on\|off]` | Everybody | Turns the claim welcome messages off or on for yourself, or shows the current state. See "Territory messages" below. |
| `/teamclaims roles` | Everybody in a team | Shows which rank your team requires to make, unclaim and forceload team claims. See "Team roles" below. |
| `/teamclaims roles <claim\|unclaim\|forceload> <member\|claimer\|moderator\|admin\|owner>` | The party owner and admins | Sets the rank one of those actions requires. The other online members are told about the change. |
| `/teamclaims convert toteam [radius]` | Everybody in a team | Turns your own claims in the square of chunks around the chunk you stand in (`radius` 0, the default, is only that chunk; at most `convertMaxRadius`) into team claims, keeping their forceload. See "Converting claims" below. |
| `/teamclaims convert topersonal [radius]` | Everybody in a team | Turns your own team claims in that area back into personal claims of your selected sub-claim (the main config if that is the team sub-config), keeping their forceload. |
| `/teamclaims bonus <team>` | Permission level 2 or the node `xaero.pac_admin_menu` | Shows the bonus team claims and bonus team forceloads of a team and its limits. `<team>` is the team name (in quotes if it has spaces) or the party id. |
| `/teamclaims bonus <team> <claims\|forceloads> <n>` | Permission level 2 or the node `xaero.pac_admin_menu` | Sets the bonus team claims or team forceloads of a team. The limit is the formula plus the bonus, also below `teamClaimsMinMembers`. Lowering it can put the team over its limit. See "Claim budgets". |
| `/teamclaims ftbsync status` | Permission level 2 | Whether the FTB Teams sync runs (and if not, why), how many parties are linked to an FTB Teams party and what is waiting to be synced (up to 10 entries). See "FTB Teams sync" below. Also works from the console. |
| `/teamclaims ftbsync resync` | Permission level 2 | Runs the full reconciliation with FTB Teams right away and reports how many changes it made, how many parties are linked and how many entries are waiting. |
| `/pvp` | Everybody | Shows whether your PvP is on and, if you are in one, your duel. See "PvP switch and party duels". |
| `/pvp on`, `/pvp off` | Everybody (only while `pvpToggleAllowed` is `true`) | Turns your PvP on or off. Refused during the combat cooldown (`pvpToggleCombatCooldownSeconds` after you dealt or took damage from another player). |
| `/pvp dismiss` | Everybody | Stops the PvP reminder shown when you join. |
| `/pvp set <player> on|off` | Permission level 2 | Sets the PvP switch of a player (also offline); an online player is told. |
| `/pvp duel <player>` | Everybody in a party | Challenges an online member of your party to a duel; the challenge expires after `duelRequestTimeoutSeconds`. One open challenge at a time, not while either of you is in a duel. |
| `/pvp duel accept|decline <player>` | The challenged player | Accepts (the duel starts) or declines the challenge of that player. |
| `/pvp duel cancel` | Everybody | Withdraws your challenge, or ends your running duel. |

`info` and `list` only read, they change nothing. All of `/teamclaims` and `/pvp` is unavailable while `enabled` is `false`
in the Team Claims server config.

## Team roles

By default every member of a team may make team claims, unclaim any team claim of the team (their own or a
teammate's) and turn the forceload of any of them on or off. The party owner and admins can restrict each of those three
actions to a minimum rank with `/teamclaims roles <action> <rank>`:

| Action | What it covers |
| --- | --- |
| `claim` | Making a team claim, i.e. claiming with the team sub-config, also over an existing claim. |
| `unclaim` | Unclaiming a team claim of the team, your own or a teammate's. Claiming over a team claim of your own team with a personal sub-config takes it away from the team too, so it needs this rank as well. |
| `forceload` | Turning the forceload of a team claim of the team on or off, your own or a teammate's. Turning a forceloaded claim into a team claim (`/teamclaims convert toteam`) adds a team forceload, so it needs this rank as well as the `claim` rank. |

The ranks, from the lowest: `member`, `claimer`, `moderator`, `admin` (OPAC's party ranks) and `owner` (only the party
owner). The default for all three actions is `member`, which is the behaviour without roles. A player below the rank
gets "... needs the team rank X or higher" as the reason, in chat for the claim commands and in the claim result for the
map's claim UI; nothing is changed. Personal claims are never restricted. OPAC's admin mode and server claims (forced
actions) and Team Claims' own claim transfers ignore the roles.

The roles are stored in the team config, `<world>/data/opacteamclaims/teams/<party>.json`, as a `roles` object; a team
config without it (or with an unknown value) uses the default.

## Converting claims

`/teamclaims convert toteam [radius]` is for land claimed before the team existed or with the wrong sub-config:
every claim in the area that you own and that is not a team claim becomes a team claim (your team sub-config), and
`/teamclaims convert topersonal [radius]` does the opposite for your team claims there. Nothing is unclaimed in
between, and a forceloaded claim stays forceloaded (it becomes a team forceload, or a private one again). The area is
the square of chunks around the chunk you stand in, `radius` chunks in each direction (0 = only that chunk), at most
`convertMaxRadius` from the server config.

Only your own claims are touched, never a teammate's, another player's or a server claim. While impersonating another
player with OPAC's claims commands, their claims are converted. Every chunk goes through OPAC's normal (not forced) claim
path, so the same rules apply as for claiming it by hand, and a conversion moves a claim from one budget into the other,
so it needs room in the one it moves into:

* `toteam` needs the team's `claim` rank (and the `forceload` rank for a forceloaded claim) and room in the **team**
  pool: the team claim limit and, for forceloaded claims, the team forceload limit. Your private numbers do not matter.
* `topersonal` needs the `unclaim` rank and room in **your own** limits: your claim limit and, for forceloaded claims,
  your forceload limit. The team's numbers do not matter.

OPAC's admin mode does not bypass any of that here. The claims nearest to you are converted first, and the conversion
stops at the first claim that doesn't fit into the claim limit (the summary names the limit that was reached); when it is
the forceload limit, only the forceloaded claims are skipped. At the end you get one summary: how many claims were
converted (and how many of them are forceloaded), how many were skipped and why (not yours, already in that state, not
allowed for your team rank, over the limit, another reason).

## FTB Teams sync

Optional. When [FTB Teams](https://www.curseforge.com/minecraft/mc-mods/ftb-teams) is installed next to this mod (with
the FTB Library and Architectury it needs itself), OPAC parties and FTB Teams party teams are kept in sync in both
directions, so a player only ever creates one team. Tested with FTB Teams 2101.1.11. Nothing of FTB Teams is bundled in
the jars, and without FTB Teams not a single FTB class is loaded.

It runs only while Team Claims is enabled, FTB Teams is installed, `ftbTeamsSync` is `true` in the Team Claims server
config (the default; read once when the server starts, so a change needs a restart) and the OPAC server option
`partiesEnabled` is on. Without FTB Teams the option does nothing. If an FTB Teams version does not have the classes
and methods the sync uses, the sync stops for that session, `/teamclaims ftbsync status` says so and the server log has
the reason.

**What is synced, in both directions:**

* A party existing at all: creating a party in one mod creates it in the other (an FTB party gets an OPAC party owned
  by the FTB owner, set up like `/oparties create <name>`), and disbanding it in one mod disbands it in the other.
* Members: joining, leaving, being kicked. FTB Teams does not let its owner leave while there are other members, so the
  ownership is handed over first (to the OPAC owner if possible).
* The owner.
* The name: the OPAC party name and the FTB display name. For FTB Teams, line breaks become spaces and names shorter
  than 3 characters are padded with `_`; for OPAC, formatting codes are removed, whitespace is collapsed, characters OPAC
  does not allow in a party name become `_` and the name is cut to the shorter of `maxTeamNameLength` and 100.
* Ranks: OPAC owner is FTB owner; OPAC admin and moderator are FTB officer; OPAC claimer and member are FTB member; an
  FTB officer becomes an OPAC moderator. Only the two classes (officer or not) are compared: while they agree
  nothing is touched, and the OPAC rank only follows FTB Teams when the FTB class changed and the OPAC rank did not,
  so an OPAC admin or claimer is not degraded by the sync.
* Invitations: an invitation made in either mod exists in both (without a second prompt), declining or withdrawing it
  in one removes it in the other, and accepting it in either joins both.

**Not synced:** allies, the FTB team colour, description and every other FTB team property, and party chat.

**OPAC wins.** On the first sync and wherever the mods disagree, the OPAC party is the truth:

* A party that exists in one mod only is created in the other. A player who is in different parties in the two mods is
  moved to the FTB party of their OPAC party and told.
* An FTB join that OPAC cannot take (the player is in another party, or the party has `maxPartyMembers`) is undone and
  the player is told. An FTB invitation OPAC cannot take (`maxPartyInvites`, a full party, a player in a party) is
  withdrawn and the FTB officers are told. An FTB rename OPAC cannot take (the server does not let players set party
  names) is set back and the officers are told.
* An FTB party that is deleted while the OPAC party still has members who are not in FTB Teams yet does not take the
  party with it: the FTB party is created again and the owner is told. A member who leaves the FTB party is removed from
  the OPAC party, except its owner, who is put back.
* When the FTB party really is deleted (its last member left, or it was force-disbanded) and every member was in it, the
  OPAC party is removed too. Disbanding in either mod therefore disbands in both, and the team claims then follow the
  disband rule above: they stay private claims only within the owners' private limits and the rest is unclaimed.

**What can stay pending.** Something that cannot be synced yet is kept and tried again, never dropped and never a
crash: a player who has not logged in since FTB Teams was installed (FTB Teams does not know them; they join the FTB
party at their next login, the same for an owner whose FTB party is to be created), an FTB party that is full
(`max_party_size` in the FTB Teams server config), a change FTB Teams refuses (with FTB's message), an owner who is not
yet a member of the FTB party, an FTB party whose owner is in another OPAC party, an FTB party for which OPAC did not
create a party, an FTB party that could not be disbanded, and unexpected errors. The players concerned get one chat line when it first
appears, the server log one WARN line (and at most one reminder per hour), and `/teamclaims ftbsync status` lists it
until it is resolved.

**When it runs.** OPAC changes and FTB Teams' events (create, delete, join, leave, kick, owner, name) are taken note of
and handled at the end of the same server tick. FTB Teams has no events for invitations, declining one and rank
changes, so every linked pair is compared once a second (every 20 ticks), and FTB-side invitations, declines and rank
changes are picked up within about a second. A full reconciliation, which also finds parties that exist in one mod only,
runs when the server has started and both mods have loaded, whenever FTB Teams gets to know a player (their first
login), once a minute, and with `/teamclaims ftbsync resync`. The link between the parties and the last state both
sides agreed on are saved with the world (`opacteamclaims_ftbsync`).

## Server config

Team Claims has its own server config, `openpartiesandclaims-teamclaims-server.toml`, next to OPAC's
`openpartiesandclaims-server.toml`. It is generated in the `config/` folder when the server starts, on both
Fabric and NeoForge; a copy in `<world>/serverconfig/` overrides it for that world.

| Option | Default | Meaning |
| --- | --- | --- |
| `enabled` | `true` | When `false`, Team Claims does not start: OPAC behaves exactly like the original mod and `/teamclaims` is unavailable. Existing Team Claims data stays untouched on disk. Read once at server start, so a change needs a restart. |
| `maxTeamNameLength` | `24` (1..100) | Maximum length of a team name (after removing formatting codes) given to `/teamclaims create` or to the team name argument of the party create command. Changes apply right away. |
| `forceloadGraceMinutes` | `0` (0..1440) | How many minutes the forceloaded chunks of a team stay loaded after its last online member left. A member coming back within that time cancels the release. `0` releases them right away. Changes apply from the next logout. |
| `territoryMessagesDefault` | `true` | Whether players who never used `/teamclaims territorymessages` see the claim welcome messages. See "Territory messages" below. Changes apply right away. |
| `convertMaxRadius` | `4` (0..16) | The largest `radius` of `/teamclaims convert`. 16 is a square of 33x33 chunks. Changes apply right away. |
| `teamClaimsMinMembers` | `2` (1..100) | How many members (the owner included, invited players not) a team needs before it can have team claims and team forceloads at all. A team with fewer members has both limits at 0. See "Claim budgets". Changes apply right away; teams are re-checked at the next membership change or within a minute. |
| `teamClaimsBase` | `500` (0..1000000) | The team claim limit of a team with exactly `teamClaimsMinMembers` members. Same when it applies. |
| `teamClaimsPerExtraMember` | `25` (0..1000000) | Team claims added to the limit for every member beyond `teamClaimsMinMembers`. Same when it applies. |
| `teamForceloadsBase` | `10` (0..1000000) | The team forceload limit of a team with exactly `teamClaimsMinMembers` members. Same when it applies. |
| `teamForceloadsPerExtraMember` | `2` (0..1000000) | Team forceloads added to the limit for every member beyond `teamClaimsMinMembers`. Same when it applies. |
| `overLimitGraceHours` | `168` (0..8760) | How many real hours (also while the server is off) a team may stay above its team claim or team forceload limit before the newest team claims are unclaimed (or the newest team forceloads turned off). `0` removes the excess at the next check. A running countdown keeps its end time when this is changed; a new one uses the new value. See "Over the limit". |
| `overLimitEnforcement` | `true` | Whether a team above its team claim or team forceload limit loses the excess when `overLimitGraceHours` are up. `false`: the team keeps everything, with no countdown and no warnings (chat, `/teamclaims info`, party screen); the limits still refuse new team claims and team forceloads. A running countdown is dropped at the next check; switching back to `true` starts a fresh one for a team that is still above its limit. Changes apply right away. See "Over the limit". |
| `ftbTeamsSync` | `true` | Whether parties are kept in sync with FTB Teams when that mod is installed. Does nothing without FTB Teams. Read once at server start, so a change needs a restart. See "FTB Teams sync". |
| `pvpDefaultEnabled` | `true` | Whether PvP is on for players who never switched it (and for everybody while `pvpToggleAllowed` is `false`, unless an admin set their switch with `/pvp set`). See "PvP switch and party duels". |
| `pvpToggleAllowed` | `true` | Whether players may switch their own PvP with `/pvp on|off` (and the hub). When `false`, everybody keeps `pvpDefaultEnabled` or what an admin set, and the join reminder is not shown. |
| `pvpToggleCombatCooldownSeconds` | `10` (0..3600) | How long after dealing or taking damage from another player a player cannot switch their PvP. `0` = no wait. |
| `partyMemberDamage` | `false` | Whether members of the same party can hurt each other (still only when both have PvP on). When `false`, only in a duel. Allies are not affected. |
| `duelRequestTimeoutSeconds` | `60` (1..3600) | How long a duel challenge waits to be accepted before it expires. |

The private limits are not set here: they stay OPAC's own `maxPlayerClaims` and `maxPlayerClaimForceloads`.

## Claims admin mode

`/oclaims admin-mode` (permission level 2 or the node `xaero.pac_claims_admin_mode`) turns claims admin mode on or off. While it
is on nothing restricts the player: protection (breaking, placing, interacting, containers, entities) is open in every
claim, including team claims and claims of players over their limit, whatever the nonally mode, over-limit blocks or
other mods' access overrides say; claim, unclaim, forceload and anchor actions from the commands, the hub, the claims
map and the World Map ignore claim limits, forceload limits, anchor limits, team budgets and roles, the distance,
"already claimed" and the claiming mode permission (party, server). This also holds while acting as another player.

**Acting as a player.** `/oclaims impersonate <player>` makes the claim commands and the hub and map claim actions work
as that player; the player may be offline if the server knows the name (its profile cache). `/oclaims impersonate` with
no name stops it. `/oclaims claim as <player>`, `/oclaims unclaim as <player>`, `/oclaims transfer <player>` and
`/oclaims clear for <player>` work for offline players without impersonating. The **Act as** section of the Admin page has
the admin mode button, a name box with **Act as** and **Stop**, and a line with who you are acting as.

## Admin menu

The **Admin** page of the hub (key **P**) lets server owners change settings without editing toml files or typing
commands.

**Who sees it.** Players with permission level 2 (operators) or the permission node `xaero.pac_admin_menu`, checked
through the permission system OPAC is configured to use (`permissionSystem` in OPAC's server config, for example
LuckPerms). Everybody else does not get the page, and the server checks every admin request on its own, so a modified
client gets nothing: the request is ignored and logged (the first one of a player as a warning). `/teamclaims bonus`
needs the same permission.

**What can be edited.**

* **OPAC server**: every number, on/off, choice and text option of `openpartiesandclaims-server.toml`.
* **Team Claims**: the same for `openpartiesandclaims-teamclaims-server.toml`.
* **Players**: click an online player, or type a name or a UUID and press **Look up**. Offline players work as far as
  OPAC knows them. The tab shows their limits and what they use and edits their bonus claims, bonus forceloads, bonus
  anchors and bonus anchor range (the player config options `claims.bonusChunkClaims`, `claims.bonusChunkForceloads`,
  `claims.bonusAnchors` and `claims.bonusAnchorRange`). A bonus is a whole number from -1,000,000 to 1,000,000; a
  negative one lowers the limit.
* **Teams**: the teams with their member count and what they use of their limits, with a search box for the team name;
  edit a team's bonus team claims and bonus team forceloads, each from 0 to 1,000,000 (see "Team bonus" below).

In the two option sections the options can be searched: every word of the search has to be in the option's path, its
readable name or its comment. Each option shows its current value; its tooltip has the path, the comment, the default,
the range or the allowed values and the value the server runs with. The server checks the value against the config
spec, writes it to the toml and answers with the new value or the reason it was refused.

**List options stay toml-only.** The protection block, entity and item lists, the dimension lists and every other list
option are not shown; edit them in the toml as before.

**Live and restart-only options.** Options that are only read at server start carry a "restart" badge (an "R" in a
narrow window). They are written to the toml file only: the running server keeps its current value until the next
restart, and the tab shows "→ <value> after restart" under the option name until then. In the Team Claims config
these are `enabled` and `ftbTeamsSync`; every other option of it applies at once, like a change in the toml file does.
Every option of OPAC's own server config is marked "restart" in its definition, so a change there is saved and takes
effect after the next start.

**Log.** Every change is logged in the server log with the name of who made it, the option and the new value
(`[TeamClaims] <name> set the ... server config option ...`), and so is every bonus change.

**Team bonus.** `/teamclaims bonus <team>` shows the bonus and the limits of a team, `/teamclaims bonus <team> claims <n>`
and `/teamclaims bonus <team> forceloads <n>` set the bonus team claims or team forceloads (0 to 1,000,000). `<team>` is the
team name (in quotes if it has spaces) or the party id. The team limit is the formula of "Claim budgets" plus the bonus,
also below `teamClaimsMinMembers`. Lowering a bonus can put a team over its limit; the over-limit deadline of "Over the
limit" then starts as if a member had left. The admin menu and the command do the same.

## Territory messages

OPAC shows an action bar line with the claim's name and colour whenever you walk into a different claim (server
option `claimWelcomeMessages`). Team Claims makes that team-aware: every member's team claims share one name and
colour, so moving from one team claim to another claim of the **same team** in the same dimension shows nothing, it
is one territory. Entering or leaving a team's land, entering another team's land, a personal claim or the wilderness
behaves exactly like stock OPAC.

`/teamclaims territorymessages <on|off>` lets each player turn the claim welcome messages off (or back on) for
themselves, and `/teamclaims territorymessages` on its own shows the current state. All of this only matters while
OPAC's own `claimWelcomeMessages` server option is enabled. The setting silences **all** claim
welcome messages for that player, not only the team ones. Any player may use it, in a party or not. Only explicit
choices are stored (in the Team Claims data of the world); everybody else follows the server config option
`territoryMessagesDefault`.

## Building

```
gradlew.bat :Fabric:build :NeoForge:build
```

The Fabric jar is written to `Fabric/build/libs/` and the NeoForge jar to `NeoForge/build/libs/`
(ignore the `-sources` jars next to them). The version is set in `gradle.properties`. Team Claims works the same on both loaders: the logic
lives in `Common`, and each loader only has a thin adapter that forwards its events to it
(`TeamClaimsFabric` on Fabric, `TeamClaimsNeoForge` on NeoForge).

Released builds live in `ExportedJars/<version>/`, together with the CurseForge
listing text for that release. FTB Teams, FTB Library and Architectury are compile-only dependencies; none of them is in
the jars.

## Development / testing

Three Gradle runs are set up for manual multiplayer testing of party/claims features:
`:Fabric:runClient` (Player1, `run-client1/`), `:Fabric:runClient2` (Player2,
`run-client2/`) and `:Fabric:runServer` (`run-server/`). Use `start-all.bat` /
`stop-all.bat` in the repo root to launch/kill all three at once.

Before the server actually boots you must, one time:
1. Accept the Minecraft EULA yourself by setting `eula=true` in `run-server/eula.txt`
   (generated after the first server start).
2. Set `online-mode=false` in `run-server/server.properties` so the two offline dev
   accounts (Player1/Player2) can join.

`start-all.bat` does not create or edit either file for you; it only prints a reminder.

**Automated tests.** Six Gradle runs start a headless server with the mod and run the Team Claims `@GameTest` tests.
None of them needs an EULA, and each task fails unless its log contains `All N required tests passed`. The first four
start with a fresh world, the last two on a copy of the world data of a 1.2.0 server:

| Run | FTB Teams | Tests | Log |
| --- | --- | --- | --- |
| `gradlew.bat :Fabric:runBootTest --console=plain` | not installed | 210 | `run-boottest/logs/latest.log` |
| `gradlew.bat :NeoForge:runTeamClaimsGameTest --console=plain` | not installed | 210 | `NeoForge/runs/teamClaimsGameTest/logs/latest.log` |
| `gradlew.bat :Fabric:runBootTestFtb --console=plain` | installed | 244 | `run-boottest-ftb/logs/latest.log` |
| `gradlew.bat :NeoForge:runTeamClaimsGameTestFtb --console=plain` | installed | 244 | `NeoForge/runs/teamClaimsGameTestFtb/logs/latest.log` |
| `gradlew.bat :Fabric:runSaveCompatTest --console=plain` | not installed | 4 | `run-savecompat/logs/latest.log` |
| `gradlew.bat :NeoForge:runSaveCompatGameTest --console=plain` | not installed | 4 | `NeoForge/runs/saveCompatGameTest/logs/latest.log` |

The runs without FTB Teams have no FTB Teams, FTB Library or Architectury on their classpath, so they prove that the
mod boots and that all of Team Claims works without FTB Teams (it is optional): the wiring smoke test (bridge handler,
managers, `/teamclaims` and `/oparties` commands, team config dir), team sub-config creation and admin-only editing,
the separate private and team budgets, the over-limit grace period and its removal (and `overLimitEnforcement` switched off and on), the disband rule, teammate
unclaim/forceload, event-driven claim transfer on leave (party hooks queue membership events that are processed at the
end of the tick), long and non-ASCII team names, hardening (quick join and leave, claim overhead after many changes,
name validation, late joiners, corrupt team files, forceload tickets), the server config and the forceload grace
period, territory messages, `info`/`list`, team roles, `convert`, the packets of the party screen (invitations and
budget numbers), the hub logic, the config screen grouping, the World Map claiming logic, the Claims map, the admin menu (its permission, the config registry with live and restart-only
writes, the player and team bonus) with its packets, and team claims together with OPAC's claiming anchors (`anchorBasedClaiming` switched on for the length of
the test). The runs with FTB Teams (FTB Teams 2101.1.11, FTB Library and Architectury as test-only runtime
mods) run the same tests plus the FTB Teams sync tests: every operation in both directions, the rank stability rule, no
feedback loops, the first sync including conflicts, offline members, the saved link, the size limits, and the interplay
with Team Claims. The tests run against offline UUID players, independently of each other, and clean up after themselves
so reruns stay green.

On Fabric the tests run with Fabric API's gametest server (`-Dfabric-api.gametest`); that run lives in its own
`gametest` source set/mod (never shipped in the release jar) and includes a test-only mixin working around vanilla's
`GameTestServer` having no player profile cache. On NeoForge the test bodies are shared from `Common/src/gametest` and
loaded through the test-only `gametest` source set/mod (`NeoForge/src/gametest`, never shipped in the release jar).
The FTB runs add the second test-only mod `gametestFtb` on each loader.

**Linkage checker.** `tools/linkcheck/` is a single-file Java 21 tool without dependencies (not part of the Gradle
build, not shipped). It checks that every `xaero.pac.*` class, method and field that other mods' jars reference (Xaero's
World Map and Minimap, for example) exists in our built jar in a way the JVM can link, so a `NoSuchMethodError` crash like
the one of 1.2.0 with World Map 1.47.0 is found without starting the game:
`java tools/linkcheck/LinkCheck.java --provider <our jar> --consumer <other mod's jar>`. Its own self-test is
`java tools/linkcheck/LinkCheckSelfTest.java`; see `tools/linkcheck/README.md`.

**Automated two-player test (Fabric, dev only).** One command starts a dedicated Fabric server and two Fabric dev clients
with Xaero's World Map, Player1 (op) and Player2, and drives them with a script: the P key with the default key bindings,
party create, invite and accept, a click on a rank button, Claim and Unclaim on the Overview page, the grouped player
config (collapse a group, search, change a value, reset it), in the Claims page claim, unclaim, the Private / Team switch,
an oversize selection and the three zoom steps, the roles of the Team page, a live and a restart-only option of the Admin
page, the team and the player bonus, a crafted admin request of the non-admin that must be rejected, on the World Map the
Claiming button and the right-click entries (Claim as Team once, Claim as Private, the mode switch, Open claims menu; for
Player2 Claim as Team against the team's claim role), and screenshots of every page at GUI scale 2 and 4. Each of the 73
scripted assertions is checked against a snapshot of the server state, not only against what the screen shows; the report
adds the runner's own checks (79 in all). The command is
`pwsh -File tools/twoplayertest/Run-TwoPlayerTest.ps1`; options: `-DryRun` (prerequisites, world preparation, build and a check of
the run tasks and of the result merge, without starting the server or a client), `-SkipBuild`, `-OutDir <folder>`.
Exit code 0: every assertion passed; 1: one failed or a wait timed out; 2: none failed, but one was skipped; 3: the run
could not start. An assertion that no client reported counts as failed. The current scenario has 55 assertions (46 of
the two drivers, 9 of the run itself).

Prerequisites: the `run-server/` setup from above (`eula=true`, `online-mode=false`) and an `ops.json` that makes Player1
an op; port 25565 free. The test opens two game windows, so on a shared machine take the game lock first. The output goes
to `build/twoPlayerTest/<timestamp>/`: `results.json` (one entry per assertion), `summary.md`, the screenshots and the logs.
The headless self-check of the harness (no window, 6 gametests) is `gradlew.bat :Fabric:runTwoPlayerTestSelfCheck -PtwoPlayerTest`.
All of it exists only with `-PtwoPlayerTest`; without the property there is no source set, run or task, and the jars are unchanged.

## Changelog

### 1.7.2

* **Claims admin mode has no restrictions:** it now wins over the nonally mode, the over-limit access block and other mods'
  access overrides, and skips the claiming mode permission check (party, server) of the claim commands and requests.
  Claim limits, forceload limits and team budgets were already skipped; checked for commands, hub, claims map, World Map,
  area requests and while acting as another player.
* **Act as section** on the Admin page of the hub: admin mode button, player name box with **Act as** (offline players
  known to the server work) and **Stop**, and a status line. English and German.
* Duels now override claim protection and scoreboard-team friendly fire between the two duelists. The PvP switch and duels now also work with pvp=false in server.properties: new server option pvpOverridesServerProperty (default true); set it to false to let pvp=false turn off all PvP again.
* New gametests for admin mode access, a non-op using admin mode, acting as an offline player and the team budget,
  run on both loaders. New server option `pvpOverridesServerProperty`; no save or network change.

### 1.7.0

* **PvP switch:** every player can turn their PvP on or off with `/pvp on|off` or the **PvP** button on the Overview page
  of the hub. A player can only hurt another player (melee, projectiles, harmful potions, tamed pets) when both have PvP
  on. A combat cooldown (10 s by default) stops switching right after a fight, a join reminder has clickable buttons
  to switch or dismiss it, and admins set any player's switch with `/pvp set <player> on|off`.
* **Party block (behaviour change):** members of the same party can no longer hurt each other; the server option
  `partyMemberDamage` turns that back on. Allies are not affected.
* **Party duels:** `/pvp duel <player>` challenges a member of your party; accepting starts a duel in which the two can
  hurt each other whatever their switches say. It ends on death, logout, leaving the party, `/pvp duel cancel` or
  server stop. The Party page has **Duel**, **Cancel request**, **Accept** / **Decline** and **End duel** buttons and a
  duel status line.
* **Server config:** new options `pvpDefaultEnabled`, `pvpToggleAllowed`, `pvpToggleCombatCooldownSeconds`,
  `partyMemberDamage` and `duelRequestTimeoutSeconds`. See "Updating from 1.6.x".
* **Network:** a new packet (id 114) sends the player's PvP state to the hub; the network version (7001) is unchanged.
  Update the server and every client together.
* New gametests for the PvP rules, duels and commands, run on both loaders.

### 1.6.1

* **Stopped server let go:** when a world or server stops, the mod no longer keeps that server in memory until the next
  world starts (singleplayer: after leaving a world). This happens after saving, on Fabric and NeoForge. Claims,
  protection, configs and the maps are unchanged; no network version change (7001).
* A new gametest for this, run on both loaders.

### 1.6.0

* **Claim opacity:** new player config option `claims.opacity` (0 to 100 %, default 100 %), with the same main config,
  sub-config, team and permission rules as the claim colour. It is shown on the Claims page of the hub and on Xaero's
  World Map 1.47.0 and Xaero's Minimap 26.6.0 (Fabric and NeoForge). At 0 % a claim is not drawn; protection, names and
  tooltips stay. Other map versions work as before at 100 % and log a warning; map editions with another mod id show
  100 % without a warning.
* **Colour picker** for the claim colour, opened from the claim colour option of the config screens: RGB, HSL and
  opacity sliders, a hex field (`RRGGBB` or `AARRGGBB`), old and new colour on a checkerboard, an Automatic button.
  Done saves only what changed and shows what the server did; Cancel and Escape save nothing. See "Claim colour and
  opacity", including its known limits.
* **Server config:** existing worlds get `"claims.opacity"` added once next to `"claims.color"` in the lists of options
  players and operators can change. A new world started with a server config from 1.5.0 needs it added by hand. See
  "Updating from 1.5.0".
* **No network version change** (7001). 1.5.0 and 1.6.0 clients and servers can be mixed; the opacity only works where
  both sides have 1.6.0, and claims are drawn at 100 % otherwise.
* New gametests for the opacity, the picker logic and the map support, run on both loaders.

### 1.5.0

* **One menu:** the hub is the only OPAC menu. P, OPAC's own menu key (apostrophe) and the OPAC button of Xaero's World Map
  open it, and the old main menu and config menu screens are replaced. The hub has a sidebar with the pages **Overview**
  (party, claims and the current chunk, with the buttons of the old main menu), **Party**, **Claims**, **Team**,
  **Settings** (all detailed config screens, plus the client options) and **Admin**. See "Hub (P)".
* **Detailed config screens:** the options are in collapsible groups, a search box filters them, and a button next to
  an option resets it to its default. The API of the screens is unchanged. See "Config screens".
* **Claims page map:** it shows the terrain of the loaded chunks under the claim colours, with borders, three zoom steps
  (buttons and mouse wheel) and a category and legend entry for claims of allied parties.
* **Xaero's World Map (Fabric only, tested with 1.47.0):** right-click entries **Claim as Team** and **Claim as Private**
  (one-shot claims), a switch for the claim mode and **Open claims menu**; a button on the map screen with the claim mode
  and the claims used. Known limitation: when the server refuses the change of the claim mode because the player is over a
  claim limit, a one-shot claim uses the old mode. World Map is not included and not needed. See "Xaero's World Map".
* **New client config** `openpartiesandclaims-teamclaims-client.toml`: the World Map button on or off and its place, and
  the zoom the Claims map starts with. Editable on the Settings page. See "Client config".
* **Team page:** the convert radius button goes up to 16; the server option `convertMaxRadius` still limits it.
* **No protocol, save data or server default changed.** Existing worlds and configs load as they are, and 1.4.0 can be
  put back (tag `v1.4.0`). See "Updating from 1.4.0".
* New gametests for the config screen grouping, the World Map logic and the Claims map, run on both
  loaders.

### 1.4.0

* **Hub screen on the P key** (new key binding "Open Parties and Claims Hub"; P is also vanilla's "Social Interactions"
  key: while both are on P, P opens the hub, rebind Social Interactions to use it). Tabs **Party** (the party screen of 1.3.0), **Claims**, **Team** and **Admin**. See "Hub (P)".
* **Claims tab:** a chunk grid around you in the claim colours; click or drag to select, then claim, unclaim, forceload
  or unforceload; hover for owner, name and forceload state; budget lines; a **Claim as: Private / Team** button that
  also decides what Xaero's World Map "Claim Selected" claims.
* **Team tab:** team name, budget with bonus and the over-limit countdown, the roles for claim, unclaim and forceload,
  your own territory-message switch, convert to team and to personal with a radius and a confirmation, the Private /
  Team switch, and a button to the team's protection and appearance settings. The roles and the settings are editable
  for the party owner and admins and read-only for everybody else; the server enforces it as before.
* **Admin menu** for permission level 2 or the node `xaero.pac_admin_menu`: every scalar option of OPAC's server config
  and of the Team Claims server config with search, a restart badge and the "after restart" value, the bonus claims,
  forceloads, anchors and anchor range of players, and the bonus of teams. List options stay toml-only. Restart-only
  options are written to the toml and take effect after a restart; the others apply at once. Every change is logged.
  The server checks every request. See "Admin menu".
* **Team bonus:** a per-team bonus of team claims and team forceloads on top of the formula, also below
  `teamClaimsMinMembers`; new optional fields `bonusClaims` and `bonusForceloads` in the team JSON; the command
  `/teamclaims bonus <team> [claims|forceloads <n>]`. Lowering a bonus can start the over-limit deadline.
* **Fix:** the member rows of the party screen keep their place when a rank changes (they were sorted by rank, so the
  clicked member moved to another row).
* **Update the server and every client together:** the network version changed (7 to 7001, NeoForge protocol
  1.11.0-teamclaims.1) and the hub and the admin menu use ten new packets (ids 104-113). A 1.3.0 client cannot join a
  1.4.0 server and the other way round. Existing worlds load as they are. See "Updating from 1.3.0".
* New automated gametests for the hub logic, the admin permission, the config registry (live and restart-only writes),
  the team and player bonus and the new packets, run on both loaders.
* Automated two-player client test of the hub (Fabric, development only, not shipped): a dedicated server and two game
  clients driven by a script, with a report and screenshots. See "Development / testing".

### 1.3.0

* **Based on Open Parties and Claims 0.32.7** (upstream `1.21` branch, merged completely; 1.2.0 was based on 0.31.6).
* **Fixes the crash with Xaero's World Map 1.47.0 and Xaero's Minimap 26.6.0.** Both call OPAC API added in 0.32.x; with
  1.2.0 every right-click on the world map crashed the client with a `NoSuchMethodError`
  (`IClientClaimsManagerAPI.usingAnchorBasedClaiming()`).
* **Anchor-based claiming** from upstream: server option `anchorBasedClaiming` (default off), the options
  `maxPlayerClaimingAnchors` (3), `claimingAnchorRange` (16), `claimingAnchorBonusPerPartyMember`,
  `claimingAnchorBonusForPartyOwner` and two permission options, the player config options `claims.bonusAnchors` and
  `claims.bonusAnchorRange`, the commands `/oclaims anchor` and `/oclaims unanchor`, and anchor buttons in the OPAC menu.
  The other upstream changes since 0.31.6 are fixes and API additions for this feature.
* **Team Claims with anchors:** anchors stay per player; a team claim has to be in range of an anchor of the member who
  makes it; removing an anchor removes that player's claims in its range, team claims included, never other members';
  nobody can unclaim a chunk with an anchor; a leaving member's team claims go to the party owner only where the owner
  has (or receives) an anchor covering them; automatic unclaims (team over its limit, removed party) skip chunks with an
  anchor. See "Anchor-based claiming and team claims". Nothing changes while `anchorBasedClaiming` is off.
* **Update the server and every client together:** the network version changed (6 to 7, NeoForge protocol 1.10.0 to
  1.11.0) and the party screen packets moved to ids 100-103. A 1.2.0 client cannot join a 1.3.0 server and the other way
  round. Existing worlds load as they are; make a backup, going back to 1.2.0 is not supported. See "Updating from 1.2.0".
* **New server option `overLimitEnforcement`** (Team Claims server config, default `true`, which is the behaviour of
  1.2.0). Set to `false`, a team above its team claim or team forceload limit keeps everything: no deadline, nothing is
  unclaimed or turned off, no warnings and no countdown in chat, `/teamclaims info` or the party screen. New team claims
  and team forceloads above the limit are still refused. A running deadline is dropped when the option is switched off;
  switching it back on starts a fresh one for a team that is still above its limit. See "Over the limit".
* Linkage checker `tools/linkcheck/` (development only, not shipped): checks the `xaero.pac` references of other mods'
  jars against the built jar.
* 100 automated gametests (134 with FTB Teams installed), run on both loaders, including tests for team claims together
  with anchors, plus 4 tests per loader that load the world data of a 1.2.0 server.

### 1.2.0

* **Separate budgets.** Private claims count against OPAC's own per-player limits only; team claims count against the
  team's pool only. The pool depends on the member count: no team claims below `teamClaimsMinMembers` (2) members, then
  `teamClaimsBase` (500) + `teamClaimsPerExtraMember` (25) per further member, and `teamForceloadsBase` (10) +
  `teamForceloadsPerExtraMember` (2) team forceloads. Five new options in the Team Claims server config.
* **Over-limit grace period.** A team above its limit (a member left, the config changed, the update from 1.1.0) is
  warned and has `overLimitGraceHours` (168) real hours; then the newest team claims are unclaimed and the newest team
  forceloads turned off, until the team is within its limit. The countdown is cancelled when the team is back within it.
  **Teams with a single member lose their team claims after the grace period with the default settings, see "Updating
  from 1.1.0".**
* **New disband rule.** When a party is removed its team claims become private claims of the members who made them as
  far as their own claim limit allows, the rest is unclaimed at once (newest first).
* **Party screen** (key `O`, rebindable, and a button in the OPAC menu): create, accept and decline invitations, members
  and ranks, invite, kick, make owner, rename, leave, disband, and the private and team claim numbers.
* **FTB Teams sync** (optional, `ftbTeamsSync`, FTB Teams 2101.1.11): parties, members, owner, name, ranks and
  invitations are kept in sync with FTB Teams in both directions, OPAC wins on conflicts. `/teamclaims ftbsync status`
  and `resync`.
* `/teamclaims info` shows the team's numbers and every member's private numbers; `/teamclaims convert` checks the budget
  it moves a claim into; claims transferred with OPAC's `/oclaims transfer` become private claims of the target.
* New server config options `teamClaimsMinMembers`, `teamClaimsBase`, `teamClaimsPerExtraMember`,
  `teamForceloadsBase`, `teamForceloadsPerExtraMember`, `overLimitGraceHours` and `ftbTeamsSync`.
* 77 automated gametests (111 with FTB Teams installed), run on both loaders. Two extra Gradle runs with FTB Teams.
* The server and every client have to run 1.2.0.

### 1.1.0

* **NeoForge 1.21.1 support** (NeoForge 21.1.x), next to Fabric. The Team Claims logic is shared between both loaders;
  each loader only has a thin adapter. One jar per loader.
* **Team roles**: `/teamclaims roles` shows and (owner and admins) sets the rank required to make team claims, to
  unclaim them and to forceload them.
* **`/teamclaims convert toteam|topersonal [radius]`** turns your own claims in an area into team claims and back,
  keeping their forceload.
* **`/teamclaims info [player]`** (team overview with members, budget and forceload state) and
  **`/teamclaims list [page]`** (the team claims).
* **Territory messages**: moving between claims of the same team shows no claim welcome message;
  `/teamclaims territorymessages [on|off]` turns the claim welcome messages off or on per player.
* **New server config** `openpartiesandclaims-teamclaims-server.toml` with `enabled`, `maxTeamNameLength`,
  `forceloadGraceMinutes`, `territoryMessagesDefault` and `convertMaxRadius`.
* **Forceload grace period**: a team's forceloads can stay loaded for a while after the last member went offline.
* **Membership changes are event-driven** and apply in the same server tick (they were polled every 3 seconds, so a
  quick join and leave could be missed).
* Team forceloads behave like OPAC forceloads (random ticks and natural spawning); late joiners get all admin-set
  team options; sub-config ids of non-ASCII team names are unique; `/teamclaims create` and
  `/oparties create <teamname>` share one validated create path.
* Faster and more robust: indexed claim tracking, batched claim limit syncs, team config files saved off the main
  thread, and corrupt team config files are preserved instead of overwritten.
* 44 automated gametests, run on both loaders.
* The issue tracker and source links of the mod metadata point to this fork.

### 1.0.0

* First release, Fabric 1.21.1 only: Team Claims on top of Open Parties and Claims 0.31.6.
* Team sub-config `team_<name>` for every party member, shared claim color, name and protection settings (owner and
  admins edit them), shared claim and forceload budget, every member may unclaim and forceload team claims, team
  forceloads while any member is online, and automatic claim transfer to the party owner when a member leaves.
* `/teamclaims create <name>` and `/oparties create <teamname>`.
