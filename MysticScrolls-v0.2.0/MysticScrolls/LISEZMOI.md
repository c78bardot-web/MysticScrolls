# Mystic Scrolls — V0.2.0 Complete (Minecraft Java 1.12.2 / Forge)

## Nouveautés & correctifs intégrés dans cette archive
1. **3 textures animées `32×256` (8 frames de `32×32`) + fichiers `.mcmeta`** :
   - `textures/items/scroll_infection.png` + `scroll_infection.png.mcmeta`
   - `textures/items/scroll_void.png` + `scroll_void.png.mcmeta`
   - `textures/items/scroll_lightning.png` + `scroll_lightning.png.mcmeta`
2. **Cocon noir 3D texturé & modèle Blockbench** :
   - `textures/entity/infected_cocoon.png` (`256×128`) et `infected_cocoon_glow.png` (`256×128`)
   - `blockbench/infected_cocoon_textured.bbmodel`
   - `ModelInfectedCocoon.java` et `RenderInfectedCocoon.java` (UVs exacts + passe émissive pulsante)
3. **Correctifs de code Java** :
   - **`PacketBeam.java` / `CommonProxy.java` / `ClientProxy.java`** : suppression des imports client côté serveur dédié (délégation via `MysticScrolls.proxy.handleBeam`).
   - **`ServerEvents.java`** : réinitialisation de l'invisibilité et de l'invulnérabilité à la reconnexion si une possession avait été interrompue.
   - **`PowerLogic.java`** : orientation du cocon selon le regard du joueur (`setPositionAndRotation`).
   - **`PlayerPowers.java`** : réinitialisation de `void_walk` dans `clearStates`.
   - **`GuiPowers.java`** : sous-titre du Vide mis à jour.
   - **Versions & langues** : `0.2.0` alignée dans `build.gradle`, `mcmod.info` et `MysticScrolls.java` ; `fr_fr.lang` et `en_us.lang` complets.
4. **Dépôt GitHub propre** :
   - Seul `.github/workflows/build.yml` à la racine est conservé (doublon supprimé).
