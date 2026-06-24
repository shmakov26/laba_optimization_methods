package org.example.laba_optimization_methods.file_managment;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.laba_optimization_methods.types.TaskLP;
import org.example.laba_optimization_methods.ui.ErrorDialog;

import java.io.File;
import java.io.IOException;

/**
 * Класс для прочитывания данных из файлов JSON
 */
public class JsonPars {
    /**
     * @param filePath путь к файлу с задачей
     * @return объект TaskLP
     */
    public static TaskLP jsonParsInClass(String filePath) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(new File(filePath), TaskLP.class);
        } catch (IOException e) {
            throw new RuntimeException();
        }
    }

    /**
     * Загружает задачу из файла
     *
     * @param stage главное окно приложения
     * @return загруженная задача или null если загрузка не удалась
     */
    public static TaskLP loadTaskLP(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберете JSON файл");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON files", "*.json")
        );

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.readValue(file, TaskLP.class);
            } catch (IOException e) {
                System.err.println("Ошибка при загрузке файла: " + e.getMessage());
                return null;
            }
        }

        return null;
    }

    public static void saveJson(TaskLP task, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить JSON файл");
        fileChooser.getExtensionFilters()
                .add(new FileChooser.ExtensionFilter("JSON files", "*.json"));
        fileChooser.setInitialFileName("task.json");

        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                mapper.writerWithDefaultPrettyPrinter()
                        .writeValue(file, task);

                System.out.println("✔ Файл сохранён: " + file.getAbsolutePath());

            } catch (Exception e) {
                ErrorDialog.showError("Ошибка сохранения", "Не удалось сохранить файл");
            }
        }
    }

}
