# GesMarche Backend (Spring Boot)

## Prérequis
- Java 17+
- Maven 3.9+
- MySQL 8+

## Configuration
Editez `src/main/resources/application.yml` pour vos identifiants MySQL.

## Lancer
```
mvn -q -f backend_eclipse/pom.xml spring-boot:run
```

## API principales
- Authentification: `POST /api/auth/register`, `POST /api/auth/login` -> retourne un JWT (`Authorization: Bearer <token>`)
- Infrastructures: CRUD sur `/api/infrastructures` (DELETE réservé à ADMIN)
- Équipements: CRUD sur `/api/equipements` (DELETE réservé à ADMIN)

## Base de données
Fichier SQL: `backend_eclipse/db/schema.sql`

Exécutez-le dans MySQL:
```
mysql -u root -p < backend_eclipse/db/schema.sql
```

Comptes exemples:
- admin / admin123 (ADMIN)
- supervisor / super123 (SUPERVISOR)


