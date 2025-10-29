This project demonstrates how to build and verify a **Merkle Tree** using Java and Spring Boot.
It includes APIs to:
- Generate a Merkle Root
- Verify modified transactions
- Generate and verify a Merkle Proof for a given transaction

Features
- Generate Merkle Root from transactions
- Verify if two transaction sets are identical
- Generate Merkle Proof for a single transaction
- Verify whether a transaction exists in the Merkle Tree

Tech Stack
- Java 17+
- Spring Boot 3+
- Maven

API Endpoints
- /api/merkle/root
- /api/merkle/check

Build and run
- mvn spring-boot:run


