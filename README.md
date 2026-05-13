# FirstChain ⛓️

A simple, interactive blockchain implementation in Java with a web-based explorer.

## Features
- **SHA-256 Hashing**: Each block has a unique digital fingerprint.
- **Proof of Work (Mining)**: Blocks require computational work to be added to the chain.
- **Chain Validation**: Built-in logic to ensure data integrity and detect tampering.
- **Web API**: Built-in Java HTTP server serving blockchain data as JSON.
- **Web Dashboard**: A modern, interactive UI to view the chain and mine new blocks in real-time.

## Prerequisites
- Java JDK 8 or higher.
- `gson-2.6.2.jar` (included in `/lib`).

## How to Run
1. Compile the project:
   ```bash
   javac -cp ".;lib/gson-2.6.2.jar" *.java
   ```
2. Start the server:
   ```bash
   java -cp ".;lib/gson-2.6.2.jar" FirstChain
   ```
3. Open `index.html` in your browser to view the Explorer!

## API Endpoints
- `GET /api/blockchain`: Returns the full blockchain as JSON.
- `POST /api/mine`: Mines a new block (pass data as request body).

---
*Based on the "Creating Your First Blockchain with Java" tutorial.*
