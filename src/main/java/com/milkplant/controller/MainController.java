package com.milkplant.controller;

import com.milkplant.model.Order;
import com.milkplant.model.Product;
import com.milkplant.model.Supplier;
import com.milkplant.service.OrderService;
import com.milkplant.service.ProductService;
import com.milkplant.service.SupplierService;
import com.milkplant.util.AlertHelper;
import com.milkplant.util.NavigationHelper;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

public class MainController {

    @FXML
    private Label statNewOrders;
    @FXML
    private Label statDoneOrders;
    @FXML
    private Label statRevenue;
    @FXML
    private Label statLowStock;
    @FXML
    private Label statProducts;
    @FXML
    private Label statSuppliers;

    @FXML
    private TableView<Product> productTable;
    @FXML
    private TableColumn<Product, Integer> pColId;
    @FXML
    private TableColumn<Product, String> pColName;
    @FXML
    private TableColumn<Product, String> pColCategory;
    @FXML
    private TableColumn<Product, Double> pColPrice;
    @FXML
    private TableColumn<Product, Integer> pColStock;
    @FXML
    private TableColumn<Product, String> pColUnit;
    @FXML
    private TextField pName;
    @FXML
    private ComboBox<String> pCategory;
    @FXML
    private TextField pPrice;
    @FXML
    private TextField pStock;
    @FXML
    private ComboBox<String> pUnit;
    @FXML
    private TextField pSearch;
    @FXML
    private Button pDeleteBtn;

    @FXML
    private TableView<Supplier> supplierTable;
    @FXML
    private TableColumn<Supplier, Integer> sColId;
    @FXML
    private TableColumn<Supplier, String> sColName;
    @FXML
    private TableColumn<Supplier, String> sColContact;
    @FXML
    private TableColumn<Supplier, String> sColPhone;
    @FXML
    private TableColumn<Supplier, String> sColAddress;
    @FXML
    private TextField sName;
    @FXML
    private TextField sContact;
    @FXML
    private TextField sPhone;
    @FXML
    private TextField sAddress;
    @FXML
    private Button sDeleteBtn;

    @FXML
    private TableView<Order> orderTable;
    @FXML
    private TableColumn<Order, Integer> oColId;
    @FXML
    private TableColumn<Order, String> oColClient;
    @FXML
    private TableColumn<Order, String> oColDate;
    @FXML
    private TableColumn<Order, String> oColStatus;
    @FXML
    private TableColumn<Order, Double> oColTotal;
    @FXML
    private TextField oClient;
    @FXML
    private TextField oTotal;
    @FXML
    private ComboBox<String> oStatus;
    @FXML
    private Button oDeleteBtn;
    @FXML
    private Button oStatusBtn;

    private final ProductService productService = new ProductService();
    private final SupplierService supplierService = new SupplierService();
    private final OrderService orderService = new OrderService();

    private Product selectedProduct = null;
    private Supplier selectedSupplier = null;
    private Order selectedOrder = null;

    @FXML
    public void initialize() {
        setupProductTable();
        setupSupplierTable();
        setupOrderTable();
        loadAll();
    }


