package ecommerce.calvao.Controller;

import ecommerce.calvao.Model.Produto;
import ecommerce.calvao.Service.ProductAPI;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class ProdutoDetalheController {

    @FXML private ImageView produtoImage;
    @FXML private Label placeholderLabel;
    @FXML private HBox thumbnailsContainer;
    
    @FXML private Label nomeLabel;
    @FXML private Label precoOriginalLabel;
    @FXML private Label precoAtualLabel;
    @FXML private Label descontoBadge;
    @FXML private Label descricaoLabel;
    
    @FXML private Label estoqueLabel;
    @FXML private Label ratingLabel;
    @FXML private Label qtdLabel;

    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final ProductAPI productAPI = new ProductAPI();
    
    private int quantidadeAtual = 1;
    private int estoqueMaximo = 1;

    public void setProduto(Produto produtoBasico) {
        // 1. CARREGAMENTO IMEDIATO (O que já veio da lista)
        nomeLabel.setText(produtoBasico.getName());
        carregarImagemPrincipal(produtoBasico.getMainImage());
        setupPrecos(produtoBasico);
        
        // Texto temporário enquanto carrega
        descricaoLabel.setText("Carregando descrição completa...");
        estoqueLabel.setText("Verificando estoque...");

        // 2. BUSCA NA API (Para pegar Descrição e Dados Atualizados)
        productAPI.fetchProductById(produtoBasico.getId())
            .thenAccept(produtoCompleto -> {
                if (produtoCompleto != null) {
                    Platform.runLater(() -> {
                        // Atualiza a descrição
                        if (produtoCompleto.getDescription() != null && !produtoCompleto.getDescription().isBlank()) {
                            descricaoLabel.setText(produtoCompleto.getDescription());
                        } else {
                            descricaoLabel.setText("Sem descrição detalhada.");
                        }

                        // Atualiza estoque e rating
                        this.estoqueMaximo = produtoCompleto.getStockQuantity();
                        estoqueLabel.setText("Estoque: " + estoqueMaximo + " unidades disponíveis");
                        ratingLabel.setText("Avaliação: ⭐ " + produtoCompleto.getRating());
                        
                        // Carrega galeria de imagens
                        setupGaleriaImagens(produtoCompleto);
                    });
                }
            })
            .exceptionally(ex -> {
                Platform.runLater(() -> {
                    descricaoLabel.setText("Não foi possível carregar a descrição.");
                    ex.printStackTrace();
                });
                return null;
            });
    }

    private void carregarImagemPrincipal(String url) {
        if (url != null && !url.isBlank()) {
            if (url.endsWith(".webp")) url = url.replace(".webp", ".jpg");
            try {
                Image img = new Image(url, true);
                produtoImage.setImage(img);
                placeholderLabel.setVisible(false);
            } catch (Exception e) {
                placeholderLabel.setVisible(true);
            }
        } else {
            produtoImage.setImage(null);
            placeholderLabel.setVisible(true);
        }
    }

    private void setupGaleriaImagens(Produto produto) {
        thumbnailsContainer.getChildren().clear();
        
        if (produto.getMainImage() != null) {
            criarMiniatura(produto.getMainImage());
        }

        if (produto.getImages() != null) {
            for (String url : produto.getImages()) {
                if (!url.equals(produto.getMainImage())) {
                    criarMiniatura(url);
                }
            }
        }
    }

    private void criarMiniatura(String url) {
        if (url == null || url.isBlank()) return;
        if (url.endsWith(".webp")) url = url.replace(".webp", ".jpg");

        ImageView thumb = new ImageView(new Image(url, 80, 80, true, true));
        thumb.setFitWidth(60);
        thumb.setFitHeight(60);
        thumb.setPreserveRatio(true);
        
        StackPane thumbContainer = new StackPane(thumb);
        thumbContainer.setStyle("-fx-border-color: #ddd; -fx-border-radius: 4; -fx-padding: 5; -fx-cursor: hand; -fx-background-color: white;");
        thumbContainer.setPrefSize(70, 70);

        String finalUrl = url;
        thumbContainer.setOnMouseClicked(e -> carregarImagemPrincipal(finalUrl));

        thumbnailsContainer.getChildren().add(thumbContainer);
    }

    private void setupPrecos(Produto produto) {
        if (produto.isIsPromotionActive() && produto.getPromotionalPrice() > 0) {
            precoOriginalLabel.setText(CURRENCY.format(produto.getPrice()));
            precoOriginalLabel.setVisible(true);
            precoAtualLabel.setText(CURRENCY.format(produto.getPromotionalPrice()));
            
            int desc = produto.getDiscountPercentage();
            if (desc == 0) desc = (int) Math.round((1 - (produto.getPromotionalPrice() / produto.getPrice())) * 100);
            
            descontoBadge.setText(desc + "% OFF");
            descontoBadge.setVisible(true);
        } else {
            precoAtualLabel.setText(CURRENCY.format(produto.getPrice()));
            precoOriginalLabel.setVisible(false);
            descontoBadge.setVisible(false);
        }
    }

    @FXML
    private void aumentarQtd() {
        if (quantidadeAtual < estoqueMaximo) {
            quantidadeAtual++;
            qtdLabel.setText(String.valueOf(quantidadeAtual));
        }
    }

    @FXML
    private void diminuirQtd() {
        if (quantidadeAtual > 1) {
            quantidadeAtual--;
            qtdLabel.setText(String.valueOf(quantidadeAtual));
        }
    }

    @FXML
    private void handleVoltar() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ecommerce/calvao/View/CatalogoView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) nomeLabel.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}