# edi-app

edi-app est une application Spring Boot permettant l'importation en masse de produits via des fichiers CSV, avec gestion des erreurs et reporting détaillé.

## Fonctionnalités principales
- API REST pour l'import de produits depuis un fichier CSV
- Importation par lots (batch) avec gestion des erreurs ligne par ligne
- Utilisation de JDBC pour l'insertion rapide en base de données
- Support des conversions de types et validations personnalisées
- Gestion des statuts de produits via une énumération
- Suivi du résultat d'import (succès, erreurs, lignes traitées)

## Technologies utilisées
- Java 17+
- Spring Boot
- Spring Data JPA
- H2 Database (pour le développement/test)
- Apache Commons CSV
- Lombok

## Démarrage rapide

1. **Cloner le dépôt**
   ```bash
   git clone <url-du-repo>
   cd edi-app
   ```
2. **Lancer l'application**
   ```bash
   ./mvnw spring-boot:run
   ```
3. **Accéder à l'API d'import**
   - Endpoint : `POST /api/products/import`
   - Type de contenu : `multipart/form-data`
   - Champ attendu : `file` (fichier CSV avec en-tête)

## Exemple de format CSV attendu
```csv
code,name,description,basePrice,discountAmount,discountRate,currency,stockQuantity,stockMinimum,stockMaximum,weight,height,width,depth,brand,category,status,manufacturingDate,expiryDate,isActive,isTaxable,createdBy,updatedBy
P001,Produit 1,Description,100.00,10.00,5.00,EUR,50,10,100,1.2,10,5,2,MarqueA,CategorieA,ACTIVE,2023-01-01,2024-01-01,true,false,admin,admin
```

## Structure du projet
- `controller/` : Contrôleurs REST
- `entity/` : Entités JPA
- `repository/` : Repositories Spring Data
- `service/` : Logique métier et import CSV
- `utils/` : Utilitaires de conversion/validation CSV

## Configuration
La configuration par défaut utilise une base H2 en mémoire (voir `src/main/resources/application.properties`).

## Tests
Lancer les tests avec :
```bash
./mvnw test
```