    private void setupProductTable() {
        pColId.setCellValueFactory(new PropertyValueFactory<>("id"));
        pColName.setCellValueFactory(new PropertyValueFactory<>("name"));
        pColCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        pColPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        pColStock.setCellValueFactory(new PropertyValueFactory<>("stockQty"));
        pColUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));

        pCategory.setItems(FXCollections.observableArrayList(
                "молоко", "кефир", "творог", "сметана", "масло", "сыр", "йогурт", "другое"));
        pUnit.setItems(FXCollections.observableArrayList("л", "кг", "шт.", "упак."));

        productTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                if (p == null || empty) {
                    setStyle("");
                } else if (p.getStockQty() != null && p.getStockQty() < 50) {
                    setStyle("-fx-background-color: #FFF3CD;");
                } else {
                    setStyle("");
                }
            }
        });

        productTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, val) -> {
                    selectedProduct = val;
                    fillProductForm(val);
                });
    }

    private void setupSupplierTable() {
        sColId.setCellValueFactory(new PropertyValueFactory<>("id"));
        sColName.setCellValueFactory(new PropertyValueFactory<>("name"));
        sColContact.setCellValueFactory(new PropertyValueFactory<>("contact"));
        sColPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        sColAddress.setCellValueFactory(new PropertyValueFactory<>("address"));

        supplierTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, val) -> {
                    selectedSupplier = val;
                    fillSupplierForm(val);
                });
    }

    private void setupOrderTable() {
        oColId.setCellValueFactory(new PropertyValueFactory<>("id"));
        oColClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        oColDate.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        oColStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        oColTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));

        oStatus.setItems(FXCollections.observableArrayList("новая", "выполнена", "отменена"));
        oStatus.setValue("новая");

        orderTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Order o, boolean empty) {
                super.updateItem(o, empty);
                if (o == null || empty) {
                    setStyle("");
                    return;
                }
                switch (o.getStatus() != null ? o.getStatus() : "") {
                    case "выполнена" -> setStyle("-fx-background-color: #D4EDDA;");
                    case "отменена" -> setStyle("-fx-background-color: #F8D7DA;");
                    default -> setStyle("");
                }
            }
        });

        orderTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, val) -> {
                    selectedOrder = val;
                    fillOrderForm(val);
                });
    }


    private void loadAll() {
        loadProducts();
        loadSuppliers();
        loadOrders();
    }

    private void loadProducts() {
        new Thread(() -> {
            try {
                List<Product> list = productService.getAll();
                Platform.runLater(() -> {
                    productTable.setItems(FXCollections.observableArrayList(list));
                    statProducts.setText(String.valueOf(list.size()));
                    long low = list.stream()
                            .filter(p -> p.getStockQty() != null && p.getStockQty() < 50).count();
                    statLowStock.setText(String.valueOf(low));
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertHelper.error("Ошибка", e.getMessage()));
            }
        }).start();
    }

    private void loadSuppliers() {
        new Thread(() -> {
            try {
                List<Supplier> list = supplierService.getAll();
                Platform.runLater(() -> {
                    supplierTable.setItems(FXCollections.observableArrayList(list));
                    statSuppliers.setText(String.valueOf(list.size()));
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertHelper.error("Ошибка", e.getMessage()));
            }
        }).start();
    }

    private void loadOrders() {
        new Thread(() -> {
            try {
                List<Order> list = orderService.getAll();
                Platform.runLater(() -> {
                    orderTable.setItems(FXCollections.observableArrayList(list));
                    long newC = list.stream().filter(o -> "новая".equals(o.getStatus())).count();
                    long doneC = list.stream().filter(o -> "выполнена".equals(o.getStatus())).count();
                    double rev = list.stream()
                            .filter(o -> "выполнена".equals(o.getStatus()))
                            .mapToDouble(o -> o.getTotalAmount() != null ? o.getTotalAmount() : 0).sum();
                    statNewOrders.setText(String.valueOf(newC));
                    statDoneOrders.setText(String.valueOf(doneC));
                    statRevenue.setText(String.format("%.0f ₽", rev));
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertHelper.error("Ошибка", e.getMessage()));
            }
        }).start();
    }


    @FXML
    private void onProductSearch() {
        String q = pSearch.getText().trim();
        new Thread(() -> {
            try {
                List<Product> list = q.isEmpty() ? productService.getAll() : productService.search(q);
                Platform.runLater(() -> productTable.setItems(FXCollections.observableArrayList(list)));
            } catch (Exception e) {
                Platform.runLater(() -> AlertHelper.error("Ошибка", e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void onProductSave() {
        if (pName.getText().trim().isEmpty()) {
            AlertHelper.error("Ошибка", "Введите название.");
            return;
        }
        try {
            double price = Double.parseDouble(pPrice.getText().trim());
            int stock = Integer.parseInt(pStock.getText().trim());
            Product p = selectedProduct != null ? selectedProduct : new Product();
            p.setName(pName.getText().trim());
            p.setCategory(pCategory.getValue());
            p.setUnitPrice(price);
            p.setStockQty(stock);
            p.setUnit(pUnit.getValue());
            new Thread(() -> {
                try {
                    if (selectedProduct == null) productService.create(p);
                    else productService.update(p);
                    Platform.runLater(() -> {
                        clearProductForm();
                        loadProducts();
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> AlertHelper.error("Ошибка", e.getMessage()));
                }
            }).start();
        } catch (NumberFormatException ex) {
            AlertHelper.error("Ошибка", "Цена и остаток должны быть числами.");
        }
    }

    @FXML
    private void onProductDelete() {
        if (selectedProduct == null) {
            AlertHelper.error("Ошибка", "Выберите строку.");
            return;
        }
        if (!AlertHelper.confirm("Удаление",
                "Удалить \u00ab" + selectedProduct.getName() + "\u00bb?")) return;
        int id = selectedProduct.getId();
        new Thread(() -> {
            try {
                productService.delete(id);
                Platform.runLater(() -> {
                    clearProductForm();
                    loadProducts();
                });
            } catch (Exception e) {
                Platform.runLater(() ->
                        AlertHelper.error("Ошибка", e.getMessage()));
            }
        }).start();
    }


    @FXML
    private void onProductClear() {
        clearProductForm();
    }

    private void fillProductForm(Product p) {
        if (p == null) {
            clearProductForm();
            return;
        }
        pName.setText(p.getName());
        pCategory.setValue(p.getCategory());
        pPrice.setText(p.getUnitPrice() != null ? String.valueOf(p.getUnitPrice()) : "");
        pStock.setText(p.getStockQty() != null ? String.valueOf(p.getStockQty()) : "");
        pUnit.setValue(p.getUnit());
        pDeleteBtn.setDisable(false);
    }

    private void clearProductForm() {
        selectedProduct = null;
        pName.clear();
        pCategory.setValue(null);
        pPrice.clear();
        pStock.clear();
        pUnit.setValue(null);
        pDeleteBtn.setDisable(true);
        productTable.getSelectionModel().clearSelection();
    }


    @FXML
    private void onSupplierSave() {
        if (sName.getText().trim().isEmpty()) {
            AlertHelper.error("Ошибка", "Введите название.");
            return;
        }
        Supplier s = selectedSupplier != null ? selectedSupplier : new Supplier();
        s.setName(sName.getText().trim());
        s.setContact(sContact.getText().trim());
        s.setPhone(sPhone.getText().trim());
        s.setAddress(sAddress.getText().trim());
        new Thread(() -> {
            try {
                if (selectedSupplier == null) supplierService.create(s);
                else supplierService.update(s);
                Platform.runLater(() -> {
                    clearSupplierForm();
                    loadSuppliers();
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertHelper.error("Ошибка", e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void onSupplierDelete() {
        if (selectedSupplier == null) {
            AlertHelper.error("Ошибка", "Выберите строку.");
            return;
        }
        if (!AlertHelper.confirm("Удаление", "Удалить «" + selectedSupplier.getName() + "»?")) return;
        int id = selectedSupplier.getId();
        new Thread(() -> {
            try {
                supplierService.delete(id);
                Platform.runLater(() -> {
                    clearSupplierForm();
                    loadSuppliers();
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertHelper.error("Ошибка", e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void onSupplierClear() {
        clearSupplierForm();
    }

    private void fillSupplierForm(Supplier s) {
        if (s == null) {
            clearSupplierForm();
            return;
        }
        sName.setText(s.getName());
        sContact.setText(s.getContact() != null ? s.getContact() : "");
        sPhone.setText(s.getPhone() != null ? s.getPhone() : "");
        sAddress.setText(s.getAddress() != null ? s.getAddress() : "");
        sDeleteBtn.setDisable(false);
    }

    private void clearSupplierForm() {
        selectedSupplier = null;
        sName.clear();
        sContact.clear();
        sPhone.clear();
        sAddress.clear();
        sDeleteBtn.setDisable(true);
        supplierTable.getSelectionModel().clearSelection();
    }


    @FXML
    private void onOrderCreate() {
        String client = oClient.getText().trim();
        if (client.isEmpty()) {
            AlertHelper.error("Ошибка", "Введите клиента.");
            return;
        }
        double total;
        try {
            total = Double.parseDouble(oTotal.getText().trim());
        } catch (NumberFormatException e) {
            AlertHelper.error("Ошибка", "Укажите сумму числом.");
            return;
        }

        Order o = new Order();
        o.setClientName(client);
        o.setOrderDate(LocalDate.now().toString());
        o.setStatus("новая");
        o.setTotalAmount(total);
        new Thread(() -> {
            try {
                orderService.create(o);
                Platform.runLater(() -> {
                    clearOrderForm();
                    loadOrders();
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertHelper.error("Ошибка", e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void onOrderChangeStatus() {
        if (selectedOrder == null) {
            AlertHelper.error("Ошибка", "Выберите заявку.");
            return;
        }
        int id = selectedOrder.getId();
        String status = oStatus.getValue();
        new Thread(() -> {
            try {
                orderService.updateStatus(id, status);
                Platform.runLater(() -> {
                    clearOrderForm();
                    loadOrders();
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertHelper.error("Ошибка", e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void onOrderDelete() {
        if (selectedOrder == null) {
            AlertHelper.error("Ошибка", "Выберите строку.");
            return;
        }
        if (!AlertHelper.confirm("Удаление", "Удалить заявку #" + selectedOrder.getId() + "?")) return;
        int id = selectedOrder.getId();
        new Thread(() -> {
            try {
                orderService.delete(id);
                Platform.runLater(() -> {
                    clearOrderForm();
                    loadOrders();
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertHelper.error("Ошибка", e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void onOrderClear() {
        clearOrderForm();
    }

    private void fillOrderForm(Order o) {
        if (o == null) {
            clearOrderForm();
            return;
        }
        oClient.setText(o.getClientName());
        oTotal.setText(o.getTotalAmount() != null ? String.valueOf(o.getTotalAmount()) : "");
        oStatus.setValue(o.getStatus());
        oDeleteBtn.setDisable(false);
        oStatusBtn.setDisable(false);
    }

    private void clearOrderForm() {
        selectedOrder = null;
        oClient.clear();
        oTotal.clear();
        oStatus.setValue("новая");
        oDeleteBtn.setDisable(true);
        oStatusBtn.setDisable(true);
        orderTable.getSelectionModel().clearSelection();
    }


    @FXML
    private void onRefresh() {
        loadAll();
    }

    @FXML
    private void onLogout() {
        NavigationHelper.logout();
    }
}
