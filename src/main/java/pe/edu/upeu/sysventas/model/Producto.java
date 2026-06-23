package pe.edu.upeu.sysventas.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Producto {
    private Long idProducto;
    @NotBlank(message = "El nombre del medicamento es obligatorio")
    private String nombre;

    @NotNull(message = "El precio del medicamento es obligatorio")
    @Positive(message = "El precio del medicamento debe ser positivo")
    private Double pu;

    @NotNull(message = "El costo del medicamento es obligatorio")
    @Positive(message = "El costo del medicamento debe ser positivo")
    private Double costo;

    @NotNull(message = "El precio anterior del medicamento es obligatorio")
    @PositiveOrZero(message = "El precio anterior del medicamento debe ser positivo o cero")
    private Double puold;

    @NotNull(message = "La utilidad es obligatoria")
    @PositiveOrZero(message = "La utilidad debe ser positiva o cero")
    private Double utilidad;

    @NotNull(message = "El stock del medicamento es obligatorio")
    @PositiveOrZero(message = "El stock del medicamento debe ser positivo")
    private Double stock;

    @NotNull(message = "El stock anterior del medicamento es obligatorio")
    @PositiveOrZero(message = "El stock anterior del medicamento debe ser positivo")
    private Double stockold;

    @NotNull(message = "La categoría del medicamento es obligatoria")
    private Categoria idCategoria;

    @NotNull(message = "El laboratorio del medicamento es obligatorio")
    private Marca idMarca;

    @NotNull(message = "La presentación del medicamento es obligatoria")
    private UnidMedida idUnidad;
}