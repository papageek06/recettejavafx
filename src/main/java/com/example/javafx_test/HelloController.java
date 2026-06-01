package com.example.javafx_test;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class HelloController {
    @FXML
    private ListView<Recette> recettes;

    @FXML
    private TextField title;

    @FXML
    private TextArea ingredients;

    @FXML
    private TextArea instructions;

    @FXML
    private TextField preparationTime;

    @FXML
    private TextArea preview;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Label status;

    public void initialize() {
        recettes.getItems().addAll(
                new Recette(
                        "Pates carbonara",
                        "Pates, oeufs, parmesan, lardons",
                        "Cuire les pates. Melanger les oeufs et le parmesan. Ajouter les lardons puis assembler.",
                        "25 minutes"
                ),
                new Recette(
                        "Salade composee",
                        "Salade, tomates, concombre, feta, huile d'olive",
                        "Laver et couper les legumes. Ajouter la feta puis assaisonner.",
                        "15 minutes"
                ),
                new Recette(
                        "Gateau au chocolat",
                        "Chocolat, beurre, sucre, oeufs, farine",
                        "Faire fondre le chocolat et le beurre. Melanger les ingredients puis cuire au four.",
                        "45 minutes"
                )
        );

        updateSelectionActions(false);

        recettes.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldRecipe, newRecipe) -> displayRecipe(newRecipe));

        status.setText("Recettes chargees");
    }

    @FXML
    private void addRecipe() {
        if (!isFormValid()) {
            return;
        }

        Recette recipe = new Recette(
                title.getText().trim(),
                ingredients.getText().trim(),
                instructions.getText().trim(),
                preparationTime.getText().trim()
        );

        recettes.getItems().add(recipe);
        recettes.getSelectionModel().select(recipe);
        status.setText("Recette ajoutee : " + recipe.getTitle());
    }

    @FXML
    private void editRecipe() {
        Recette selectedRecipe = recettes.getSelectionModel().getSelectedItem();
        if (selectedRecipe == null || !isFormValid()) {
            return;
        }

        selectedRecipe.setTitle(title.getText().trim());
        selectedRecipe.setIngredients(ingredients.getText().trim());
        selectedRecipe.setInstructions(instructions.getText().trim());
        selectedRecipe.setPreparationTime(preparationTime.getText().trim());
        recettes.refresh();
        updatePreview(selectedRecipe);
        status.setText("Recette modifiee : " + selectedRecipe.getTitle());
    }

    @FXML
    private void deleteRecipe() {
        Recette selectedRecipe = recettes.getSelectionModel().getSelectedItem();
        if (selectedRecipe == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Suppression d'une recette");
        confirmation.setHeaderText("Supprimer la recette \"" + selectedRecipe.getTitle() + "\" ?");
        confirmation.setContentText("Cette action est definitive.");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            recettes.getSelectionModel().clearSelection();
            recettes.getItems().remove(selectedRecipe);
            clearForm();
            status.setText("Recette supprimee : " + selectedRecipe.getTitle());
        }
    }

    @FXML
    private void displayAbout() {
        Alert about = new Alert(Alert.AlertType.INFORMATION);
        about.setTitle("A propos");
        about.setHeaderText("Carnet de recettes");
        about.setContentText("Version 1.0\nAuteur : Marc");
        about.showAndWait();
        status.setText("Informations sur l'application affichees");
    }

    @FXML
    private void exit() {
        Platform.exit();
    }

    private void displayRecipe(Recette recipe) {
        boolean hasSelection = recipe != null;
        updateSelectionActions(hasSelection);

        if (!hasSelection) {
            return;
        }

        title.setText(recipe.getTitle());
        ingredients.setText(recipe.getIngredients());
        instructions.setText(recipe.getInstructions());
        preparationTime.setText(recipe.getPreparationTime());
        updatePreview(recipe);
        status.setText("Recette selectionnee : " + recipe.getTitle());
    }

    private void updatePreview(Recette recipe) {
        preview.setText(
                "Titre : " + recipe.getTitle()
                        + "\n\nIngredients :\n" + recipe.getIngredients()
                        + "\n\nInstructions :\n" + recipe.getInstructions()
                        + "\n\nTemps de preparation : " + recipe.getPreparationTime()
        );
    }

    private void updateSelectionActions(boolean enabled) {
        editButton.setDisable(!enabled);
        deleteButton.setDisable(!enabled);
    }

    private boolean isFormValid() {
        if (!title.getText().isBlank()) {
            return true;
        }

        Alert warning = new Alert(Alert.AlertType.WARNING);
        warning.setTitle("Titre obligatoire");
        warning.setHeaderText("La recette ne peut pas etre enregistree");
        warning.setContentText("Veuillez saisir un titre.");
        warning.showAndWait();
        status.setText("Action annulee : titre manquant");
        return false;
    }

    private void clearForm() {
        title.clear();
        ingredients.clear();
        instructions.clear();
        preparationTime.clear();
        preview.clear();
    }
}
