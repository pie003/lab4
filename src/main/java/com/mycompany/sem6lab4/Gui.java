package com.mycompany.sem6lab4;

import database.DatabaseManager;
import reactors.Reactor;
import reactors.ReactorHandler;
import reactors.JsonReactorHandler;
import reactors.YamlReactorHandler;
import reactors.XmlReactorHandler;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.ArrayList;

public class Gui extends JFrame {

    private ArrayList<Reactor> reactorsList = new ArrayList<>();

    // ------------------ Левое дерево ------------------
    private final JTree jtree;
    private final DefaultMutableTreeNode reactors;
    private DefaultTreeModel treeModel;
    private final JScrollPane scrollpane;
    private final JButton leftImportButton;
    private final JButton leftExitButton;

    // ------------------ Правая часть ------------------
    private final JButton createTablesButton;
    private final JButton calculateFuelButton;
    private final JButton aggregateCountryButton;
    private final JButton aggregateCompanyButton;
    private final JButton aggregateRegionButton;

    // JTable для отображения результата расчета топлива
    private final JTable resultTable;
    private final JScrollPane resultScrollPane;

    public Gui() {
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setSize(1100, 650);

        // ------------------ Левая панель ------------------
        JPanel leftPanel = new JPanel(new BorderLayout());
        this.reactors = new DefaultMutableTreeNode("Реакторы");
        this.treeModel = new DefaultTreeModel(reactors);
        this.jtree = new JTree(this.treeModel);
        this.scrollpane = new JScrollPane(this.jtree);
        leftPanel.add(scrollpane, BorderLayout.CENTER);

        JPanel leftBottomPanel = new JPanel(new FlowLayout());
        leftImportButton = new JButton("Импорт файла");
        leftExitButton = new JButton("Выход");
        leftBottomPanel.add(leftImportButton);
        leftBottomPanel.add(leftExitButton);
        leftPanel.add(leftBottomPanel, BorderLayout.SOUTH);

        // ------------------ Правая панель ------------------
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BorderLayout(10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // -------- Верхняя панель: кнопка расчета топлива --------
        JPanel topRightPanel = new JPanel(new BorderLayout());
        calculateFuelButton = new JButton("Рассчитать потребление топлива");
        topRightPanel.add(calculateFuelButton, BorderLayout.NORTH);

        // -------- Блок кнопок агрегации --------
        JPanel aggregationPanel = new JPanel(new GridLayout(1, 3, 10, 5));
        aggregateCountryButton = new JButton("Агрегация по стране");
        aggregateCompanyButton = new JButton("Агрегация по компании");
        aggregateRegionButton = new JButton("Агрегация по региону");
        aggregationPanel.add(aggregateCountryButton);
        aggregationPanel.add(aggregateCompanyButton);
        aggregationPanel.add(aggregateRegionButton);

        topRightPanel.add(aggregationPanel, BorderLayout.CENTER);

        // -------- Средний блок: JTable для отображения результатов --------
        resultTable = new JTable();
        resultScrollPane = new JScrollPane(resultTable);
        resultScrollPane.setPreferredSize(new Dimension(0, 300));

        // -------- Нижний блок: кнопки работы с таблицами --------
        JPanel bottomRightPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        createTablesButton = new JButton("Создать таблицы");
        JButton dropTablesButton = new JButton("Удалить таблицы");
        JButton importToDbButton = new JButton("Импортировать данные");
        JButton saveBurnupButton = new JButton("Записать коэффициент выгорания");
        bottomRightPanel.add(createTablesButton);
        bottomRightPanel.add(dropTablesButton);
        bottomRightPanel.add(importToDbButton);
        bottomRightPanel.add(saveBurnupButton);

        // -------- Объединяем правую панель --------
        JPanel rightContentPanel = new JPanel(new BorderLayout(10, 10));
        rightContentPanel.add(topRightPanel, BorderLayout.NORTH);
        rightContentPanel.add(resultScrollPane, BorderLayout.CENTER);
        rightContentPanel.add(bottomRightPanel, BorderLayout.SOUTH);
        rightPanel.add(rightContentPanel, BorderLayout.CENTER);

        // ------------------ Разделитель ------------------
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(350); 
        this.add(splitPane);

        // ------------------ Действия кнопок ------------------
        leftExitButton.addActionListener((ActionEvent e) -> System.exit(0));

        leftImportButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                try {
                    ReactorHandler yamlHandler = new YamlReactorHandler();
                    ReactorHandler jsonHandler = new JsonReactorHandler();
                    ReactorHandler xmlHandler = new XmlReactorHandler();

                    yamlHandler.setNext(jsonHandler);
                    jsonHandler.setNext(xmlHandler);

                    reactorsList = yamlHandler.handleFile(selectedFile.getPath());

                    for (Reactor reactor : reactorsList) {
                        DefaultMutableTreeNode reactorNode =
                                new DefaultMutableTreeNode(reactor.getReactorClass());

                        double burnup;
                        try {
                            burnup = reactor.getBurnup() != null && !reactor.getBurnup().isEmpty()
                                    ? Double.parseDouble(reactor.getBurnup())
                                    : 0.0;
                        } catch (NumberFormatException ex) {
                            burnup = 0.0;
                        }

                        reactorNode.add(new DefaultMutableTreeNode("Коэффициент выгорания: " + burnup));
                        reactorNode.add(new DefaultMutableTreeNode("КПД: " + reactor.getKpd()));
                        reactorNode.add(new DefaultMutableTreeNode("Обогащение: " + reactor.getEnrichment()));
                        reactorNode.add(new DefaultMutableTreeNode("Тепловая мощность: " + reactor.getTermalCapacity()));
                        reactorNode.add(new DefaultMutableTreeNode("Электрическая мощность: " + reactor.getElectricalCapacity()));
                        reactorNode.add(new DefaultMutableTreeNode("Срок службы: " + reactor.getLifeTime()));
                        reactorNode.add(new DefaultMutableTreeNode("Первая загрузка: " + reactor.getFirstLoad()));
                        reactorNode.add(new DefaultMutableTreeNode("Тип файла: " + reactor.getFileType()));

                        reactors.add(reactorNode);
                    }

                    treeModel.reload(reactors);

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Ошибка при чтении файла", "File Error",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // -------- Работа с БД --------
        createTablesButton.addActionListener(e -> {
            DatabaseManager db = new DatabaseManager();
            try {
                db.connect();
                db.executeSqlFile("sql/create_table.sql");
                JOptionPane.showMessageDialog(this, "Таблицы успешно созданы!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            } finally {
                try {
                    db.disconnect();
                } catch (Exception ignored) {}
            }
        });

        dropTablesButton.addActionListener(e -> {
            DatabaseManager db = new DatabaseManager();
            try {
                db.connect();
                db.executeSqlFile("sql/drop_table.sql");
                JOptionPane.showMessageDialog(this, "Таблицы удалены!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            } finally {
                try {
                    db.disconnect();
                } catch (Exception ignored) {}
            }
        });

        importToDbButton.addActionListener(e -> {
            DatabaseManager db = new DatabaseManager();
            try {
                db.connect();
                db.importFromExcel("xlsx/reactors_details.xlsx", "reactor");
                db.importFromExcel("xlsx/reactors_details.xlsx", "kium");
                db.importFromExcel("xlsx/reactors_details.xlsx", "operators");
                db.importFromExcel("xlsx/reactors_details.xlsx", "status");
                db.importFromExcel("xlsx/reactors_details.xlsx", "owners");
                db.importFromExcel("xlsx/reactors_details.xlsx", "regions");
                db.importFromExcel("xlsx/reactors_details.xlsx", "countries");

                JOptionPane.showMessageDialog(this, "Импорт выполнен успешно!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка импорта", JOptionPane.ERROR_MESSAGE);
            } finally {
                try {
                    db.disconnect();
                } catch (Exception ignored) {}
            }
        });

        saveBurnupButton.addActionListener(e -> {
            DatabaseManager db = new DatabaseManager();
            try {
                db.connect();

                if (reactorsList.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Список реакторов пуст!", "Внимание",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                for (Reactor r : reactorsList) {
                    db.executePreparedStatement(
                            "INSERT INTO burnup (reactor_type, burnup) VALUES (?, ?)",
                            r.getReactorClass(),
                            Double.parseDouble(r.getBurnup())
                    );
                }

                JOptionPane.showMessageDialog(this, "Коэффициенты выгорания записаны!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            } finally {
                try {
                    db.disconnect();
                } catch (Exception ignored) {}
            }
        });

        calculateFuelButton.addActionListener(e -> {
            DatabaseManager db = new DatabaseManager();
            try {
                db.connect();
                DefaultTableModel model = db.executeQueryAndReturnTableModel("sql/calculate_fuel.sql");
                resultTable.setModel(model);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            } finally {
                try {
                    db.disconnect();
                } catch (Exception ignored) {}
            }
        });
        
        aggregateCountryButton.addActionListener(e -> {
            DatabaseManager db = new DatabaseManager();
            try {
                db.connect();
                DefaultTableModel model =
                        db.executeQueryAndReturnTableModel("sql/aggregate_by_country.sql");
                resultTable.setModel(model);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Ошибка агрегации по стране", JOptionPane.ERROR_MESSAGE);
            } finally {
                try { db.disconnect(); } catch (Exception ignored) {}
            }
        });
        
        aggregateCompanyButton.addActionListener(e -> {
            DatabaseManager db = new DatabaseManager();
            try {
                db.connect();
                DefaultTableModel model =
                        db.executeQueryAndReturnTableModel("sql/aggregate_by_company.sql");
                resultTable.setModel(model);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Ошибка агрегации по компании", JOptionPane.ERROR_MESSAGE);
            } finally {
                try { db.disconnect(); } catch (Exception ignored) {}
            }
        });
        
        aggregateRegionButton.addActionListener(e -> {
            DatabaseManager db = new DatabaseManager();
            try {
                db.connect();
                DefaultTableModel model =
                        db.executeQueryAndReturnTableModel("sql/aggregate_by_region.sql");
                resultTable.setModel(model);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Ошибка агрегации по региону", JOptionPane.ERROR_MESSAGE);
            } finally {
                try { db.disconnect(); } catch (Exception ignored) {}
            }
        });
    } 
}
