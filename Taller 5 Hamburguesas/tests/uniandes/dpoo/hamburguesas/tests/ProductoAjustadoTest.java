package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;
import uniandes.dpoo.hamburguesas.mundo.Ingrediente;

public class ProductoAjustadoTest {
    
    private ProductoMenu productoBase1;
    private ProductoMenu productoBase2;
    private ProductoAjustado productoAjustado1;
    private ProductoAjustado productoAjustado2;
    private ProductoAjustado productoAjustado3;
    private ProductoAjustado productoAjustado4;
    private Ingrediente queso;
    private Ingrediente tomate;
    private Ingrediente lechuga;
    private Ingrediente cebolla;
    private Ingrediente tocineta;
    
    @BeforeEach
    void setUp() throws Exception {
        productoBase1 = new ProductoMenu("corral", 14000);
        productoBase2 = new ProductoMenu("papas medianas", 5500);
        
        queso = new Ingrediente("queso mozzarella", 2500);
        tomate = new Ingrediente("tomate", 1000);
        lechuga = new Ingrediente("lechuga", 1000);
        cebolla = new Ingrediente("cebolla", 1000);
        tocineta = new Ingrediente("tocineta picada", 6000);

        productoAjustado1 = new ProductoAjustado(productoBase1);
        
        productoAjustado2 = new ProductoAjustado(productoBase1);
        productoAjustado2.agregarIngrediente(queso);
        productoAjustado2.agregarIngrediente(tocineta);
        
        productoAjustado3 = new ProductoAjustado(productoBase1);
        productoAjustado3.eliminarIngrediente(tomate);
        productoAjustado3.eliminarIngrediente(cebolla);
        
        productoAjustado4 = new ProductoAjustado(productoBase2);
        productoAjustado4.agregarIngrediente(queso);
        productoAjustado4.eliminarIngrediente(lechuga);
    }
    
    @Test
    void testGetNombre() {
        assertEquals("corral", productoAjustado1.getNombre(), "El nombre debe ser el del producto base");
        assertEquals("corral", productoAjustado2.getNombre(), "El nombre debe ser el del producto base");
        assertEquals("papas medianas", productoAjustado4.getNombre(), "El nombre debe ser el del producto base");
    }
    
    @Test
    void testGetPrecioSinModificaciones() {
        assertEquals(14000, productoAjustado1.getPrecio(), "El precio sin modificaciones debe ser el del producto base");
    }
    
    @Test
    void testGetPrecioConAgregados() {
        assertEquals(22500, productoAjustado2.getPrecio(), "El precio debe incluir el costo de los ingredientes agregados");
    }
    
    @Test
    void testGetPrecioConEliminados() {
        assertEquals(14000, productoAjustado3.getPrecio(), "Eliminar ingredientes no debe reducir el precio");
    }
    
    @Test
    void testGetPrecioConAgregadosYEliminados() {
        assertEquals(8000, productoAjustado4.getPrecio(), "El precio debe incluir solo los agregados, no los eliminados");
    }
    
    @Test
    void testGetPrecioConMultiplesAgregados() {
        ProductoAjustado producto = new ProductoAjustado(productoBase1);
        producto.agregarIngrediente(tomate);  
        producto.agregarIngrediente(lechuga); 
        producto.agregarIngrediente(cebolla);  
        
        assertEquals(17000, producto.getPrecio(), "El precio debe sumar todos los ingredientes agregados");
    }
    
    @Test
    void testGetPrecioConIngredienteRepetido() {
        ProductoAjustado producto = new ProductoAjustado(productoBase1);
        producto.agregarIngrediente(queso);  
        producto.agregarIngrediente(queso); 
        
        assertEquals(19000, producto.getPrecio(), "Debe permitir agregar el mismo ingrediente múltiples veces");
    }
    
    @Test
    void testGenerarTextoFacturaSinModificaciones() {
        String factura = productoAjustado1.generarTextoFactura();
        
        assertTrue(factura.contains("corral"), "La factura debe contener el nombre del producto");
        assertTrue(factura.contains("14000"), "La factura debe contener el precio");
        assertFalse(factura.contains("+"), "No debe mostrar ingredientes agregados");
        assertFalse(factura.contains("-"), "No debe mostrar ingredientes eliminados");
    }
    
    @Test
    void testGenerarTextoFacturaConAgregados() {
        String factura = productoAjustado2.generarTextoFactura();
        
        assertTrue(factura.contains("corral"), "Debe contener el nombre del producto base");
        assertTrue(factura.contains("+queso mozzarella"), "Debe mostrar el ingrediente agregado con +");
        assertTrue(factura.contains("2500"), "Debe mostrar el costo del queso");
        assertTrue(factura.contains("+tocineta picada"), "Debe mostrar el segundo ingrediente agregado");
        assertTrue(factura.contains("6000"), "Debe mostrar el costo de la tocineta");
        assertTrue(factura.contains("22500"), "Debe mostrar el precio total");
    }
    
    @Test
    void testGenerarTextoFacturaConEliminados() {
        String factura = productoAjustado3.generarTextoFactura();
        
        assertTrue(factura.contains("-tomate"), "Debe mostrar el ingrediente eliminado con -");
        assertTrue(factura.contains("-cebolla"), "Debe mostrar el segundo ingrediente eliminado");
        assertFalse(factura.contains("+"), "No debe mostrar símbolo + si no hay agregados");
    }
    
    @Test
    void testGenerarTextoFacturaConAgregadosYEliminados() {
        String factura = productoAjustado4.generarTextoFactura();
        
        assertTrue(factura.contains("papas medianas"), "Debe contener el nombre del producto");
        assertTrue(factura.contains("+queso mozzarella"), "Debe mostrar ingredientes agregados");
        assertTrue(factura.contains("-lechuga"), "Debe mostrar ingredientes eliminados");
        assertTrue(factura.contains("8000"), "Debe mostrar el precio total correcto");
    }
    
    @Test
    void testAgregarIngrediente() {
        ProductoAjustado producto = new ProductoAjustado(productoBase1);
        int precioInicial = producto.getPrecio();
        
        producto.agregarIngrediente(queso);
        
        assertEquals(precioInicial + queso.getCostoAdicional(), producto.getPrecio(), "Agregar ingrediente debe aumentar el precio");
    }
    
    @Test
    void testEliminarIngrediente() {
        ProductoAjustado producto = new ProductoAjustado(productoBase1);
        int precioInicial = producto.getPrecio();
        
        producto.eliminarIngrediente(tomate);
        
        assertEquals(precioInicial, producto.getPrecio(), "Eliminar ingrediente no debe cambiar el precio");
    }
}