# TP 4 : Hibernate

Ce projet couvre les deux travaux Salle et Machine.

- Architecture Microservices, TP 4
- Développement JakartaEE Spring, TP 4

Lancez `mvn test` puis `mvn compile exec:java`. La démonstration crée une salle et une machine, compare HQL et SQL pour une plage d’achat, change la marque et supprime la machine. Les tests utilisent H2 par défaut.

Pour MySQL, créez une base dédiée au TP et renseignez `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` dans votre environnement. Lancez la démonstration avec `mvn compile exec:java`. Les tests d’intégration sont prévus pour une base H2 vide.
