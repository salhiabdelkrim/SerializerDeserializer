# Introduction au Projet jsonlib

## Contexte et Objectifs

Ce projet s'inscrit dans le cadre du cours **Concepts Avancés en Objet** et vise à développer une bibliothèque de sérialisation/désérialisation JSON personnalisée en Java. L'objectif principal est de mettre en pratique les concepts avancés de la programmation orientée objet, notamment la **réflexion (reflection)**, les **annotations**, et la **gestion des types génériques**.

## Problématique

La sérialisation et la désérialisation de données constituent des opérations fondamentales dans les applications modernes. Bien que de nombreuses bibliothèques externes (comme Gson ou Jackson) offrent des solutions robustes, ce projet propose une implémentation personnalisée pour mieux comprendre les mécanismes sous-jacents et maîtriser les concepts avancés du langage Java.

### Défis Identifiés
- Manipulation avancée de la réflexion pour analyser les classes dynamiquement
- Gestion des objets imbriqués et des collections (tableaux et listes)
- Respect des annotations personnalisées pour les surcharges de noms de champs
- Conversion réversible des valeurs (notamment les espaces en tirets bas)
- Support des génériques et inférence des types d'éléments de collections

## Solution Proposée

La solution repose sur une architecture modulaire composée de trois composants principaux :

1. **Introspecteurs (Introspectors)** : Analysent les classes et identifient les champs selon leur type (simple, objet, collection).

2. **Informations de Champs (FieldInfo)** : Représentent les métadonnées des champs avec support pour les annotations personnalisées (`@FieldName`, `@Ignore`).

3. **Sérialiseur et Désérialiseur** : Convertissent les objets Java en JSON et inversement, en respectant les alias de champs et les transformations de valeurs.

## Structure du Projet

Le projet est organisé selon le standard Maven/Java :

```
src/
├── com/company/test/              # Classes de test (DTOs)
│   ├── CoursDTO.java
│   ├── ProgramDTO.java
│   ├── StudentDTO.java
│   └── MainClass.java
├── com/company/jsonlib/            # Bibliothèque JSON
│   ├── JsonTool.java              # Façade publique
│   ├── annotations/               # Annotations personnalisées
│   │   ├── FieldName.java
│   │   └── Ignore.java
│   ├── fields/                    # Métadonnées des champs
│   │   ├── FieldInfo.java
│   │   ├── SimpleTypeFieldInfo.java
│   │   ├── ObjectTypeFieldInfo.java
│   │   └── CollectionTypeFieldInfo.java
│   └── instrospectors/            # Analyseurs et (dé)sérialiseurs
│       ├── Introspector.java
│       ├── SerialisationIntrospector.java
│       └── DeserialisationIntrospector.java
└── uml/
    └── class-diagram.png         # Diagramme UML
```

## Fonctionnalités Clés

✓ **Sérialisation d'objets** : Conversion de DTOs en JSON valide  
✓ **Désérialisation de JSON** : Parsing et construction d'objets typés  
✓ **Support des objets imbriqués** : Gestion récursive des associations  
✓ **Support des collections** : Tableaux et listes avec types génériques  
✓ **Annotations personnalisées** : Renommage de champs (`@FieldName`) et exclusion (`@Ignore`)  
✓ **Transformation des valeurs** : Conversion réversible espaces ↔ tirets bas  

## Résultat Attendu

À la fin de ce projet, les étudiants auront :

- Maîtrisé l'API de réflexion Java et ses subtilités (accès aux champs, instantiation dynamique)
- Compris l'utilisation pratique des annotations et de la métaprogrammation
- Implémenté un parseur JSON récursif et robuste
- Géré les types génériques et l'inférence de types
- Appliqué les principes SOLID (Single Responsibility, Open/Closed) dans la conception

---

**Auteur** : Abdelkrim Salhi - Mohamadou Khadafi Hassan - Haithem Sissaoui
**Date** : Automne 2025  
**Cours** : Concepts Avancés en Objet
