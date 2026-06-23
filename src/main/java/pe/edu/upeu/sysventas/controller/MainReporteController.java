package pe.edu.upeu.sysventas.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.sysventas.model.Venta;
import pe.edu.upeu.sysventas.service.IVentaService;

import java.util.List;

/**
 * Controlador para la vista de Reportes de Ventas.
 * Muestra un listado de todas las ventas registradas en el sistema.
 */
public class MainReporteController {

    @FXML private TableView<Venta> tableReporteVentas;
    @FXML private TableColumn<Venta, Long>   colId;
    @FXML private TableColumn<Venta, String> colFecha;
    @FXML private TableColumn<Venta, String> colCliente;
    @FXML private TableColumn<Venta, String> colSerie;
    @FXML private TableColumn<Venta, String> colTipoDoc;
    @FXML private TableColumn<Venta, Double> colBaseImp;
    @FXML private TableColumn<Venta, Double> colIgv;
    @FXML private TableColumn<Venta, Double> colTotal;
    @FXML private Label lblTotalVentas;
    @FXML private Button btnRefrescar;

    private final IVentaService ventaService;

    public MainReporteController(IVentaService ventaService) {
        this.ventaService = ventaService;
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        cargarDatos();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idVenta"));
        colSerie.setCellValueFactory(new PropertyValueFactory<>("serie"));
        colTipoDoc.setCellValueFactory(new PropertyValueFactory<>("tipoDoc"));
        colBaseImp.setCellValueFactory(new PropertyValueFactory<>("preciobase"));
        colIgv.setCellValueFactory(new PropertyValueFactory<>("igv"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("preciototal"));

        // Fecha formateada
        colFecha.setCellValueFactory(data -> {
            Venta v = data.getValue();
            String fecha = v.getFechaGener() != null ? v.getFechaGener().toString() : "";
            return new javafx.beans.property.SimpleStringProperty(fecha);
        });

        // Cliente (DNI/Nombres)
        colCliente.setCellValueFactory(data -> {
            Venta v = data.getValue();
            String cliente = "";
            if (v.getDniruc() != null) {
                cliente = v.getDniruc().getDniruc();
                if (v.getDniruc().getNombres() != null && !v.getDniruc().getNombres().isEmpty()) {
                    cliente += " - " + v.getDniruc().getNombres();
                }
            }
            return new javafx.beans.property.SimpleStringProperty(cliente);
        });

        tableReporteVentas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    @FXML
    public void cargarDatos() {
        try {
            List<Venta> ventas = ventaService.findAll();
            tableReporteVentas.setItems(FXCollections.observableArrayList(ventas));

            double totalGeneral = ventas.stream()
                    .mapToDouble(v -> v.getPreciototal() != null ? v.getPreciototal() : 0.0)
                    .sum();
            lblTotalVentas.setText(String.format("Total ventas: %d  |  Monto total: S/ %.2f",
                    ventas.size(), totalGeneral));
        } catch (Exception e) {
            lblTotalVentas.setText("Error al cargar datos: " + e.getMessage());
            System.err.println("Error cargando reporte: " + e.getMessage());
        }
    }
}
