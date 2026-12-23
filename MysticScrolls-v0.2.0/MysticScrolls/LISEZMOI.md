# Mystic Scrolls — V0.2.0 (Minecraft Java 1.12.2 / Forge)

Contenu de cette version :
- **Parchemin de Foudre** : sphères électriques, foudre ciblée, surcharge, laser, armes chargées
- **Parchemin d'Infection** : possession totale des créatures & **cocon noir 3D texturé** avec passe émissive pulsante (fissure cramoisie, veines & runes bleues)
- **Parchemin du Vide** : déchirure, transposition, puits gravitationnel, stase dimensionnelle & marche du Vide

## Structure du dépôt GitHub
- `.github/workflows/build.yml` : workflow GitHub Actions (Java 8 Temurin, Gradle 4.9, `working-directory: MysticScrolls`)
- `MysticScrolls/` : sources complètes du mod Forge 1.12.2 (mappings `stable_39-1.12`)
- `MysticScrolls/src/main/resources/assets/mysticscrolls/textures/entity/` : `infected_cocoon.png` et `infected_cocoon_glow.png` (`256×128`)
- `blockbench/infected_cocoon_textured.bbmodel` : modèle Blockbench avec UVs exacts et texture intégrée

## Correctifs intégrés dans cette archive
- **Suppression du workflow dupliqué** `MysticScrolls/.github/workflows/build.yml` (seul `.github/workflows/build.yml` à la racine est conservé).
- **Sécurité serveur dédié dans `PacketBeam.java`** : suppression des imports client (`Minecraft`, `ClientState`) et délégation via `MysticScrolls.proxy.handleBeam(...)` (`CommonProxy` / `ClientProxy`), comme `PacketSync`.
- **Sécurité de reconnexion dans `ServerEvents.onLogin`** : si le joueur avait une possession active interrompue (ex. crash serveur), réinitialisation de l'invisibilité et de l'invulnérabilité en plus de `clearPossession`.
- **Correctifs V0.2.0 déjà intégrés** : orientation du cocon selon le regard du joueur (`setPositionAndRotation` dans `PowerLogic.java`), réinitialisation de `void_walk` dans `PlayerPowers.clearStates`, sous-titre du Vide mis à jour dans `GuiPowers`, version `0.2.0` alignée dans `build.gradle`, `mcmod.info` et `MysticScrolls.java`, fichiers `fr_fr.lang` et `en_us.lang` complets.

## Point d'attention lors de la réintégration sur GitHub
- **Ne pas écraser** `MysticScrolls/src/main/resources/assets/mysticscrolls/textures/items/scroll_infection.png` et `scroll_void.png` s'ils sont déjà présents sur ton dépôt GitHub (seul `scroll_lightning.png` figurait dans l'archive source).
