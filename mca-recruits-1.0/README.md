# MCA Recruits (Minecraft 1.21.1, NeoForge)

Villagers from MCA Reborn keep their look and name when Villager Recruits turns them into recruits.

Status: 1.0.0, not compiled or tested yet.

## What it does
- When an MCA villager becomes a recruit (work table, hiring through a noble, or becoming a noble),
  its genes, skin, face, eye colour, clothes, hair, traits and height/width are copied onto the recruit
  and saved with it.
- Those recruits are drawn with MCA's own skin, face, clothing and hair layers, at the villager's size.
  Female villagers keep their body shape, and MCA's armour models are used so chestplates fit.
- The MCA name is kept (Recruits already copies the villager's name).
- Armour, held items, TaCZ guns, the gun arm poses and going prone (Recruits x TaCZ) still work.
- Recruits that did not come from an MCA villager (patrols, recruits spawned at a noble, recruits hired
  before this mod was installed) keep the normal Recruits look.

## Build it online (no installs)
1. Make a new GitHub repository, for example `mca-recruits`.
2. Upload everything in this folder, including the hidden `.github` folder.
   If `.github` does not upload, use Add file > Create new file, name it
   `.github/workflows/build.yml` and paste the contents in.
3. Open the Actions tab, wait for "Build mod" to finish, and download `mcarecruits-jar`.

## Install
Put the jar in `mods` with NeoForge 1.21.1, Villager Recruits 1.15.2 and MCA Reborn
(written against MCA 7.7.30 to 7.7.37). On a server, everyone needs it.

## How it is built
MCA Reborn can't be downloaded by build tools, so `src/mcaStubs` holds outlines of the few MCA
classes this mod uses. They are only used to compile and are not in the jar. If a future MCA version
renames one of them, the game logs an error and recruits fall back to the Recruits look
(or, for a renamed method, the mod needs an update).

## Not done yet
- Recruits' team colour and companion clothing are not drawn over MCA recruits.
- Family links (spouse, children) stay with the old villager, not the recruit.
- No way to change a recruit's MCA clothes or hair yet.
