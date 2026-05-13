import java.util.ArrayList;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

import java.io.InputStream;
import java.util.Scanner;

public class FirstChain {
	
	public static ArrayList<Block> blockchain = new ArrayList<Block>();
	public static int difficulty = 5;

	public static void main(String[] args) throws IOException {	
		// 1. Initial Mining
		blockchain.add(new Block("Hi im the first block", "0"));
		System.out.println("Trying to Mine block 1... ");
		blockchain.get(0).mineBlock(difficulty);
		
		blockchain.add(new Block("Yo im the second block",blockchain.get(blockchain.size()-1).hash));
		System.out.println("Trying to Mine block 2... ");
		blockchain.get(1).mineBlock(difficulty);
		
		blockchain.add(new Block("Hey im the third block",blockchain.get(blockchain.size()-1).hash));
		System.out.println("Trying to Mine block 3... ");
		blockchain.get(2).mineBlock(difficulty);	
		
		System.out.println("\nBlockchain is Valid: " + isChainValid());

		// 2. Start Web Server
		HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
		server.createContext("/api/blockchain", new BlockchainHandler());
		server.createContext("/api/mine", new MineHandler());
		server.setExecutor(null); 
		server.start();
		
		System.out.println("\n🚀 Server started at http://localhost:8080/api/blockchain");
	}

	// GET Handler: Returns the blockchain
	static class BlockchainHandler implements HttpHandler {
		@Override
		public void handle(HttpExchange t) throws IOException {
			addCorsHeaders(t);
			String response = new GsonBuilder().setPrettyPrinting().create().toJson(blockchain);
			t.sendResponseHeaders(200, response.length());
			OutputStream os = t.getResponseBody();
			os.write(response.getBytes());
			os.close();
		}
	}

	// POST Handler: Mines a new block
	static class MineHandler implements HttpHandler {
		@Override
		public void handle(HttpExchange t) throws IOException {
			addCorsHeaders(t);
			
			if (t.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
				t.sendResponseHeaders(204, -1);
				return;
			}

			if (t.getRequestMethod().equalsIgnoreCase("POST")) {
				// Read data from request body
				InputStream is = t.getRequestBody();
				try (Scanner s = new Scanner(is).useDelimiter("\\A")) {
					String data = s.hasNext() ? s.next() : "New Block";
					
					// Mine the new block
					Block newBlock = new Block(data, blockchain.get(blockchain.size()-1).hash);
					System.out.println("System Mining new block: " + data);
					newBlock.mineBlock(difficulty);
					blockchain.add(newBlock);
					
					String response = "{\"status\":\"success\", \"message\":\"Block mined!\"}";
					t.getResponseHeaders().add("Content-Type", "application/json");
					t.sendResponseHeaders(200, response.length());
					OutputStream os = t.getResponseBody();
					os.write(response.getBytes());
					os.close();
				}
			} else {
				t.sendResponseHeaders(405, -1); // Method Not Allowed
			}
		}
	}

	private static void addCorsHeaders(HttpExchange t) {
		t.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
		t.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
		t.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
	}
	
	public static Boolean isChainValid() {
		Block currentBlock; 
		Block previousBlock;
		String hashTarget = new String(new char[difficulty]).replace('\0', '0');
		
		//loop through blockchain to check hashes:
		for(int i=0; i < blockchain.size(); i++) {
			currentBlock = blockchain.get(i);
			
			//compare registered hash and calculated hash:
			if(!currentBlock.hash.equals(currentBlock.calculateHash()) ){
				System.out.println("Current Hashes not equal at block " + i);			
				return false;
			}
			
			//check if hash is solved
			if(!currentBlock.hash.startsWith(hashTarget)) {
				System.out.println("Block " + i + " hasn't been mined");
				return false;
			}
			
			//compare previous hash and registered previous hash (if not genesis block)
			if (i > 0) {
				previousBlock = blockchain.get(i-1);
				if(!previousBlock.hash.equals(currentBlock.previousHash) ) {
					System.out.println("Previous Hashes not equal at block " + i);
					return false;
				}
			}
		}
		return true;
	}
}
