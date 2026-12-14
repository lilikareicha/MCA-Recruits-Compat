# MCA Recruits (Minecraft 1.21.1, NeoForge)

Villagers from MCA Reborn keep their look and name when Villager Recruits turns them into recruits.

Status: 1.4.0, not compiled or tested yet.

## What it does
- When an MCA villager becomes a recruit (work table, hiring through a noble, or becoming a noble),
  its genes, skin, face, eye colour, clothes, hair, traits and height/width are copied onto the recruit
  and saved with it.
- Those recruits are drawn with MCA's own skin, face, clothing and hair layers, at the villager's size.
  Female villagers keep their body shape, and MCA's armour models are used so chestplates fit.
- The MCA name is kept (Recruits already copies the villager's name).
- Family links (1.1): the recruit takes over the villager's ID, so MCA's family tree, marriages
  (to you or to villagers), parents and children stay linked to it. When the recruit dies, its
  family is told like for a villager: the node is marked deceased, relatives grieve and a spouse
  becomes a widow or widower.
- Appearance (1.2, 1.4): an "Appearance" button under the left-hand command buttons in the recruit
  inventory screen opens MCA's own villager editor on the recruit, with only the General and Body
  pages (body, face, skin, eyes, hair, clothes, name, family tree fields). Its Library button
  opens MCA's Skin Library, so custom outfits and hair from it work too. The button only shows for
  the recruit's owner (or an operator). Age, profession, personality, traits and debug values (mood,
  hearts, infection) can't be changed for recruits; the server ignores them too.
- Interact (1.3): an "Interact" button under the right-hand command buttons (above Promote) opens
  MCA's interaction screen, which shows the recruit type (Recruit, Bowman...) instead of a job: talk and
  dialogue choices, gifts, adopt, divorce, and the hearts, mood and personality they change, saved on
  the recruit. Buttons that would move or control the villager (follow, stay, chores, go home, trade,
  inventory, ride, procreate...) are blocked with a message; use the Recruits commands for those.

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
- Recruits hired with 1.0 got a new ID, so they have no family links. Only villagers hired with 1.1
  or later keep them.
- MCA's villager-only actions (talking, gifts, whistle to call your spouse) don't work on recruits.
- If a recruit's MCA spouse (a villager) dies, the recruit's own entry isn't changed to widowed.
- Renaming a recruit doesn't rename it in the family tree.
