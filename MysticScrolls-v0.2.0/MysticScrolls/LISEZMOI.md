# Mystic Scrolls — V0.2.0 (Minecraft Java 1.12.2 / Forge)

Contenu de cette version :
- **Parchemin de Foudre** : sphères électriques, foudre ciblée, surcharge, laser, armes chargées
- **Parchemin d'Infection** : possession totale des créatures & **cocon noir 3D texturé** avec passe émissive pulsante (fissure cramoisie, veines & runes bleues)
- **Parchemin du Vide** : déchirure, transposition, puits gravitationnel, stase dimensionnelle & marche du Vide

## Structure du dépôt GitHub
- `.github/workflows/build.yml` : workflow GitHub Actions (compile avec `working-directory: MysticScrolls`)
- `MysticScrolls/` : sources complètes du mod Forge 1.12.2 (Gradle 4.9 / Java 8)
- `MysticScrolls/src/main/resources/assets/mysticscrolls/textures/entity/` : `infected_cocoon.png` et `infected_cocoon_glow.png` (`256×128`)
- `blockbench/infected_cocoon_textured.bbmodel` : modèle Blockbench 4.10 avec UVs exacts et texture intégrée

## Notes
- Pense à conserver tes propres fichiers `scroll_infection.png` et `scroll_void.png` dans `MysticScrolls/src/main/resources/assets/mysticscrolls/textures/items/` si tu les as déjà ajoutés sur GitHub (seul `scroll_lightning.png` était présent dans l'archive source).
- Correctifs intégrés : orientation du cocon selon le regard du joueur, réinitialisation de `void_walk` dans `PlayerPowers.clearStates`, sous-titre du Vide mis à jour dans `GuiPowers`, version `0.2.0` alignée dans `build.gradle` et `mcmod.info`, fichiers `fr_fr.lang` et `en_us.lang` complets.
