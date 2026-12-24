# Mystic Scrolls — V0.2.6 (Minecraft Java 1.12.2 / Forge)

## Correctifs & améliorations de la V0.2.6 (depuis V0.2.5)
1. **Rendu & caméra pendant la possession** :
   - `BeamAndChargeRenderer.java` : caméra calculée sur `mc.getRenderViewEntity()` (corrige le décalage des faisceaux/déchirures spatiales en possession) + sauvegarde/restauration de la lightmap (`OpenGlHelper.lastBrightnessX/Y`).
   - `RenderInfectedCocoon.java` : restauration de `GlStateManager.depthFunc(GL11.GL_LEQUAL)` après le rendu des veines sur les mobs possédés + sauvegarde/restauration de la lightmap dans `LayerInfectedEyes` et `renderPossessedMobEyes`.
   - `BlueGlintRenderer.java`, `RenderElectricBall.java`, `RenderVoidEntities.java` : sauvegarde/restauration propre de la lightmap (`lastBrightnessX/Y`).
2. **Sélecteur rapide (`Alt + Molette` / `Alt + Clic gauche`) & HUD** :
   - `ClientState.java` : réinitialisation de `selectedSkillIndex` lors d'un changement de pouvoir ou d'entrée/sortie de possession.
   - `ClientEvents.java` : mise en surbrillance visuelle du sort sélectionné dans le HUD (`▸ ` + couleur dorée sur les lignes blanches), bornage strict de `selectedSkillIndex` selon le pouvoir/mob actif et correction de l'action `Alt + Clic gauche` en mode Infection (avec ou sans compétence 2).
3. **Possession & stabilité serveur** :
   - `PowerLogic.java` : restauration systématique de `noClip = false` et `setNoAI(false)` en fin de possession (Ender Dragon inclus) et suppression de la variable inutilisée `far` dans `voidSwapOrBlink`.
   - `PacketPossessInput.java` : assainissement des paquets (`NaN`/`Infinity`, bornage de `forward`/`strafe`/`pitch`), limite de distance autour du cocon (`96` blocs pour l'Ender Dragon, `64` blocs pour les autres mobs) pour éviter la perte de suivi d'entité, et clarification du commentaire de rotation de l'Ender Dragon (sans inverser `getLookVec()` ni la caméra).
   - `ServerEvents.java` : calcul de `getDistanceSq(cocoon)` avant `player.setPosition(...)` afin que le recalage client du joueur dans le cocon fonctionne réellement.
4. **Versions & documentation** :
   - Version `0.2.6` alignée dans `build.gradle`, `mcmod.info`, `MysticScrolls.java` et `LISEZMOI.md`.
   - `projet_complet.txt` régénéré à partir des fichiers de la V0.2.6.

---

## Historique V0.2.0
1. **3 textures animées `32×256` (8 frames de `32×32`) + fichiers `.mcmeta`** :
   - `textures/items/scroll_infection.png` + `scroll_infection.png.mcmeta`
   - `textures/items/scroll_void.png` + `scroll_void.png.mcmeta`
   - `textures/items/scroll_lightning.png` + `scroll_lightning.png.mcmeta`
2. **Cocon noir 3D texturé & modèle Blockbench** :
   - `textures/entity/infected_cocoon.png` (`256×128`) et `infected_cocoon_glow.png` (`256×128`)
   - `blockbench/infected_cocoon_textured.bbmodel`
   - `ModelInfectedCocoon.java` et `RenderInfectedCocoon.java` (UVs exacts + passe émissive pulsante)
3. **Correctifs de base (V0.2.0)** :
   - `PacketBeam.java` / `CommonProxy.java` / `ClientProxy.java` : délégation client via proxy serveur-safe.
   - `ServerEvents.java` : réinitialisation d'invisibilité/invulnérabilité à la reconnexion.
   - `PowerLogic.java` : orientation du cocon selon le regard du joueur.
   - `PlayerPowers.java` : réinitialisation de `void_walk` dans `clearStates`.
   - `GuiPowers.java` : sous-titre du Vide mis à jour.
   - Seul `.github/workflows/build.yml` à la racine est conservé.
