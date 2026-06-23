package pe.edu.upeu.sysventas.repository;

import pe.edu.upeu.sysventas.model.Categoria;
import pe.edu.upeu.sysventas.model.Marca;
import pe.edu.upeu.sysventas.model.Producto;
import pe.edu.upeu.sysventas.model.UnidMedida;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductoRepository extends AbstractJpaRepository<Producto, Long> {
    @Override protected String getTableName() { return "upeu_producto"; }
    @Override protected String getPkColumn()  { return "id_producto"; }

    private static final String SELECT_JOIN =
            "SELECT p.*, c.nombre AS cat_nombre, m.nombre AS mar_nombre, " +
            "u.nombre_medida FROM upeu_producto p " +
            "JOIN upeu_categoria c ON p.id_categoria = c.id_categoria " +
            "JOIN upeu_marca m ON p.id_marca = m.id_marca " +
            "JOIN upeu_unid_medida u ON p.id_unidad = u.id_unidad ";

    @Override public List<Producto> findAll() { return executeQuery(SELECT_JOIN); }

    @Override public Optional<Producto> findById(Long id) {
        return executeQueryOne(SELECT_JOIN + "WHERE p.id_producto = ?", id);
    }

    @Override
    protected Producto mapRow(ResultSet rs) throws SQLException {
        return Producto.builder()
                .idProducto(rs.getLong("id_producto"))
                .nombre(rs.getString("nombre"))
                .pu(rs.getDouble("pu"))
                .costo(rs.getDouble("costo"))
                .puold(rs.getDouble("puold"))
                .utilidad(rs.getDouble("utilidad"))
                .stock(rs.getDouble("stock"))
                .stockold(rs.getDouble("stockold"))

                .idCategoria(Categoria.builder()
                        .idCategoria(rs.getLong("id_categoria"))
                        .nombre(rs.getString("cat_nombre")).build())
                .idMarca(Marca.builder()
                        .idMarca(rs.getLong("id_marca"))
                        .nombre(rs.getString("mar_nombre")).build())
                .idUnidad(UnidMedida.builder()
                        .idUnidad(rs.getLong("id_unidad"))
                        .nombreMedida(rs.getString("nombre_medida")).build())
                .build();
    }

    @Override
    protected Producto insert(Connection conn, Producto e) throws SQLException {
        long id = executeInsertGetKey(conn,
                "INSERT INTO upeu_producto(nombre,pu,costo,puold,utilidad,stock,stockold,id_categoria,id_marca,id_unidad) VALUES(?,?,?,?,?,?,?,?,?,?)",
                e.getNombre(),
                e.getPu(),
                e.getCosto(),
                e.getPuold(),
                e.getUtilidad(),
                e.getStock(),
                e.getStockold(),
                e.getIdCategoria().getIdCategoria(),
                e.getIdMarca().getIdMarca(),
                e.getIdUnidad().getIdUnidad());
        e.setIdProducto(id); return e;
    }
    @Override
    protected Producto updateRow(Connection conn, Producto e) throws SQLException {
        executeUpdate(conn,
                "UPDATE upeu_producto SET nombre=?,pu=?,costo=?,puold=?,utilidad=?,stock=?,stockold=?,id_categoria=?,id_marca=?,id_unidad=? WHERE id_producto=?",
                e.getNombre(),
                e.getPu(),
                e.getCosto(),
                e.getPuold(),
                e.getUtilidad(),
                e.getStock(),
                e.getStockold(),
                e.getIdCategoria().getIdCategoria(),
                e.getIdMarca().getIdMarca(),
                e.getIdUnidad().getIdUnidad(),
                e.getIdProducto());
        return e;
    }

    public List<Producto> listAutoCompletProducto(String filter) {
        return executeQuery(SELECT_JOIN + "WHERE p.nombre LIKE ?", filter);
    }
    public List<Producto> listProductoMarca(Integer filter) {
        return executeQuery(SELECT_JOIN + "WHERE p.id_marca = ?", filter);
    }

}
