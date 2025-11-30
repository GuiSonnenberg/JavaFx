package ecommerce.calvao.Service;

import ecommerce.calvao.Model.Produto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ProductAPI {

    // URL da API no Railway
    private static final String BASE_URL = "https://apicalvaodecria-production.up.railway.app/api/v1/products";
    
    // Se estiver rodando local, use:
    // private static final String BASE_URL = "http://localhost:3000/api/v1/products";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CompletableFuture<List<Produto>> fetchProducts(Double minPrice, Double maxPrice, String searchTerm) {
        StringBuilder uriBuilder = new StringBuilder(BASE_URL).append("?limit=25&page=1"); 
        
        if (minPrice != null) {
            uriBuilder.append("&minPrice=").append(minPrice); 
        }
        if (maxPrice != null) {
            uriBuilder.append("&maxPrice=").append(maxPrice); 
        }
        
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            try {
                String encodedSearch = java.net.URLEncoder.encode(searchTerm.trim(), java.nio.charset.StandardCharsets.UTF_8.toString());
                uriBuilder.append("&search=").append(encodedSearch); 
            } catch (UnsupportedEncodingException e) {
            }
        }

        uriBuilder.append("&sortBy=price&order=asc"); 

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uriBuilder.toString()))
                .header("Accept", "application/json")
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> response.body())
                .thenApply(this::parseProducts);
    }

    // --- NOVO MÉTODO: BUSCAR PRODUTO POR ID (COM DESCRIÇÃO) ---
    public CompletableFuture<Produto> fetchProductById(String id) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .header("Accept", "application/json")
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body)
                .thenApply(body -> {
                    try {
                        JsonNode root = objectMapper.readTree(body);
                        JsonNode dataNode = root.get("data"); // A API devolve o objeto dentro de 'data'
                        return objectMapper.treeToValue(dataNode, Produto.class);
                    } catch (Exception e) {
                        e.printStackTrace();
                        return null;
                    }
                });
    }

    private List<Produto> parseProducts(String responseBody) {
        List<Produto> produtos = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode dataNode = root.get("data");

            if (dataNode != null && dataNode.isArray()) {
                for (JsonNode productNode : dataNode) {
                    Produto p = objectMapper.treeToValue(productNode, Produto.class);
                    produtos.add(p);
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao parsear JSON: " + e.getMessage());
            e.printStackTrace();
        }
        return produtos;
    }
}